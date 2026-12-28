package cn.wuzhi.offline;
import cn.wuzhi.offline.Book.R;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import static cn.wuzhi.offline.Billing.*;
import cn.wuzhi.offline.Book.R;

/** Deterministic tests. All money values are in fen. No Android context or external files. */
public class BillingTest {
    static LocalDate d(String s) { return LocalDate.parse(s); }
    static R plan(String start,String unit,int step) {
        return new R("sub").set("name","测试会员").set("date",start).set("unit",unit).set("step",step).set("p",13300);
    }
    static R monthly(){return plan("2024-01-31","M",1);}
    static void eq(Object actual,Object expected) {
        if (!Objects.equals(expected,actual)) throw new AssertionError("expected "+expected+" got "+actual);
    }
    static Bill at(R plan, String dt) {
        return bills(plan,d(dt)).stream().filter(b->b.date.equals(d(dt))).findFirst()
            .orElseThrow(()->new AssertionError("missing "+dt));
    }
    static long total(R r,String end) {return bills(r,d(end)).stream().mapToLong(b->b.net()).sum();}
    static Book roundTrip(Book b)throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();b.write(bytes);
        return Book.load(new ByteArrayInputStream(bytes.toByteArray()));
    }
    static void dates(){
        R r=monthly();eq(due(r,0),d("2024-01-31"));eq(due(r,1),d("2024-02-29"));
        eq(due(r,2),d("2024-03-31"));eq(due(r,3),d("2024-04-30"));eq(due(r,13),d("2025-02-28"));
        R annual=plan("2020-02-29","M",12);
        eq(due(annual,1),d("2021-02-28"));eq(due(annual,4),d("2024-02-29"));
        eq(bills(annual,d("2024-02-28")).size(),4);
        eq(due(plan("2024-01-31","D",30),1),d("2024-03-01"));
        eq(due(plan("2024-01-31","M",3),2),d("2024-07-31"));
        eq(due(plan("2024-08-31","M",6),1),d("2025-02-28"));
        eq(due(plan("2023-12-29","D",7),1),d("2024-01-05"));
    }
    static void accrual(){
        R r=monthly();eq(bills(r,d("2024-01-30")).size(),0);
        eq(bills(r,d("2024-01-31")).size(),1);
        eq(total(r,"2024-02-28"),13300L);eq(total(r,"2024-02-29"),26600L);
        for(int i=0;i<4;i++) {
            List<Bill> all=bills(r,d("2024-12-31"));
            eq(all.size(),12);eq(total(r,"2024-12-31"),159600L);
            Set<LocalDate> dates=new HashSet<>();
            for(Bill b:all){eq(b.kind,"auto");dates.add(b.date);}
            eq(dates.size(),12);
        }
        R zero=monthly().set("p",0);eq(total(zero,"2024-12-31"),0L);
        R tiny=monthly().set("p",1);eq(total(tiny,"2024-12-31"),12L);
    }
    static void corrections(){
        R r=monthly();
        edit(r,d("2024-01-31"),"paid",13500,1000);eq(at(r,"2024-01-31").net(),12500L);
        eq(at(r,"2024-01-31").refund,1000L);eq(at(r,"2024-01-31").kind,"paid");
        edit(r,d("2024-02-29"),"skip",13300,0);
        eq(at(r,"2024-02-29").kind,"skip");eq(at(r,"2024-02-29").net(),0L);
        eq(total(r,"2024-03-31"),25800L);
        edit(r,d("2024-01-31"),"paid",13400,13400);eq(total(r,"2024-03-31"),13300L);
        edit(r,d("2024-02-29"),"auto",13300,0);eq(at(r,"2024-02-29").kind,"auto");
        eq(total(r,"2024-03-31"),26600L);eq(bills(r,d("2024-03-31")).size(),3);
    }
    static void adjustment(){
        R r=monthly();
        price(r,d("2024-07-31"),14500);eq(total(r,"2024-12-31"),166800L);
        price(r,d("2024-10-01"),13900);eq(at(r,"2024-09-30").amount,14500L);
        eq(at(r,"2024-10-31").amount,13900L);eq(at(r,"2024-01-31").amount,13300L);
        edit(r,d("2024-12-31"),"paid",14000,500);eq(at(r,"2024-12-31").net(),13500L);
        eq(at(r,"2025-01-31").amount,13900L);
    }
    static void lifecycle(){
        R r=monthly();state(r,d("2024-02-29"),"pause");
        eq(total(r,"2024-12-31"),13300L);
        state(r,d("2024-04-30"),"on");eq(total(r,"2024-05-31"),39900L);
        state(r,d("2024-06-01"),"off");eq(total(r,"2025-12-31"),39900L);
        state(r,d("2024-12-15"),"on");eq(total(r,"2024-12-31"),53200L);
        eq(total(r,"2024-03-31"),13300L);
    }
    static void storage()throws Exception{
        Book b=new Book();R root=b.folder("设备",""),sub=b.folder("平板",root.key()),r=monthly();
        b.rows.add(r);b.move(r,sub.key());b.rows.add(Book.parse("平板,2000,2024-01-31"));
        edit(r,d("2024-01-31"),"paid",13000,500);price(r,d("2024-03-31"),14500);
        state(r,d("2024-02-01"),"pause");state(r,d("2024-03-30"),"on");
        Book restored=roundTrip(b);R saved=restored.find(r.key());
        eq(restored.inside(saved,root.key()),true);eq(restored.members("",true).size(),1);
        eq(restored.list("sub").size(),1);eq(total(saved,"2024-03-31"),27000L);
        eq(at(saved,"2024-01-31").kind,"paid");eq(at(saved,"2024-01-31").refund,500L);
        restored.move(saved,"");eq(restored.inside(saved,root.key()),false);
        eq(total(saved,"2024-03-31"),27000L);
    }
    static void longHistory()throws Exception{
        R r=plan("2023-01-01","D",1);Book b=new Book();b.rows.add(r);
        for(int i=0;i<250;i++)edit(r,due(r,i),"paid",100,1);
        Book after=roundTrip(b);eq(total(after.find(r.key()),"2023-09-07"),24750L);
    }
    static void reject(Runnable fn) {
        try { fn.run(); } catch(IllegalArgumentException ok){return;}
        throw new AssertionError("Bad input accepted");
    }
    static void invalid(){
        R r=monthly();
        reject(()->edit(r,d("2024-02-29"),"paid",100,101));
        reject(()->edit(r,d("2024-02-29"),"unknown",100,0));
        reject(()->edit(r,d("2024-01-30"),"paid",100,0));
        reject(()->price(r,d("2024-01-30"),0));
        reject(()->price(r,d("2024-02-01"),-1));
        reject(()->state(r,d("2024-01-31"),"invalid"));
        reject(()->validate(plan("2024-01-01","M",0)));
        reject(()->validate(plan("2024-01-01","Q",1)));
        eq(total(r,"2024-02-29"),26600L);
    }
    static void future()throws Exception{
        R r=plan("2032-01-31","M",1);validate(r);
        eq(next(r,d("2031-12-31")),d("2032-01-31"));
        eq(next(r,d("2032-02-28")),d("2032-02-29"));
        eq(next(r,d("2032-02-29")),d("2032-03-31"));
        eq(annual(r,d("2032-01-31")),159600.0);
        eq(annual(plan("2032-01-31","M",12),d("2032-01-31")),13300.0);
        eq(total(r,"2031-12-31"),0L);
        state(r,d("2032-03-31"),"off");eq(status(r,d("2032-03-30")),"on");
        eq(total(r,"2032-12-31"),26600L);
        price(r,d("2032-04-01"),10000);
        state(r,d("2032-06-01"),"on");eq(status(r,d("2032-06-01")),"on");
        edit(r,d("2032-06-30"),"skip",10000,0);
        eq(total(r,"2032-06-30"),26600L);eq(total(r,"2032-07-31"),36600L);
        state(r,d("2032-09-01"),"pause");state(r,d("2032-09-01"),"on");
        eq(status(r,d("2032-09-01")),"on");
        Book b=new Book();b.rows.add(r);R restored=roundTrip(b).find(r.key());
        eq(total(restored,"2032-12-31"),86600L);
        eq(total(restored,"2032-05-31"),26600L);
    }
    public static void main(String[] args)throws Exception {
        int failed=0;
        for(String method:Arrays.asList("dates","accrual","corrections","adjustment","lifecycle","storage","longHistory","invalid","future")){
            try{BillingTest.class.getDeclaredMethod(method).invoke(null);System.out.println("PASS "+method);}
            catch(java.lang.reflect.InvocationTargetException ex){ex.getCause().printStackTrace();failed++;}
        }
        if(failed!=0)throw new AssertionError("Failed groups: "+failed);
    }
}

