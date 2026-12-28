package cn.wuzhi.offline; import cn.wuzhi.offline.Book.R;
import java.io.*;import java.time.*;import static cn.wuzhi.offline.Book.*;
public class Check {
 static void reject(Runnable fn){try{fn.run();throw new AssertionError();}catch(RuntimeException ok){}}
 public static void main(String[] args)throws Exception{
 Book b=new Book();R top=b.folder("书房",""),pc=b.folder("主机",top.key()),ram=parse("内存,499.99"),cpu=parse("处理器,1000"),newRam=parse("新内存,600");
 b.rows.add(ram);b.rows.add(cpu);b.move(cpu,pc.key());b.move(ram,pc.key());
 assert new Total(b.members(top.key(),true)).price==149999;
 reject(()->b.move(top,pc.key()));reject(()->b.move(pc,pc.key()));
 assert ram.days()==1;ram.set("s",3).set("end",today()).set("m",1200).set("r",30000).set("refund",1000);check(ram);
 assert ram.daily()==20199; b.rows.add(newRam);b.move(newRam,pc.key());
 assert new Total(b.members("",true)).price==160000;
 assert new Total(b.members(pc.key(),false)).net==180199;
 b.move(cpu,"");assert b.members(pc.key(),true).size()==1;assert b.members("",true).size()==2;
 assert parse("礼品,0").net()==0;reject(()->parse("错误,-1"));reject(()->parse("错误,3.234"));reject(()->parse("错误,1,2025-02-29"));reject(()->parse("错误,1,"+LocalDate.now().plusDays(1)));
 R r=parse("例,10,2024-02-28");r.set("s",4).set("end","2024-03-01");assert r.days()==3;r.set("end","2023-01-01");reject(()->check(r));
 assert parse("\"手机,膜\",12").name().equals("手机,膜");assert b.csv().contains("书房 / 主机");
 ByteArrayOutputStream o=new ByteArrayOutputStream();b.write(o);Book c=load(new ByteArrayInputStream(o.toByteArray()));assert c.rows.equals(b.rows);
 try{load(new ByteArrayInputStream(new byte[2]));throw new AssertionError();}catch(IOException ok){}
 System.out.println("PASS: costs, dates, CSV, disposal, nested folders, replacement, moves, cycle guard, persistence");
 }
}

