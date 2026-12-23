package cn.wuzhi.offline;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.nio.file.Files;import java.nio.file.StandardCopyOption;
import android.net.Uri;
import android.text.InputType;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.time.*;
import java.util.function.Consumer;
import static cn.wuzhi.offline.Book.*;
public class Main extends Activity {
 Book b=new Book();
 int navy=0xff0e2853,orange=0xffff8629,white=Color.WHITE,ink,paper,bg,mut,soft,accent;
 boolean dark,mask;
 LinearLayout root,body;
 ScrollView sc;
 ArrayDeque<Runnable> back=new ArrayDeque<>();
 Runnable current;
 int tab,sort,state=-1;String term="",cat="",year="",scope="";
 String[] mods={"批量录入与复制","位置管理","自定义分类与标签","置顶","紧凑列表","模糊购买日期","凭证与附件","到期提醒","物品时间线","借用管理","组合文件夹与配件","耗材库存","退款与价保","目标日均成本","使用评价与心愿回顾","买前查重","闲置整理","年度报告","自动快照","回收站"};
 boolean on(int i){String v=b.prefs.v("f"+i);return v.isEmpty()?i==0||i==10||i>=18:v.equals("1");}
 File file(String n){return new File(getFilesDir(),n);}
 Book read(String n)throws Exception{try(FileInputStream f=new FileInputStream(file(n))){return Book.load(new BufferedInputStream(f));}}
 void store(Book data,String n)throws IOException{File tmp=file(n+".writing");try(FileOutputStream s=new FileOutputStream(tmp)){data.write(s);s.getFD().sync();}Files.move(tmp.toPath(),file(n).toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
 void save(){try{if(on(18)&&file("live").exists())store(read("live"),"previous");store(b,"live");}catch(Exception ex){try{b=read("live");}catch(Exception ignored){}throw new IllegalStateException("保存失败，请检查可用空间");}}
 public void onCreate(Bundle stateBundle){super.onCreate(stateBundle);if(file("live").exists()||file("live.bak").exists())try{b=read("live");}catch(Exception e){new AlertDialog.Builder(this).setMessage("读取异常，已停止写入。请保留本机数据。").setCancelable(false).setPositiveButton("关闭",(a,i)->finish()).show();return;}
 root=col();setContentView(root);root.setOnApplyWindowInsetsListener((v,w)->{v.setPadding(w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());return w;});
 home(0);}
 int dp(float d){return (int)(d*getResources().getDisplayMetrics().density+.5);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(ViewGroup p){LinearLayout r=col();r.setOrientation(0);r.setGravity(Gravity.CENTER_VERTICAL);p.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;}
 void pad(View v,int h,int y){v.setPadding(dp(h),dp(y),dp(h),dp(y));}
 void color(View v,int c,int radius){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(radius));v.setBackground(g);}
 void grow(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
 TextView text(ViewGroup p,String s,int size,int c,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(c);if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);v.setGravity(Gravity.CENTER_VERTICAL);pad(v,0,3);p.addView(v);return v;}
 void safe(Runnable r){try{r.run();}catch(Exception ex){msg(ex instanceof java.time.DateTimeException?"请检查日期格式，如 2025-06-01":ex instanceof NumberFormatException?"请填写正确数字":ex.getMessage()==null?"操作未完成":ex.getMessage());}}
 void click(View v,Runnable r){v.setOnClickListener(w->safe(r));}
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 TextView btn(ViewGroup p,String n,Runnable r){TextView v=text(p,n,15,accent,true);pad(v,10,9);v.setMinHeight(dp(46));v.setGravity(Gravity.CENTER);click(v,r);return v;}
 TextView primary(String n,Runnable r){TextView v=btn(body,n,r);color(v,orange,16);v.setTextColor(0xff08172a);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(10),0,dp(12));v.setLayoutParams(lp);return v;}
 LinearLayout card(){LinearLayout l=col();color(l,paper,18);pad(l,15,on(4)?8:13);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);body.addView(l,p);return l;}
 void note(String s){TextView v=text(body,s,13,mut,false);pad(v,3,8);}
 void title(String s){TextView v=text(body,s,17,ink,true);pad(v,2,10);}
 void link(String n,String sub,Runnable r){LinearLayout l=row(card()),c=col();l.addView(c);grow(c);text(c,n,16,ink,true);if(!sub.isEmpty())text(c,sub,13,mut,false);text(l,"  ›",22,accent,true);click((View)l.getParent(),r);}
 void confirm(String t,Runnable r){new AlertDialog.Builder(this).setMessage(t).setNegativeButton("取消",null).setPositiveButton("确定",(a,i)->safe(r)).show();}
 void choose(String t,List<String>a,Consumer<Integer> f){new AlertDialog.Builder(this).setTitle(t).setItems(a.toArray(new String[0]),(d,i)->safe(()->f.accept(i))).show();}
 void prompt(String t,String s,Consumer<String> f){EditText e=new EditText(this);e.setSingleLine();e.setText(s);e.setSelection(s.length());new AlertDialog.Builder(this).setTitle(t).setView(e).setPositiveButton("确定",(a,i)->safe(()->f.accept(val(e)))).setNegativeButton("取消",null).show();}
 EditText field(ViewGroup p,String t,String value,boolean num){text(p,t,13,mut,false);EditText e=new EditText(this);e.setTextColor(ink);e.setTextSize(16);e.setSingleLine();if(num)e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);e.setText(value);e.setSelectAllOnFocus(true);color(e,paper,13);pad(e,13,11);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);p.addView(e,lp);boolean past=Arrays.asList("购买日期","日期","处置日","损坏日期","丢失日期").contains(t);if(past||Arrays.asList("预计归还日","提醒日期","保修截止日").contains(t))calendarField(e,past,!past,t.equals("购买日期")&&on(5));return e;}
 String val(EditText v){return v.getText().toString().trim();}
 void go(Runnable r){if(current!=null)back.push(current);current=r;r.run();}
 void refresh(){current.run();}
 void pop(){if(back.isEmpty())home(tab);else{current=back.pop();refresh();}}
 @Override public void onBackPressed(){if(!back.isEmpty())pop();else if(tab!=0)home(0);else super.onBackPressed();}
 void home(int t){tab=t;cat=year=term=scope="";state=t==1?-2:-1;back.clear();current=()->{if(tab==0)show("");if(tab==1)stats();if(tab==2)wishes();if(tab==3)mine();};refresh();}
 LinearLayout page(String s){
 dark=b.prefs.v("dark").equals("1");ink=dark?white:0xff101216;paper=dark?0xff151b26:white;bg=dark?0xff080b10:0xfff4f6fa;mut=dark?0xffbac4d4:0xff586479;soft=dark?0xff22324e:0xffe5ecf8;accent=dark?orange:navy;
 View focus=getCurrentFocus();if(focus!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(focus.getWindowToken(),0);
 root.removeAllViews();root.setBackgroundColor(bg);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(paper);getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 LinearLayout head=row(root);pad(head,10,6);if(!back.isEmpty())btn(head,"‹",this::pop).setTextSize(29);TextView name=text(head,s,back.isEmpty()?25:20,ink,true);pad(name,6,4);grow(name);name.setMaxLines(2);
 sc=new ScrollView(this);body=col();pad(body,15,6);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
 if(back.isEmpty()){LinearLayout nav=row(root);nav.setBackgroundColor(paper);pad(nav,4,6);String[] labels={"物品","统计","＋","心愿","我的"};for(int i=0;i<5;i++){int j=i<2?i:i-1;LinearLayout box=col();nav.addView(box);grow(box);box.setGravity(Gravity.CENTER);
 if(i==2){TextView v=btn(box,"＋",()->add(""));v.setTextColor(navy);v.setTextSize(24);color(v,orange,18);v.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));continue;}
 View icon=new Symbol(i,tab==j?orange:mut);box.addView(icon,new LinearLayout.LayoutParams(dp(44),dp(28)));if(tab==j)color(icon,navy,13);text(box,labels[i],12,tab==j?accent:mut,true).setGravity(Gravity.CENTER);click(box,()->home(j));}}
 return head;}
 class Symbol extends View {int what,tone;Symbol(int w,int c){super(Main.this);what=w;tone=c;}protected void onDraw(Canvas c){Paint p=new Paint(1);p.setColor(tone);p.setStrokeWidth(2);p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);c.translate(getWidth()/2f,getHeight()/2f);c.scale(dp(1.0f)*.85f,dp(1.0f)*.85f);Path a=new Path();
 if(what==0){a.moveTo(-10,-5);a.lineTo(0,-11);a.lineTo(10,-5);a.lineTo(10,6);a.lineTo(0,11);a.lineTo(-10,6);a.close();a.moveTo(-10,-5);a.lineTo(0,0);a.lineTo(10,-5);a.moveTo(0,0);a.lineTo(0,11);}
 if(what==1){p.setStrokeWidth(4);c.drawLine(-7,8,-7,0,p);c.drawLine(0,8,0,-9,p);c.drawLine(7,8,7,-5,p);}
 if(what==3){a.moveTo(0,10);a.cubicTo(-22,-4,-5,-15,0,-6);a.cubicTo(5,-15,22,-4,0,10);}
 if(what==4){c.drawCircle(0,-6,4,p);c.drawArc(-9,1,9,16,180,180,false,p);}
 if(what==5){a.moveTo(-11,-8);a.lineTo(-3,-8);a.lineTo(0,-5);a.lineTo(11,-5);a.lineTo(11,9);a.lineTo(-11,9);a.close();c.drawLine(-10,-1,10,-1,p);}
 if(what==6){c.drawRoundRect(-7,-12,7,12,3,3,p);c.drawLine(-2,9,2,9,p);}
 if(what==7){c.drawRoundRect(-12,-8,12,7,2,2,p);c.drawLine(-14,10,14,10,p);}
 if(what==8){c.drawCircle(-2,-2,7,p);c.drawLine(4,4,10,10,p);}
 c.drawPath(a,p);}}
 void sumCard(List<R>a,String t,boolean filters){Total sum=new Total(a);LinearLayout l=card();color(l,navy,21);LinearLayout top=row(l);grow(text(top,t+" · "+a.size()+" 件",14,white,true));if(filters){btn(top,"筛选",()->go(this::filter)).setTextColor(white);if(tab==0)btn(top,"排序",()->choose("排序",Arrays.asList("默认","日均从高到低","价格从高到低","持有最久","最近购入"),i->{sort=i;refresh();})).setTextColor(white);}
 View divider=new View(this);divider.setBackgroundColor(0x35ffffff);l.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
 LinearLayout cols=row(l);for(int i=0;i<2;i++){LinearLayout c=col();cols.addView(c);grow(c);pad(c,2,10);text(c,i==0?"购入总额":"日均成本合计",13,0xffd8e4fa,false);String value=mask?"••••":i==0?cash(sum.price):cash(sum.day)+"/天";text(c,value,value.length()>10?16:21,i==0?white:0xffff9948,true);}
 click(cols,()->{mask=!mask;refresh();});if(sum.known<a.size())text(l,"未知购买日期的物品不计入日均",12,white,false);}

 List<String> cats(){LinkedHashSet<String> set=new LinkedHashSet<>(Arrays.asList("数码","影音","穿戴","生活","未分类"));for(R r:b.list("item"))set.add(r.v("cat"));set.remove("");return new ArrayList<>(set);}
 boolean filtered(){return !term.isEmpty()||!cat.isEmpty()||!year.isEmpty()||state!=(tab==1?-2:-1);}
 List<R> selected(String key){List<R>a=new ArrayList<>();for(R r:b.members(key,false)){
 if(state==-1&&!r.active()||state>=0&&r.num("s")!=state||state==-2&&r.num("s")==5&&tab==1)continue;
 if(!cat.isEmpty()&&!r.v("cat").equals(cat)||!r.v("date").startsWith(year))continue;
 String q=r.name()+" "+r.v("model")+" "+r.v("loc")+" "+r.v("tags")+" "+b.path(r.v("parent"));if(q.toLowerCase().contains(term.toLowerCase()))a.add(r);}
 a.sort((x,y)->{if(on(3)&&x.num("pin")!=y.num("pin"))return Long.compare(y.num("pin"),x.num("pin"));switch(sort){case 1:return Double.compare(y.daily(),x.daily());case 2:return Long.compare(y.num("p"),x.num("p"));case 3:return Long.compare(y.days(),x.days());case 4:return y.v("date").compareTo(x.v("date"));}return 0;});return a;}
 void filter(){page("筛选");List<String> opts=new ArrayList<>(Arrays.asList("全部状态","当前持有"));opts.addAll(Arrays.asList(states));link("状态",opts.get(state+2),()->choose("状态",opts,i->{state=i-2;refresh();}));List<String> c=cats();c.add(0,"全部分类");link("分类",cat.isEmpty()?"全部":cat,()->choose("分类",c,i->{cat=i==0?"":c.get(i);refresh();}));EditText y=field(body,"购买年份（留空为全部）",year,true);primary("查看结果",()->{year=val(y);pop();});btn(body,"恢复默认",()->{year=cat=term="";state=tab==1?-2:-1;pop();});}
 void chips(){HorizontalScrollView h=new HorizontalScrollView(this);h.setHorizontalScrollBarEnabled(false);body.addView(h);LinearLayout l=row(h);List<String> a=cats();a.add(0,"全部");for(String n:a){String k=n.equals("全部")?"":n;TextView v=btn(l,n,()->{cat=k;refresh();});v.setTextSize(13);v.setMinHeight(dp(36));if(cat.equals(k)){color(v,dark?orange:navy,18);v.setTextColor(dark?navy:white);}LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(0,dp(3),dp(4),dp(12));v.setLayoutParams(lp);}}
 void show(String key){R f=b.find(key);if(!key.isEmpty()&&f==null){home(0);return;}
 LinearLayout h=page(f==null?"物值":f.name());View search=new Symbol(8,ink);h.addView(search,new LinearLayout.LayoutParams(dp(44),dp(44)));click(search,()->prompt("搜索物品、位置或文件夹",term,v->{term=v;refresh();}));
 if(f==null)btn(h,dark?"☀":"☾",this::theme).setTextSize(24);else {View cover=picture(f,dp(42),accent);h.addView(cover,dp(42),dp(42));click(cover,()->selectIcon(f));btn(h,"管理",()->manage(f));}
 List<R>a=selected(key);sumCard(a,state==-1?"当前持有":state==-2?"全部档案":states[state],true);
 if(f!=null){List<R> all=b.members(key,false);all.removeIf(x->x.num("s")==5);Total t=new Total(all);note(mask?"含历史 · ••••":"含历史净支出 "+cash(t.net)+"   ·   现有净支出 "+cash(new Total(b.members(key,true)).net));if(!mask)note("当前日均按各件持有成本相加。累计净支出含已处置的旧件，移走的物品随新组合统计。");primary("＋  添加物品或子文件夹",()->add(key));}
 chips();if(filtered())btn(body,"清除筛选  "+term+"  "+year,()->{term=cat=year="";state=-1;refresh();});
 if(f==null&&on(7)){int n=due().size();if(n>0)link("近期提醒 · "+n+" 项","点击查看",()->go(this::reminders));}
 boolean flat=!on(10)||filtered();int count=0;
 if(!flat)for(R folder:b.list("folder"))if(folder.v("parent").equals(key)){List<R> members=b.members(folder.key(),true);Total t=new Total(members);tile(folder,members.size()+" 件    "+(mask?"••••":cash(t.price)),mask?"••••":cash(t.day)+"/天","组合");count++;}
 for(R r:a)if(flat||r.v("parent").equals(key)){itemTile(r);count++;}
 if(f==null&&state==-1){boolean grey=false;for(R r:b.members("",false))if((r.num("s")==4||r.num("s")>=6)&&(flat||r.v("parent").isEmpty())&&(cat.isEmpty()||cat.equals(r.v("cat")))&&r.v("date").startsWith(year)&&(r.name()+" "+r.v("tags")+" "+r.v("loc")+" "+r.v("model")).toLowerCase().contains(term.toLowerCase())){if(!grey)note("已损坏、丢失或报废 · 不计入当前持有");grey=true;itemTile(r);count++;}}if(count==0&&(f==null||b.members(key,false).isEmpty()||filtered())){title(filtered()?"没有符合条件的物品":"从第一件物品开始");note("可先录入手机，再在详情中添加手机壳和贴膜。组装电脑也可直接新建文件夹。");primary("新增物品",()->go(()->edit(null,key,null,null)));if(on(10))btn(body,"新建组合文件夹",()->newFolder(key));}
 if(f!=null&&!filtered()){List<R> past=b.members(key,false);past.removeIf(R::active);if(!past.isEmpty()){title("已换下与处置历史");for(R r:past)itemTile(r);}}
 }
 void itemTile(R r){long n=r.days();String age=n==0?"日期未知":n<60?n+" 天":n<365?n/30+" 个月":n/365+"年"+(n%365/30>0?n%365/30+"月":"");tile(r,mask?"••••":cash(r.num("p"))+" · "+r.per(),age,states[(int)r.num("s")]);}
 void tile(R r,String sub,String right,String tag){
 LinearLayout base=card(),l=row(base);int size=dp(on(4)?40:55);
 boolean green=r.is("item")&&r.num("s")==0,grey=r.is("item")&&!r.active();
 if(green||grey)color(base,green?(dark?0xff55dc87:0xff7ff1a3):(dark?0xff39404b:0xffd8dce1),18);
 int fg=green?0xff082f21:ink,secondary=green?0xff154532:grey?(dark?0xffe5e9ee:0xff394553):accent;
 View icon=picture(r,size,green?fg:navy);
 if(green&&Icons.pick(r).startsWith("立:"))color(icon,0x47ffffff,14);if(!green)color(icon,grey?0xffe6e9ee:0xffe9eff9,13);
 if(grey){ColorMatrix cm=new ColorMatrix();cm.setSaturation(0);Paint greyPaint=new Paint();greyPaint.setColorFilter(new ColorMatrixColorFilter(cm));icon.setLayerType(View.LAYER_TYPE_HARDWARE,greyPaint);}
 l.addView(icon,new LinearLayout.LayoutParams(size,size));click(icon,()->selectIcon(r));
 LinearLayout c=col();l.addView(c);grow(c);pad(c,10,1);TextView n=text(c,(on(3)&&r.num("pin")==1?"★ ":"")+r.name(),16,fg,true);n.setMaxLines(2);text(c,sub,12,secondary,false);
 LinearLayout end=col();end.setGravity(Gravity.END);l.addView(end);TextView duration=text(end,right,14,fg,true);duration.setMaxWidth(dp(104));duration.setGravity(Gravity.END);text(end,tag,12,green||grey?secondary:mut,false).setGravity(Gravity.END);
 click(base,()->go(()->{if(r.is("folder"))show(r.key());else detail(r);}));}
 void add(String key){List<String> l=new ArrayList<>();l.add("新增物品");if(on(10))l.add("新建组合文件夹");if(on(0)){l.add("批量录入 / CSV");l.add("复制已有物品");}if(on(10)&&!key.isEmpty())l.add("从已有物品移入");l.add("添加心愿");
 choose("添加到 "+(key.isEmpty()?"物品首页":b.path(key)),l,i->{switch(l.get(i)){case "新建组合文件夹":newFolder(key);break;case "从已有物品移入":go(()->multi(key,false));break;case "批量录入 / CSV":go(()->bulk(key,""));break;case "复制已有物品":pickItem(r->go(()->edit(null,key,null,r)));break;case "添加心愿":go(this::wishForm);break;default:go(()->edit(null,key,null,null));}});}
 void newFolder(String key){prompt("新建文件夹，如 主机、手机套装","",n->{if(n.isEmpty())return;R f=b.folder(n,key);save();term=cat=year="";state=-1;go(()->show(f.key()));});}
 void pickItem(Consumer<R> fn){List<R>a=b.members("",true);List<String>labels=new ArrayList<>();for(R r:a)labels.add(r.name()+"    "+b.path(r.v("parent")));if(a.isEmpty()){msg("还没有物品");return;}choose("选择物品",labels,i->fn.accept(a.get(i)));}
 void destination(R r,Consumer<String> fn){List<String> names=new ArrayList<>(),ids=new ArrayList<>();names.add("物品首页");ids.add("");for(R f:b.list("folder"))if(f!=r&&!b.inside(f,r.key())){names.add(b.path(f.key()));ids.add(f.key());}choose("移动到",names,i->fn.accept(ids.get(i)));}
 void manage(R f){choose("管理组合",Arrays.asList("重命名","移入已有物品","移动整个文件夹","解散文件夹，保留物品","选择文件夹封面","从相册选择封面"),i->{if(i==4)selectIcon(f);if(i==5)pickMedia(f,true);if(i==0)prompt("文件夹名称",f.name(),n->{if(!n.isEmpty()){f.set("name",n);save();refresh();}});if(i==1)go(()->multi(f.key(),false));if(i==2)destination(f,k->{b.move(f,k);save();home(0);});if(i==3)confirm("解散后，内容将移到上一级。",()->{for(R x:b.rows)if(x.v("parent").equals(f.key()))b.move(x,f.v("parent"));b.rows.remove(f);save();home(0);});});}
 void multi(String key,boolean loc){page(loc?"批量修改存放位置":"选择要移入的物品");List<R> picked=new ArrayList<>();for(R r:b.members("",true))if(loc||!r.v("parent").equals(key)){CheckBox c=new CheckBox(this);c.setTextColor(ink);c.setText(r.name()+"  ·  "+(loc?r.v("loc"):b.path(r.v("parent"))));c.setOnCheckedChangeListener((v,y)->{if(y)picked.add(r);else picked.remove(r);});body.addView(c);}
 EditText place=loc?field(body,"存放位置","",false):null;primary("确认移动",()->{for(R r:picked)if(loc)r.set("loc",val(place));else b.move(r,key);save();pop();});}

 void edit(R original,String folder,R wish,R source){
 boolean replacement=source!=null&&folder.startsWith("!");String dest=replacement?folder.substring(1):folder;
 page(replacement?"更换配件":original==null?"新增物品":"编辑物品");
 R x=original==null?new R("item").set("date",today()).set("parent",dest).set("cat","数码"):original.copy();
 if(source!=null)x.set("name",source.name()).set("cat",source.v("cat")).set("p",source.num("p"));
 if(wish!=null)x.set("name",wish.name()).set("p",wish.num("p"));
 if(!dest.isEmpty())note("归入  "+b.path(dest));
 EditText name=field(body,"名称",x.name(),false),price=field(body,"实付金额（元）",x.containsKey("p")?yuan(x.num("p")):"",true),dateIn=field(body,"购买日期",x.v("date"),false);
 iconField(x,name);TextView category=btn(body,"分类    "+x.v("cat")+"  ›",()->{});click(category,()->{List<String> cs=cats();if(on(2))cs.add("＋ 新分类");Consumer<String> update=v->{if(!v.isEmpty()){x.set("cat",v);category.setText("分类    "+v+"  ›");}};choose("分类",cs,i->{if(cs.get(i).equals("＋ 新分类"))prompt("新增分类","",update);else update.accept(cs.get(i));});});
 if(on(10)){TextView location=btn(body,"文件夹   "+(dest.isEmpty()?"物品首页":b.path(dest))+"  ›",()->{});click(location,()->destination(x,k->{x.set("parent",k);location.setText("文件夹  "+(k.isEmpty()?"物品首页":b.path(k)));}));}
 String[] oldActions={"报废并留档","出售并留档","移回首页并闲置"};int[] act={0};EditText recover=null;
 if(replacement){title("换下的 "+source.name());TextView old=btn(body,oldActions[0],()->{});click(old,()->choose("旧件处理",Arrays.asList(oldActions),i->{act[0]=i;old.setText(oldActions[i]);}));recover=field(body,"旧件实际回收（元）","0",true);note("本次更换日期为今天。旧件留档时，仍计入原组合的历史净支出。");}
 final EditText recovery=recover;
 LinearLayout extra=col();TextView more=btn(body,"更多信息与费用  ﹀",()->extra.setVisibility(extra.getVisibility()==View.GONE?View.VISIBLE:View.GONE));body.addView(extra);extra.setVisibility(View.GONE);
 Map<String,EditText> map=new LinkedHashMap<>();
 String spec="model:品牌型号,note:备注,m:累计维修支出,u:使用次数,est:预计二手价值,warranty:保修截止日";
 if(on(1))spec+=",loc:存放位置";if(on(2))spec+=",tags:标签";if(on(6))spec+=",order:订单编号,sn:序列号,platform:购买平台";if(on(7))spec+=",due:提醒日期,reason:提醒事项";if(on(9))spec+=",person:借给谁,return:预计归还日";if(on(11))spec+=",qty:剩余库存,low:低库存阈值";if(on(12))spec+=",refund:累计退款";if(on(13))spec+=",goal:目标日均成本";
 for(String kv:spec.split(",")){String[] pair=kv.split(":");String k=pair[0];boolean currency=Arrays.asList("m","est","refund","goal").contains(k);map.put(k,field(extra,pair[1]+(currency?"（元）":""),currency&&!x.v(k).isEmpty()?yuan(x.num(k)):x.v(k),currency||Arrays.asList("qty","low","u").contains(k)));}
 note("保存后可在详情中添加照片、记录使用或变更状态。");
 primary(replacement?"确认更换":"保存物品",()->{
 String dt=val(dateIn);if(!on(5)&&dt.length()!=10&&!dt.equals(x.v("date")))throw new IllegalArgumentException("日期示例 2025-01-01");
 x.set("name",val(name)).set("p",cents(val(price))).set("date",dt);
 for(String k:map.keySet()){String v=val(map.get(k));if(!v.isEmpty()){if(Arrays.asList("m","est","refund","goal").contains(k))v=""+cents(v);if(Arrays.asList("warranty","due","return").contains(k))LocalDate.parse(v);}x.set(k,v);}
 if(x.num("s")==5)x.set("refund",x.num("p"));check(x);
 if(replacement){long money=cents(val(recovery));if(act[0]==2){source.set("s",1);b.move(source,"");}else source.set("s",act[0]==0?4:3).set("end",today()).set("r",money);source.log("换下，替换为 "+x.name());x.log("替换 "+source.name());}
 if(original==null){x.log("购入 "+cash(x.num("p")));b.rows.add(0,x);}else{if(x.num("m")!=original.num("m"))x.log("维修累计 "+cash(x.num("m")));if(!x.v("parent").equals(original.v("parent")))x.log("移至 "+b.path(x.v("parent")));original.putAll(x);}
 if(wish!=null){wish.set("result","已购入").set("linked",x.key());}
 save();if(replacement||wish!=null){home(0);if(!x.v("parent").isEmpty()&&on(10))go(()->show(x.v("parent")));}else pop();});
 }
 void detail(R r){
 LinearLayout head=page(r.name());btn(head,"编辑",()->go(()->edit(r,r.v("parent"),null,null)));
 if(Icons.mode(r).equals(Icons.PHOTO)){Bitmap img=thumbnail(r.v("photo"),dp(340));if(img!=null){ImageView v=new ImageView(this);v.setImageBitmap(img);body.addView(v,-1,dp(175));}}
 LinearLayout l=card();color(l,navy,20);text(l,r.v("cat")+"  ·  "+states[(int)r.num("s")]+"  ·  "+r.v("date")+(r.active()?"":" → "+r.v("end")),14,white,false);text(l,r.per(),25,orange,true);text(l,(r.days()==0?"持有时长未知":"持有 "+r.days()+" 天")+"    "+(r.num("u")>0?r.num("u")+" 次 · "+cash(r.net()/(double)r.num("u"))+"/次":"未记录使用"),14,white,false);
 l=card();text(l,"实际净支出     "+cash(r.net()),18,ink,true);text(l,"实付 "+cash(r.num("p"))+"   ＋  维修 "+cash(r.num("m"))+"\n− 退款 "+cash(r.num("refund"))+"   −  回收 "+cash(r.num("r")),14,mut,false);
 if(!r.v("est").isEmpty())text(l,"预计二手价值  "+cash(r.num("est")),14,mut,false);
 if(on(13)&&r.num("goal")>0&&r.days()>0&&r.active())text(l,"目标 "+cash(r.num("goal"))+"/天 · 还需 "+Math.max(0,(long)Math.ceil((double)r.net()/r.num("goal"))-r.days())+" 天",14,accent,true);
 for(String kv:("model:型号,note:备注,warranty:保修至"+(on(1)?",loc:位置":"")+(on(2)?",tags:标签":"")+(on(6)?",order:订单,sn:序列号,platform:平台":"")+(on(7)?",due:提醒日期,reason:事项":"")+(on(9)?",person:借给,return:归还日":"")).split(",")){String[] p=kv.split(":");if(!r.v(p[0]).isEmpty())text(l,p[1]+"   "+r.v(p[0]),14,mut,false);}
 if(r.active())primary("记一次使用",()->{r.set("u",r.num("u")+1).set("last",today());r.log("使用一次");save();refresh();});
 if(on(10)){title("组合管理");String key=r.v("parent");if(!key.isEmpty()){link(b.path(key),"查看整套与历史",()->go(()->show(key)));if(r.active())link("更换这件物品","旧件留档或移出，新件单独核算",()->go(()->edit(null,"!"+key,null,r)));}
 link("添加配件 / 建立子组合","例如手机壳、保护膜、手写笔",()->{String own=r.v("own");if(b.find(own)!=null&&own.equals(key)){add(own);return;}prompt("组合名称",r.name()+"套装",n->{if(n.isEmpty())return;R f=b.folder(n,key);b.move(r,f.key());r.set("own",f.key());save();go(()->show(f.key()));add(f.key());});});
 link("移动到其他文件夹","不更改购买记录",()->destination(r,k->{b.move(r,k);save();home(0);}));}
 title("物品操作");link("变更状态",states[(int)r.num("s")],()->change(r));
 link("选择图标",Icons.mode(r).replace("色:","描边 · ").replace("立:","立体 · "),()->selectIcon(r));link("选择或更换照片","从系统文件选择器复制到本机",()->pickMedia(r,true));
 if(on(6)){link("添加凭证","图片或 PDF",()->pickMedia(r,false));for(String k:r.keySet())if(k.startsWith("doc:"))link("凭证  "+(k.substring(4)),"导出副本",()->exportMedia(r.v(k)));}
 if(on(11)&&!r.v("qty").isEmpty()){title("库存 "+r.num("qty")+(r.num("qty")<=r.num("low")?" · 需要补货":""));LinearLayout bar=row(card());for(int n:new int[]{-1,1})grow(btn(bar,n>0?"＋ 1":"− 1",()->{r.set("qty",Math.max(0,r.num("qty")+n));save();refresh();}));}
 if(on(14))link("使用评价",r.v("review"),()->choose("满意度",Arrays.asList("非常值得","比较值得","一般","有些后悔","非常后悔"),i->choose("愿意复购吗？",Arrays.asList("愿意","不愿意","不确定"),j->{r.set("review",(5-i)+" 星 · "+new String[]{"愿意","不愿意","不确定"}[j]+"复购");save();refresh();})));
 if(on(3))btn(body,r.num("pin")==1?"取消置顶":"置顶",()->{r.set("pin",1-r.num("pin"));save();refresh();});
 if(on(0))btn(body,"复制为新物品",()->go(()->edit(null,r.v("parent"),null,r)));
 if(on(8)){title("时间线");text(card(),r.v("events"),14,mut,false);btn(body,"补记事件",()->prompt("事件说明","",s->{r.log(s);save();refresh();}));}
 btn(body,"删除物品",()->confirm((on(19)?"移入回收站：":"永久删除：")+r.name()+"？",()->{if(on(19))r.set("bin",1);else b.rows.remove(r);save();home(0);}));}
 final Map<String,Bitmap> iconCache=new HashMap<>();
 View picture(R r,int size,int tone){
  String icon=Icons.pick(r);
  Bitmap bitmap=null;
  if(icon.equals(Icons.PHOTO))bitmap=thumbnail(r.v("photo"),size);
  if(icon.startsWith("色:")||icon.startsWith("立:")){
   String key=(icon.startsWith("立:")?Icons.solidFiles:Icons.files).get(icon.substring(2));
   bitmap=iconCache.get(key);
   if(bitmap==null)try(InputStream s=getAssets().open(key)){BitmapFactory.Options opt=new BitmapFactory.Options();opt.inSampleSize=icon.startsWith("立:")?2:1;bitmap=BitmapFactory.decodeStream(s,null,opt);if(bitmap!=null)iconCache.put(key,bitmap);}catch(Exception ignored){}
  }
  if(bitmap!=null){ImageView image=new ImageView(this);image.setImageBitmap(bitmap);image.setContentDescription(icon);image.setScaleType(icon.equals(Icons.PHOTO)?ImageView.ScaleType.CENTER_CROP:ImageView.ScaleType.FIT_CENTER);return image;}
  return new Icons.Glyph(this,Icons.resolve(r),tone);
 }
 void picker(R x,Consumer<String> done){
  LinearLayout wrap=col();wrap.setBackgroundColor(bg);pad(wrap,10,10);
  LinearLayout top=row(wrap);TextView label=text(top,x.is("folder")?"文件夹封面":"物品图标",19,ink,true);grow(label);
  LinearLayout modes=row(wrap),styles=row(wrap);ScrollView scroll=new ScrollView(this);LinearLayout grid=col();scroll.addView(grid);wrap.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  Dialog dialog=new Dialog(this,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
  dialog.setContentView(wrap);btn(top,"取消",dialog::dismiss);
  Consumer<String> choose=k->{dialog.dismiss();done.accept(k);};
  grow(btn(modes,"自动识别",()->choose.accept(Icons.AUTO)));
  if(!x.v("photo").isEmpty())grow(btn(modes,"原照片",()->choose.accept(Icons.PHOTO)));
  TextView solid=btn(styles,"彩色立体",()->{}),colored=btn(styles,"彩色描边",()->{}),plain=btn(styles,"简洁线条",()->{});grow(solid);grow(colored);grow(plain);for(TextView t:new TextView[]{solid,colored,plain}){t.setTextSize(14);pad(t,2,6);}
  Consumer<Integer> draw=style->{boolean useColor=style==1;
   grid.removeAllViews();scroll.scrollTo(0,0);
   color(colored,useColor?orange:paper,14);colored.setTextColor(useColor?navy:ink);
   color(plain,style==2?orange:paper,14);plain.setTextColor(style==2?navy:ink);color(solid,style==0?orange:paper,14);solid.setTextColor(style==0?navy:ink);
   Map<String,List<String>> groups=style==0?Icons.solids:useColor?Icons.colors:Icons.groups;
   for(String group:groups.keySet()){
    TextView h=text(grid,group.equals("通用图案")?"通用图案 · 适合任何物品":group,15,mut,true);pad(h,5,12);
    int j=0;LinearLayout line=null;
    for(String n:groups.get(group)){
     if(j++%4==0)line=row(grid);
     LinearLayout cell=col();line.addView(cell);grow(cell);cell.setGravity(Gravity.CENTER);pad(cell,1,6);
     String k=style==0?"立:"+n:useColor?"色:"+n:n;R r=new R("item").set("icon",k);
     View v=picture(r,dp(48),navy);color(v,0xffedf2fb,14);
     cell.addView(v,dp(48),dp(48));TextView cap=text(cell,n,12,ink,false);cap.setGravity(Gravity.CENTER);
     if(k.equals(Icons.mode(x)))color(cell,soft,14);click(cell,()->choose.accept(k));
    }
    if(line!=null)while(j++%4!=0){View spacer=new View(this);line.addView(spacer);grow(spacer);}
   }
  };
  click(solid,()->draw.accept(0));click(colored,()->draw.accept(1));click(plain,()->draw.accept(2));draw.accept(Icons.paths.containsKey(Icons.mode(x))?2:Icons.mode(x).startsWith("色:")?1:0);
  wrap.setOnApplyWindowInsetsListener((v,w)->{v.setPadding(dp(12)+w.getSystemWindowInsetLeft(),dp(8)+w.getSystemWindowInsetTop(),dp(12)+w.getSystemWindowInsetRight(),dp(8)+w.getSystemWindowInsetBottom());return w;});
  dialog.show();
 }
 void selectIcon(R r){picker(r,k->{r.set("icon",k);save();refresh();});}
 void iconField(R x,EditText name){
  LinearLayout line=row(card());
  Runnable draw=()->{line.removeAllViews();R preview=x.copy().set("name",val(name));View icon=picture(preview,dp(48),navy);color(icon,0xffedf2fb,12);line.addView(icon,dp(48),dp(48));String mode=Icons.mode(preview);TextView label=text(line,"图标   "+mode.replace("色:","描边 · ").replace("立:","立体 · ")+(mode.equals(Icons.AUTO)?" · "+Icons.pick(preview).replace("色:","描边 · ").replace("立:","立体 · "):""),14,ink,true);pad(label,10,0);grow(label);text(line,"更换 ›",14,accent,true);};
  draw.run();click(line,()->picker(x,k->{x.set("icon",k);draw.run();}));
  name.addTextChangedListener(new android.text.TextWatcher(){public void onTextChanged(CharSequence s,int st,int b,int c){}public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void afterTextChanged(android.text.Editable e){if(Icons.AUTO.equals(Icons.mode(x)))draw.run();}});
 }
 DatePickerDialog calendar(String value,boolean past,boolean clear,Consumer<String> ok){
  LocalDate date=LocalDate.now();try{date=LocalDate.parse(value.length()==4?value+"-01-01":value.length()==7?value+"-01":value);}catch(Exception ignored){}
  DatePickerDialog dlg=new DatePickerDialog(this,dark?android.R.style.Theme_Material_Dialog_Alert:android.R.style.Theme_Material_Light_Dialog_Alert,(v,y,m,d)->ok.accept(LocalDate.of(y,m+1,d).toString()),date.getYear(),date.getMonthValue()-1,date.getDayOfMonth());
  if(past)dlg.getDatePicker().setMaxDate(System.currentTimeMillis());
  if(clear)dlg.setButton(DialogInterface.BUTTON_NEUTRAL,"清除",(v,i)->ok.accept(""));
  dlg.show();return dlg;
 }
 void calendarField(EditText e,boolean past,boolean clear,boolean fuzzy){
  e.setFocusable(false);e.setLongClickable(false);e.setHint("点击选择日期");e.setHintTextColor(mut);
  e.setCompoundDrawablesWithIntrinsicBounds(0,0,android.R.drawable.ic_menu_my_calendar,0);
  if(e.getCompoundDrawables()[2]!=null)e.getCompoundDrawables()[2].mutate().setTint(accent);
  click(e,()->calendar(val(e),past,clear,e::setText));
  if(fuzzy){LinearLayout bar=row((ViewGroup)e.getParent());
   for(String t:new String[]{"只记得年份","只记得月份","未知"})grow(btn(bar,t,()->{if(t.equals("未知"))e.setText("?");else calendar(val(e),true,false,s->e.setText(s.substring(0,t.equals("只记得年份")?4:7)));}));}
 }
 void statusForm(R r,int i){
  if(i<3){confirm("变更为"+states[i]+"？将恢复按购买日至今天计时，并清除原处置回收。",()->{if(r.num("s")==5)r.set("refund",0);r.set("s",i).set("r",0).set("end","");r.log(states[i]);save();refresh();});return;}
  go(()->{page(states[i]);EditText dt=field(body,i==6?"损坏日期":i==7?"丢失日期":"处置日",r.num("s")==i?r.v("end"):today(),false);
  EditText price=i==3||i==4?field(body,"实际回收金额",r.num("s")==i?yuan(r.num("r")):"0",true):null;
  note(i>=6?"标记后显示灰色卡片，停止计算持有天数。修好或找回时可改回使用中。":i==5?"按实付金额全额退款。":"归档后保留历史数据。");
  primary("确认"+states[i],()->{R x=r.copy().set("s",i).set("end",val(dt)).set("r",price==null?0:cents(val(price)));if(i==5)x.set("refund",x.num("p"));else if(r.num("s")==5)x.set("refund",0);check(x);r.putAll(x);r.log(states[i]+" · "+val(dt));save();pop();});});
 }
 void change(R r){List<String>a=new ArrayList<>(Arrays.asList(states));if(!on(12))a.remove("已退货");choose("变更状态",a,i->statusForm(r,Arrays.asList(states).indexOf(a.get(i))));}



 void stats(){LinearLayout l=page("统计");btn(l,"范围",()->{List<String> ids=new ArrayList<>(),names=new ArrayList<>();ids.add("");names.add("全部物品");for(R f:b.list("folder")){ids.add(f.key());names.add(b.path(f.key()));}choose("统计范围",names,i->{scope=ids.get(i);refresh();});});List<R>a=selected(scope);Total t=new Total(a);sumCard(a,scope.isEmpty()?"所选范围":b.path(scope),true);chips();if(mask)return;
 Map<String,Long> byCat=new TreeMap<>(),trend=new TreeMap<>();long idle=0;int active=0;for(R r:a){if(r.active())active++;if(r.num("s")==1)idle+=r.num("p");String c=r.v("cat"),dt=r.v("date");byCat.put(c,byCat.getOrDefault(c,0L)+r.num("p"));String m=dt.substring(0,Math.min(on(17)?4:7,dt.length()));trend.put(m,trend.getOrDefault(m,0L)+r.num("p"));}
 LinearLayout panel=card();text(panel,"当前持有 "+active+" 件    闲置购入额 "+cash(idle),15,ink,true);text(panel,"实际净支出 "+cash(t.net)+"\n估计二手价值 "+cash(t.est)+"（已估 "+t.valued+" 件）",14,mut,false);note("按购买日期筛选，归档物品按最终日均计算。全部状态不含全额退货。");bars("分类购入额",byCat);bars(on(17)?"年度购入回顾":"历史购入趋势",trend);title("日均成本排行");a.sort((x,y)->Double.compare(y.daily(),x.daily()));for(R r:a)if(r.days()>0)itemTile(r);}
 void bars(String n,Map<String,Long>a){if(a.isEmpty())return;title(n);LinearLayout panel=card();long max=Collections.max(a.values());for(String k:a.keySet()){text(panel,k+"     "+cash(a.get(k)),14,ink,true);LinearLayout line=row(panel);line.setWeightSum(1);color(line,soft,5);View fill=new View(this);color(fill,orange,5);line.addView(fill,new LinearLayout.LayoutParams(0,dp(7),a.get(k)/(float)Math.max(1,max)));}}
 void wishes(){page("心愿");link("值得换新吗？","比较同一时期的持有成本",()->go(()->sim("")));
 primary("＋  添加心愿",()->go(this::wishForm));long skipped=0;
 for(R w:b.list("wish")){if(!w.v("result").isEmpty()){if(on(14)){text(card(),w.name()+" · "+w.v("result"),14,mut,false);if(w.v("linked").isEmpty())skipped+=w.num("p");}continue;}
 LinearLayout p=card();text(p,w.name()+"   "+cash(w.num("p")),18,ink,true);text(p,w.v("why")+"\n"+(today().compareTo(w.v("until"))<0?"冷静至 "+w.v("until"):"冷静期已结束"),14,mut,false);
 if(on(15))for(R x:b.members("",true)){String n=w.name();for(int i=0;i<n.length()-1;i++)if(x.name().contains(n.substring(i,i+2))){text(p,"已有相似物品  "+x.name(),13,accent,true);break;}}
 LinearLayout buttons=row(p);btn(buttons,"模拟",()->go(()->sim(yuan(w.num("p")))));if(on(14))btn(buttons,"放弃",()->prompt("放弃理由","",s->{w.set("result","已放弃 "+s);save();refresh();}));btn(buttons,"转为已购",()->go(()->edit(null,"",w,null)));}
 if(on(14))note("放弃的预算合计 "+cash(skipped));}
 void wishForm(){page("添加心愿");EditText n=field(body,"名称","",false),p=field(body,"预算","",true),why=field(body,"购买理由","",false),cool=field(body,"冷静期（天）","7",true);primary("保存心愿",()->{long days=Long.parseLong(val(cool));if(days<0||days>3650||val(n).isEmpty())throw new IllegalArgumentException("检查名称和冷静天数");b.rows.add(new R("wish").set("name",val(n)).set("why",val(why)).set("p",cents(val(p))).set("until",LocalDate.now().plusDays(days)));save();home(2);});}
 void sim(String price){page("购买模拟");EditText p=field(body,"新物品实付",price,true),days=field(body,"持有天数","730",true),v=field(body,"期末残值","0",true),a=field(body,"旧物今天可售","0",true),e=field(body,"旧物期末残值","0",true);TextView result=text(card(),"填写价格和天数后计算",16,ink,true);primary("计算成本",()->{long d=Long.parseLong(val(days));if(d<1)throw new IllegalArgumentException("天数至少为 1");long cost=cents(val(p)),old=cents(val(a)),x=cost-cents(val(v)),y=old-cents(val(e));result.setText("换新 "+cash(x/(double)d)+"/天   继续用 "+cash(y/(double)d)+"/天\n当下补款 "+cash(cost-old)+"\n换新"+(x>=y?"多花 ":"少花 ")+cash(Math.abs(x-y)));});}
 void theme(){b.prefs.set("dark",dark?0:1);save();refresh();}
 void mine(){page("我的");LinearLayout l=card();color(l,navy,20);text(l,"物值    /    本地试用版",14,white,false);text(l,"功能管理     ›",22,orange,true);text(l,"自选常用功能，关闭后保留记录",13,white,false);click(l,()->go(this::settings));link("切换外观",dark?"深色":"浅色",this::theme);link("所有档案","含已出售、报废、退货",()->{home(0);state=-2;refresh();});
 if(on(0))link("批量录入","逐行填写、粘贴、CSV",()->go(()->bulk("","")));
 if(on(1))link("存放位置","批量移动",()->go(()->multi("",true)));
 if(on(7))link("提醒中心","未来七天及逾期",()->go(this::reminders));
 if(on(9))link("借用管理","借入、借出",()->go(this::loans));
 if(on(16))link("闲置整理","包含 90 天未记录使用的物品",()->go(()->{page("闲置整理");note("无记录不代表闲置，请手动确认。");for(R r:b.members("",true))if(r.num("s")==1||(r.v("last").isEmpty()?r.days()>90:r.v("last").compareTo(LocalDate.now().minusDays(90).toString())<=0))itemTile(r);}));
 link("备份、恢复与导出","含照片和附件 · 本机保存",()->go(this::files));if(on(19))link("回收站","恢复或永久删除",()->go(this::bin));
 note("0.2.2  ·  仅离线使用，无联网权限。卸载会清除本机数据，请提前导出备份。");note("立体图标来自 Microsoft Fluent Emoji · © Microsoft Corporation · MIT · github.com/microsoft/fluentui-emoji");note("描边图标来自 OpenMoji 15.1.0 · OpenMoji Contributors，SVG 转 PNG。openmoji.org · CC BY-SA 4.0 · creativecommons.org/licenses/by-sa/4.0/");}
 void settings(){page("功能管理");note("关闭仅隐藏入口。已记录的退款等仍计入成本。");LinearLayout actions=row(body);for(int i=0;i<2;i++){boolean all=i==1;grow(btn(actions,all?"全部开启":"恢复简洁模式",()->{for(int j=0;j<mods.length;j++)b.prefs.set("f"+j,all?"1":"");save();refresh();}));}
 for(int i=0;i<mods.length;i++){int key=i;if(i==0||i==6||i==13||i==18)title(i==0?"快速整理":i==6?"持有与维护":i==13?"消费决策":"数据保护");LinearLayout line=row(card());grow(text(line,mods[i],15,ink,true));Switch sw=new Switch(this);sw.setChecked(on(i));sw.setThumbTintList(android.content.res.ColorStateList.valueOf(white));sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{orange,0xff929bad}));line.addView(sw);sw.setOnCheckedChangeListener((v,y)->safe(()->{b.prefs.set("f"+key,y?1:0);save();}));click(line,sw::toggle);}}
 void bin(){page("回收站");for(R r:b.rows)if(!r.live())link(r.name(),"恢复或永久删除",()->choose(r.name(),Arrays.asList("恢复","永久删除"),i->{if(i==0){r.remove("bin");save();refresh();}else confirm("永久删除？",()->{b.rows.remove(r);save();refresh();});}));}
 List<String> due(){List<String> a=new ArrayList<>();String limit=LocalDate.now().plusDays(7).toString();for(R x:b.rows)if(x.live()&&x.active()){for(String k:Arrays.asList("due","return","warranty"))if(!x.v(k).isEmpty()&&x.v(k).compareTo(limit)<=0&&(!k.equals("return")||on(9)&&(x.is("borrow")||x.num("s")==2)))a.add(x.v(k)+"  "+x.name()+" · "+(k.equals("due")?x.v("reason"):k.equals("return")?"归还":"保修到期"));if(on(11)&&!x.v("qty").isEmpty()&&x.num("qty")<=x.num("low"))a.add(x.name()+" · 库存不足");}Collections.sort(a);return a;}
 void reminders(){page("提醒中心");note("应用内提醒 · 未来七天与逾期事项。在物品编辑页更新提醒日期。");for(String s:due())text(card(),s,15,ink,true);}
 void loans(){page("借用管理");title("借出");for(R r:b.members("",true))if(r.num("s")==2)itemTile(r);title("借入 · 不计入资产");for(R x:b.list("borrow"))link(x.name(),x.v("return")+" · 点击归还",()->confirm("已归还？",()->{b.rows.remove(x);save();refresh();}));primary("登记借入",()->prompt("物品与物主","",v->calendar(today(),false,false,dt->{LocalDate.parse(dt);if(v.isEmpty())return;b.rows.add(new R("borrow").set("name",v).set("return",dt));save();refresh();})));}
 void bulk(String key,String raw){page("批量录入");note("每行一件，用逗号或制表符分隔：名称、实付、日期、分类。后两列可空。仅导入基础四列。");
 EditText area=field(body,"粘贴表格或手动填写",raw,false);area.setSingleLine(false);area.setMinLines(5);area.setGravity(Gravity.TOP);area.setHint("内存条,299\n手机壳,39,2025-10-01,数码");
 btn(body,"填入组合模板 · 主机 / 平板 / 手机",()->choose("只补充名称，请填写实际价格",Arrays.asList("组装主机","平板套装","手机套装"),i->{String[] templates={"处理器,\n主板,\n显卡,\n内存条,\n固态硬盘,\n电源,\n机箱,\n散热器,","平板,\n电容笔,\n键盘,\n保护套,","手机,\n手机壳,\n手机膜,"};area.append((val(area).isEmpty()?"":"\n")+templates[i]);}));btn(body,"＋ 逐行填写",()->{LinearLayout p=col();pad(p,12,8);p.setBackgroundColor(bg);EditText n=field(p,"名称","",false),amt=field(p,"实付","",true),dt=field(p,"日期",today(),false),ct=field(p,"分类","数码",false);new AlertDialog.Builder(this).setView(p).setPositiveButton("加入",(a,i)->area.append((val(area).isEmpty()?"":"\n")+quote(val(n))+","+val(amt)+","+val(dt)+","+quote(val(ct)))).setNegativeButton("取消",null).show();});
 btn(body,"选择 CSV 文件",()->openFile("*/*",uri->io(()->{String s=new String(bytes(uri,1000000),"UTF-8");return ()->area.setText(s);})));
 primary("检查并预览",()->{List<R> parsed=new ArrayList<>();int n=0;for(String line:val(area).replace("\ufeff","").split("\n")){n++;if(line.trim().isEmpty()||line.startsWith("名称,实付"))continue;try{R r=parse(line.trim());if(!on(5)&&r.v("date").length()!=10)throw new IllegalArgumentException("请先开启模糊日期");parsed.add(r.set("parent",key));}catch(Exception e){throw new IllegalArgumentException("第 "+n+" 行格式有误："+e.getMessage());}}if(parsed.isEmpty()||parsed.size()>500)throw new IllegalArgumentException("每批 1 至 500 件");
 Set<String> names=new HashSet<>();for(R r:b.list("item"))names.add(r.name());boolean[] yes=new boolean[parsed.size()];String[] labels=new String[yes.length];for(int j=0;j<yes.length;j++){R r=parsed.get(j);yes[j]=names.add(r.name());labels[j]=(yes[j]?"":"同名 · ")+r.name()+"   "+cash(r.num("p"))+"\n"+r.v("date")+" · "+r.v("cat");}
 new AlertDialog.Builder(this).setTitle("核对 "+yes.length+" 件").setMultiChoiceItems(labels,yes,(d,i,y)->yes[i]=y).setNegativeButton("返回修改",null).setPositiveButton("保存选中项",(d,i)->safe(()->{for(int j=0;j<yes.length;j++)if(yes[j])b.rows.add(parsed.get(j));save();pop();})).show();});}

 Consumer<Uri> pending;
 void openFile(String mime,Consumer<Uri> f){pending=f;startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime),21);}
 void output(String name,String mime,Consumer<Uri> f){pending=f;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime).putExtra(Intent.EXTRA_TITLE,name),21);}
 protected void onActivityResult(int request,int result,Intent i){super.onActivityResult(request,result,i);Consumer<Uri> f=pending;pending=null;if(request==21&&result==RESULT_OK&&i!=null&&i.getData()!=null&&f!=null)safe(()->f.accept(i.getData()));}
 interface Worker {Runnable work()throws Exception;}
 void io(Worker w){ProgressDialog wait=ProgressDialog.show(this,"物值","正在处理本地文件…",true,false);new Thread(()->{try{Runnable next=w.work();runOnUiThread(()->{if(isDestroyed())return;wait.dismiss();safe(next);});}catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){wait.dismiss();msg("文件操作失败："+e.getMessage());}});}}).start();}
 long transfer(InputStream in,OutputStream out,long max)throws IOException{byte[] buf=new byte[32768];long n=0;int len;while((len=in.read(buf))!=-1){n+=len;if(n>max)throw new IOException("文件超出限制");out.write(buf,0,len);}return n;}
 byte[] bytes(Uri u,int max)throws IOException{try(InputStream in=getContentResolver().openInputStream(u)){ByteArrayOutputStream out=new ByteArrayOutputStream();transfer(in,out,max);return out.toByteArray();}}
 Bitmap thumbnail(String path,int size){BitmapFactory.Options opt=new BitmapFactory.Options();opt.inJustDecodeBounds=true;BitmapFactory.decodeFile(file(path).getPath(),opt);if(opt.outWidth<1)return null;opt.inJustDecodeBounds=false;opt.inSampleSize=1;while(Math.max(opt.outWidth,opt.outHeight)/opt.inSampleSize>size*2)opt.inSampleSize*=2;return BitmapFactory.decodeFile(file(path).getPath(),opt);}
 void pickMedia(R r,boolean photo){openFile(photo?"image/*":"*/*",uri->io(()->{String type=getContentResolver().getType(uri);if(type==null||!type.startsWith("image/")&&(photo||!type.equals("application/pdf")))throw new IOException("请选择图片或 PDF");String key=id()+(type.equals("application/pdf")?".pdf":type.equals("image/png")?".png":type.equals("image/webp")?".webp":".jpg");try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(file(key))){transfer(in,out,20*1024*1024);}if(photo&&thumbnail(key,128)==null)throw new IOException("图片不可用");return ()->{if(photo)r.set("icon",Icons.PHOTO);r.set(photo?"photo":"doc:"+today()+"-"+key.substring(0,4),key);save();refresh();};}));}
 void exportMedia(String k){output(k,"application/octet-stream",u->io(()->{try(InputStream in=new FileInputStream(file(k));OutputStream out=getContentResolver().openOutputStream(u)){transfer(in,out,20*1024*1024);}return ()->msg("已导出");}));}
 void files(){page("数据管理");note("完整备份为明文 ZIP，含物品、文件夹、照片、凭证、心愿和回收站。建议选择本机目录，妥善保管。");link("导出完整备份","照片和附件每份最多 20 MB",()->output("物值-"+today()+".zip","application/zip",this::backup));link("从 ZIP 恢复","仅兼容此安卓版备份，确认后覆盖",()->openFile("*/*",this::restore));
 link("导出 CSV","UTF-8 · 物品清单，不含照片",()->output("物值-"+today()+".csv","text/csv",u->io(()->{try(OutputStream out=getContentResolver().openOutputStream(u)){out.write(b.csv().getBytes("UTF-8"));}return ()->msg("已导出");})));
 if(on(18))link("还原上一版快照","仅保留上一次保存前的数据",()->{try{Book z=read("previous");apply(z);}catch(Exception e){msg("暂无可用快照");}});}
 Set<String> media(Book z){Set<String> names=new HashSet<>();for(R r:z.rows)for(String k:r.keySet())if(k.equals("photo")||k.startsWith("doc:")){String n=r.v(k);if(!n.matches("[0-9a-f-]{36}\\.(pdf|png|jpg|webp)"))throw new IllegalArgumentException("附件名称错误");names.add(n);}return names;}
 void pack(OutputStream stream)throws Exception{Set<String> names=media(b);long total=0;for(String n:names)total+=file(n).length();if(total>1073741824L)throw new IOException("附件总量超过 1 GB");try(ZipOutputStream out=new ZipOutputStream(new BufferedOutputStream(stream))){out.putNextEntry(new ZipEntry("book.dat"));b.write(out);out.closeEntry();for(String n:media(b)){out.putNextEntry(new ZipEntry(n));try(InputStream in=new FileInputStream(file(n))){transfer(in,out,20*1024*1024);}out.closeEntry();}}} void backup(Uri u){io(()->{try(OutputStream stream=getContentResolver().openOutputStream(u)){pack(stream);}return ()->msg("完整备份已保存");});}
 Book unpack(InputStream stream)throws Exception{Book z=null;Map<String,String> map=new HashMap<>();long limit=1024L*1024*1024;try(ZipInputStream in=new ZipInputStream(new BufferedInputStream(stream))){ZipEntry entry;while((entry=in.getNextEntry())!=null){String name=entry.getName();if(name.equals("book.dat")&&z==null){ByteArrayOutputStream temp=new ByteArrayOutputStream();transfer(in,temp,16*1024*1024);z=Book.load(new ByteArrayInputStream(temp.toByteArray()));}else{if(!name.matches("[0-9a-f-]{36}\\.(pdf|png|jpg|webp)")||map.containsKey(name))throw new IOException("备份条目异常");String n=id()+name.substring(36);map.put(name,n);try(FileOutputStream out=new FileOutputStream(file(n))){limit-=transfer(in,out,Math.min(limit,20*1024*1024));}}in.closeEntry();}}
 if(z==null||!media(z).equals(map.keySet()))throw new IOException("数据或附件缺失");for(R r:z.rows)for(String k:r.keySet())if(k.equals("photo")||k.startsWith("doc:"))r.set(k,map.get(r.v(k)));
 return z;} void restore(Uri u){io(()->{Book restored=unpack(getContentResolver().openInputStream(u));return ()->apply(restored);});}
 void apply(Book z){confirm("将恢复 "+z.list("item").size()+" 件物品、"+z.list("folder").size()+" 个文件夹和 "+media(z).size()+" 份附件。覆盖现有数据？",()->{try{store(b,"previous");store(z,"live");b=z;home(0);}catch(IOException e){msg("恢复失败");}});}
}

