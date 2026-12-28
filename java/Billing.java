package cn.wuzhi.offline;
import cn.wuzhi.offline.Book.R;
import java.time.*;
import java.util.*;
import static cn.wuzhi.offline.Book.R;

// Dates are anchored to the original start, never to the previous short month.
final class Billing {
 static final class Bill {
  final LocalDate date;
  final String kind;
  final long amount,refund;
  final R sub;
  Bill(R r, LocalDate d,String k,long a,long f){sub=r;date=d;kind=k;amount=a;refund=f;}
  long net(){return kind.equals("skip")?0:amount-refund;}
 }
 static void require(boolean ok,String msg){if(!ok)throw new IllegalArgumentException(msg);}
 static LocalDate start(R r){return LocalDate.parse(r.v("date"));}
 static LocalDate due(R r,int i){
  require(i>=0,"期数无效");
  return add(r,start(r),i);
 }
 private static LocalDate add(R r,LocalDate base,int i){
  long step=r.num("step");
  require(step>=1&&step<=3650&&(r.v("unit").equals("M")||r.v("unit").equals("D")),"周期无效");
  return r.v("unit").equals("M")?base.plusMonths(step*i):base.plusDays(step*i);
 }
 static TreeMap<LocalDate,String> values(R r,String key){
  TreeMap<LocalDate,String> m=new TreeMap<>();
  if(!r.v(key).isEmpty())for(String row:r.v(key).split("\n")){
   String[] pair=row.split("=",2);m.put(LocalDate.parse(pair[0]),pair[1]);
  }
  return m;
 }
 static void put(R r,String key,LocalDate date,String value){
  TreeMap<LocalDate,String> m=values(r,key);
  if(value==null)m.remove(date);else m.put(date,value);
  StringBuilder s=new StringBuilder();
  for(Map.Entry<LocalDate,String> e:m.entrySet())s.append(e.getKey()).append('=').append(e.getValue()).append('\n');
  require(s.length()<950000,"记录过多");r.set(key,s.toString());
 }
 static void money(long amount){require(amount>=0&&amount<=999999999999L,"金额无效");}
 static void price(R r,LocalDate date,long cents){money(cents);require(!date.isBefore(start(r)),"调价早于首期");put(r,"prices",date,""+cents);}
 static void state(R r,LocalDate date,String value){
  require(Arrays.asList("on","off","pause").contains(value),"状态无效");
  put(r,"states",date,value);
 }
 static void edit(R r,LocalDate date,String kind,long amount,long refund){
  money(amount);require(refund>=0&&refund<=amount,"退款不能超过本期金额");
  require(Arrays.asList("auto","paid","skip").contains(kind),"记录类型无效");
  require(!date.isBefore(start(r)),"日期早于首期");
  put(r,"edits",date,kind.equals("auto")?null:kind+","+amount+","+refund);
 }
 static String at(TreeMap<LocalDate,String> m,LocalDate date,String fallback){
  Map.Entry<LocalDate,String> e=m.floorEntry(date);return e==null?fallback:e.getValue();
 }
 static String status(R r,LocalDate d){return at(values(r,"states"),d,"on");}
 static long rate(R r,LocalDate d){return Long.parseLong(at(values(r,"prices"),d,r.v("p")));}
 static List<Bill> bills(R r,LocalDate through){
  List<Bill> out=new ArrayList<>();
  LocalDate base=start(r);
  TreeMap<LocalDate,String> rates=values(r,"prices"),states=values(r,"states"),edits=values(r,"edits");
  for(int i=0;;i++){
   LocalDate date=add(r,base,i);if(date.isAfter(through))break;
   if(!"on".equals(at(states,date,"on")))continue;
   String edit=edits.get(date);
   if(edit==null)out.add(new Bill(r,date,"auto",Long.parseLong(at(rates,date,r.v("p"))),0));
   else {String[] a=edit.split(",");out.add(new Bill(r,date,a[0],Long.parseLong(a[1]),Long.parseLong(a[2])));}
  }
  return out;
 }
 static String period(R r){long n=r.num("step");return r.v("unit").equals("D")?(n==7?"每周":"每"+n+"天"):n==1?"每月":n==3?"每季":n==6?"每半年":n==12?"每年":"每"+n+"个月";}
 static LocalDate next(R r,LocalDate today){
  LocalDate base=start(r);long n=r.v("unit").equals("M")?java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(base),YearMonth.from(today)):today.toEpochDay()-base.toEpochDay();
  int i=(int)Math.max(0,n/r.num("step"));LocalDate d=add(r,base,i);
  return d.isAfter(today)?d:add(r,base,i+1);
 }
 static double annual(R r,LocalDate d){return rate(r,d)*(r.v("unit").equals("M")?12.0:365.0)/r.num("step");}
 static void validate(R r){
  require(start(r).getYear()>=1900&&start(r).getYear()<=9999,"请检查首期年份");money(r.num("p"));due(r,1);
  for(String p:values(r,"prices").values())money(Long.parseLong(p));
  for(String s:values(r,"states").values())require(Arrays.asList("on","off","pause").contains(s),"订阅状态异常");
  for(String s:values(r,"edits").values()){String[] a=s.split(",");long p=Long.parseLong(a[1]),f=Long.parseLong(a[2]);money(p);require(f>=0&&f<=p&&(a[0].equals("skip")||a[0].equals("paid")),"无效扣费记录");}
 }
}
