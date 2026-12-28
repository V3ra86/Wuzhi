package cn.wuzhi.offline;
import java.io.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.math.*;
import java.util.*;
import java.util.zip.*;
import java.nio.charset.StandardCharsets;

class Book {
 static final String[] states={"使用中","闲置","借出","已出售","已报废","已退货","已损坏","已丢失"};
 static String today(){return LocalDate.now().toString();}
 static String id(){return UUID.randomUUID().toString();}
 static long cents(String s){
  if(!s.matches("[0-9]{1,10}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("金额需为非负数字，最多两位小数");
  return new BigDecimal(s).movePointRight(2).longValueExact();
 }
 static String yuan(long c){return BigDecimal.valueOf(c,2).toPlainString();}
 static String cash(double c){return String.format(Locale.US,"¥%,.2f",c/100);}
 static String date(String s){
  String a=s.length()==4?s+"-01-01":s.length()==7?s+"-01":s;
  LocalDate z=LocalDate.parse(a);
  if(z.getYear()<1||z.getYear()>9999||z.isAfter(LocalDate.now()))throw new IllegalArgumentException("日期超出范围");
  return a;
 }
 static class R extends LinkedHashMap<String,String>{
  R(String type){put("id",id());put("type",type);}
  String v(String k){return getOrDefault(k,"");}
  long num(String k){return v(k).isEmpty()?0:Long.parseLong(v(k));}
  R set(String k,Object v){put(k,String.valueOf(v));return this;}
  boolean is(String type){return v("type").equals(type);}
  String key(){return v("id");}
  String name(){return v("name");}
  boolean active(){return num("s")<3;}
  boolean live(){return v("bin").isEmpty();}
  long net(){return num("p")+num("m")-num("refund")-num("r");}
  long days(){if(v("date").equals("?"))return 0;return Math.max(1,ChronoUnit.DAYS.between(LocalDate.parse(date(v("date"))),LocalDate.parse(active()?today():v("end")))+1);}
  double daily(){return days()==0?0:net()/(double)days();}
  String per(){return days()==0?"日均未知":(v("date").length()<10?"约":"")+cash(daily())+"/天";}
  void log(String s){set("events",today()+"   "+s+"\n"+v("events"));}
  R copy(){R r=new R(v("type"));r.putAll(this);return r;}
 }
 ArrayList<R> rows=new ArrayList<>();
 R prefs=new R("prefs");
 R find(String id){for(R r:rows)if(r.key().equals(id))return r;return null;}
 List<R> list(String type){List<R> l=new ArrayList<>();for(R r:rows)if(r.is(type)&&r.live())l.add(r);return l;}
 boolean inside(R r,String root){for(int i=0;i<=rows.size();i++){if(r==null||r.v("parent").isEmpty())return false;if(r.v("parent").equals(root))return true;r=find(r.v("parent"));}throw new IllegalArgumentException("不能循环嵌套");}
 String path(String key){R r=find(key);String t="";while(r!=null){t=r.name()+(t.isEmpty()?"":" / "+t);r=find(r.v("parent"));}return t;}
 void move(R r,String parent){
  R p=find(parent);
  if(!parent.isEmpty()&&(p==null||!p.is("folder")||p==r||p.key().equals(r.key())||inside(p,r.key())))throw new IllegalArgumentException("不能放入自身或子文件夹");
  if(!parent.equals(r.v("parent"))){r.log("移至 "+(p==null?"物品首页":path(parent)));r.set("parent",parent);}
 }
 R folder(String n,String parent){R f=new R("folder").set("name",n);move(f,parent);rows.add(f);return f;}
 List<R> members(String key,boolean active){List<R> a=new ArrayList<>();for(R r:list("item"))if((!active||r.active())&&(key.isEmpty()||inside(r,key)))a.add(r);return a;}
 static class Total {
  long price,net,est,refund;double day;int known,valued;
  Total(List<R> a){for(R r:a){price+=r.num("p");net+=r.net();day+=r.daily();refund+=r.num("refund");if(r.days()>0)known++;if(r.active()&&!r.v("est").isEmpty()){est+=r.num("est");valued++;}}}
 }
 static void check(R r){
  if(r.name().trim().isEmpty())throw new IllegalArgumentException("请填名称");
  if(r.is("sub"))Billing.validate(r);
  if(r.is("item")){
   if(r.num("s")<0||r.num("s")>=states.length)throw new IllegalArgumentException("状态错误");
   if(!r.v("date").equals("?"))date(r.v("date"));
   if(!r.active()){date(r.v("end"));LocalDate.parse(r.v("end"));if(!r.v("date").equals("?")&&r.v("end").compareTo(date(r.v("date")))<0)throw new IllegalArgumentException("处置不能早于购买");}
   for(String k:"p m refund r u est goal qty low".split(" "))if(r.num(k)<0||r.num(k)>999999999999L)throw new IllegalArgumentException("数值超出范围");
   if(r.num("refund")>r.num("p"))throw new IllegalArgumentException("退款超过实付");
  }
 }
 static void str(DataOutputStream o,String s)throws IOException{byte[] b=s.getBytes(StandardCharsets.UTF_8);o.writeInt(b.length);o.write(b);}
 static String read(DataInputStream in)throws IOException{int n=in.readInt();if(n<0||n>1000000)throw new IOException("记录长度错误");byte[] b=new byte[n];in.readFully(b);return new String(b,StandardCharsets.UTF_8);}
 void write(OutputStream os)throws IOException{
  DataOutputStream out=new DataOutputStream(new BufferedOutputStream(os));out.writeUTF("WUZHI-1");out.writeInt(rows.size()+1);
  ArrayList<R> all=new ArrayList<>(rows);all.add(prefs);for(R r:all){out.writeInt(r.size());for(Map.Entry<String,String> e:r.entrySet()){str(out,e.getKey());str(out,e.getValue());}}out.flush();
 }
 static Book load(InputStream is)throws IOException{
  DataInputStream in=new DataInputStream(is);if(!in.readUTF().equals("WUZHI-1"))throw new IOException("不是物值备份");Book b=new Book();
  int count=in.readInt();if(count<1||count>30000)throw new IOException("条数异常");Set<String> ids=new HashSet<>();
  for(int j=0;j<count;j++){R r=new R("");int size=in.readInt();if(size<2||size>200)throw new IOException();for(int i=0;i<size;i++)r.put(read(in),read(in));
   if(!ids.add(r.key())||r.key().isEmpty())throw new IOException("重复记录");
   if(j==count-1){if(!r.is("prefs"))throw new IOException();b.prefs=r;}else{check(r);b.rows.add(r);}
  }
  for(R r:b.rows)if(!r.v("parent").isEmpty()){R p=b.find(r.v("parent"));if(p==null||!p.is("folder")||b.inside(r,r.key()))throw new IOException("文件夹异常");}
  return b;
 }
 static String quote(String s){return "\""+(s.matches("^[=+@-].*")?"'":"")+s.replace("\"","\"\"")+"\"";}
 String csv(){StringBuilder b=new StringBuilder("\ufeff名称,实付,日期,分类,文件夹,状态,维修,退款,回收,净支出,使用次数\r\n");for(R r:list("item"))b.append(quote(r.name())+","+yuan(r.num("p"))+","+r.v("date")+","+quote(r.v("cat"))+","+quote(path(r.v("parent")))+","+states[(int)r.num("s")]+","+yuan(r.num("m"))+","+yuan(r.num("refund"))+","+yuan(r.num("r"))+","+yuan(r.net())+","+r.num("u")+"\r\n");return b.toString();}
 static List<String> fields(String line){List<String>a=new ArrayList<>();boolean q=false;String s="";for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(q&&i+1<line.length()&&line.charAt(i+1)=='"'){s+=c;i++;}else q=!q;}else if(!q&&",，\t".indexOf(c)>=0){a.add(s.trim());s="";}else s+=c;}if(q)throw new IllegalArgumentException("引号不成对");a.add(s.trim());return a;}
 static R parse(String line){List<String>a=fields(line);if(a.size()<2)throw new IllegalArgumentException("需要名称、实付");R r=new R("item").set("name",a.get(0)).set("p",cents(a.get(1))).set("date",a.size()>2&&!a.get(2).isEmpty()?a.get(2):today()).set("cat",a.size()>3?a.get(3):"未分类");check(r);return r;}
}
