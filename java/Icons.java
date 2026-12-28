package cn.wuzhi.offline;
import cn.wuzhi.offline.Book.R;
import android.graphics.*;
import android.view.*;
import android.content.*;
import java.util.*;
import static cn.wuzhi.offline.Book.*;
final class Icons {
  static final Map<String,List<String>> colors=new LinkedHashMap<>();
 static final Map<String,String> files=new LinkedHashMap<>();
 static void colorGroup(String label,String data){
  List<String> list=new ArrayList<>();colors.put(label,list);
  for(String pair:data.split(" ")){String[] a=pair.split(":");list.add(a[0]);files.put(a[0],a[1]+".png");}
 }
 static {
  colorGroup("数码设备","笔记本:1F4BB 主机:1F5A5 手机:1F4F1 平板:E1CC 电容笔:1F58A 键盘:2328 鼠标:1F5B1 手表:E1CE 电池:1F50B 电源:1F50C 数据线:E1CB 路由器:1F6DC 打印机:1F5A8 光盘:1F4BF 存储:1F4BE 计算器:1F9EE");
  colorGroup("影音娱乐","耳机:1F3A7 音箱:1F50A 相机:1F4F7 摄像机:1F4F9 电视:1F4FA 游戏手柄:1F3AE 开关:E1C3 无人机:E1D2 麦克风:1F399 收音机:1F4FB 投影仪:1F4FD 虚拟现实:E1CA 吉他:1F3B8 钢琴:1F3B9 小提琴:1F3BB 萨克斯:1F3B7");
  colorGroup("配件工具","开发板:E1D3 树莓派:E1C9 电路:E1D7 电机:E1C8 灯珠:E1C7 电位器:E1D5 工具:1F6E0 工具箱:1F9F0 扳手:1F527 锤子:1F528 螺丝刀:1FA9B 齿轮:2699 显微镜:1F52C 望远镜:1F52D 磁铁:1F9F2 手电筒:1F526");
  colorGroup("穿戴出行","眼镜:1F453 墨镜:1F576 背包:1F392 行李箱:1F9F3 衣服:1F455 鞋:1F45F 帽子:1F9E2 钱包:1F45B 手袋:1F45C 自行车:1F6B2 汽车:1F697 摩托车:1F3CD 头盔:E14A 篮球:1F3C0 足球:26BD 羽毛球:1F3F8");
  colorGroup("家居生活","洗衣机:E1CF 水杯:2615 咖啡机:E150 椅子:1FA91 沙发:1F6CB 床:1F6CF 灯泡:1F4A1 钥匙:1F511 雨伞:2602 闹钟:23F0 牙刷:1FAA5 医药:1F48A 绿植:1FAB4 图书:1F4DA 书籍:1F4D6 文具:270F");
  colorGroup("组合封面","文件夹:1F4C1 打开:1F4C2 档案:1F5C3 收纳箱:1F4E6 家:1F3E0 工作:1F4BC 学习:1F393 收藏:2B50 旅行:2708 礼物:1F381 游戏:1F579 运动:1F3CB 维修:1F529 办公:1F3E2 购物:1F6CD 爱好:2764");
 }
 static final Map<String,List<String>> solids=new LinkedHashMap<>();
 static final Map<String,String> solidFiles=new LinkedHashMap<>();
 static void solidGroup(String group,String data){
  List<String> list=new ArrayList<>();solids.put(group,list);
  for(String pair:data.split(" ")){String[] a=pair.split(":");list.add(a[0]);solidFiles.put(a[0],"fluent"+a[1]+".png");}
 }
 static {
  solidGroup("通用图案","星芒:134 星轨:135 雪花:136 彗星:137 水晶球:138 心形:139 星光:140 青钻:141 橙钻:142 蓝莓:143 紫晶:144 青柠:145 蜜橙:146 浅蓝:147 方糖:148 晴黄:149 红玉:150 云朵:151 星河:152 极光:153 气泡:154 彩蝶:155 四叶草:156 小花:157");
  solidGroup("数码设备","笔记本:0 主机:1 手机:2 电容笔:3 键盘:4 鼠标:5 电池:6 电源:7 路由器:8 打印机:9 光盘:10 存储:11 计算器:12");
  solidGroup("影音娱乐","耳机:13 音箱:14 相机:15 摄像机:16 电视:17 游戏手柄:18 麦克风:19 收音机:20 投影仪:21 吉他:22 钢琴:23 小提琴:24 萨克斯:25");
  solidGroup("配件工具","工具:26 工具箱:27 扳手:28 锤子:29 螺丝刀:30 齿轮:31 显微镜:32 望远镜:33 磁铁:34 手电筒:35");
  solidGroup("穿戴出行","眼镜:36 墨镜:37 背包:38 行李箱:39 衣服:40 鞋:41 帽子:42 钱包:43 手袋:44 自行车:45 汽车:46 摩托车:47 篮球:48 足球:49 羽毛球:50");
  solidGroup("家居生活","水杯:51 椅子:52 沙发:53 床:54 灯泡:55 钥匙:56 雨伞:57 闹钟:58 牙刷:59 医药:60 绿植:61 图书:62 书籍:63 文具:64");
  solidGroup("组合封面","文件夹:65 打开:66 档案:67 收纳箱:68 家:69 工作:70 学习:71 收藏:72 旅行:73 礼物:74 游戏:75 维修:76 办公:77 购物:78 爱好:79");
  solidGroup("生活物品","沙漏:80 礼盒:81 储物罐:82 箱子:83 购物车:84 信封:85 便签:86 蜡烛:87 香皂:88 喷壶:89 剃须刀:90 戒指:91 宝石:92 口红:93 圆镜:94 画板:95 毛绒熊:96 拼图:97");
  solidGroup("运动出行","滑板:99 网球:100 乒乓球:101 帐篷:102 地球:103 火箭:104 轮胎:105 指南针:106 轮滑鞋:107 高铁:109");
  solidGroup("文件夹","心愿:110 彩虹:111 太阳:112 月亮:113 书签:114 重要:115 保险箱:116 标签:117 账单:118 钱袋:119 金币:120 档案柜:121 照片:122 文件:123 日历:124 实验室:125");
  solidGroup("更多数码","手表:126 触控笔:127 电脑盘:128 寻呼机:129 计时器:130 话筒:131 摄影机:132 音乐:133");
 }
 static String pick(R r){
  String explicit=mode(r);
  if(!AUTO.equals(explicit))return explicit;
  String n=auto(r.name());
  if(solidFiles.containsKey(n))return "立:"+n;if(n.equals("显示器"))return "立:主机";if(n.equals("通用")){for(String k:solidFiles.keySet())if(r.name().contains(k))return "立:"+k;for(String k:files.keySet())if(r.name().contains(k))return "色:"+k;if(r.is("folder"))return "立:文件夹";List<String> generic=solids.get("通用图案");return "立:"+generic.get(Math.floorMod(r.key().hashCode(),generic.size()));}
  return files.containsKey(n)?"色:"+n:n;
 }

 static final String AUTO="自动识别", PHOTO="实物照片";
 static final Map<String,String> paths=new LinkedHashMap<>();
 static final Map<String,List<String>> groups=new LinkedHashMap<>();
 static final Map<String,String> words=new LinkedHashMap<>();
 static String section;
 static void group(String s){section=s;groups.put(s,new ArrayList<>());}
 static void put(String n,String aliases,String path){groups.get(section).add(n);paths.put(n,path);words.put(n,n+(aliases.isEmpty()?"":"|"+aliases));}
 static {
 group("数码设备");
 put("笔记本","拯救者|y7000|y9000|r7000|r9000|macbook|thinkpad|legion|笔电|游戏本|机械革命|天选|灵耀|小新","R4 4 20 17;2 20 22 20 20 17 4 17 2 20;8 13 12 9 15 12 18 9");
 put("主机","台式|机箱","R5 2 19 22;8 6 16 6;C12 15 4;C12 15 1");
 put("显示器","屏幕|显示屏|电脑|monitor","R2 3 22 17;12 17 12 21;7 21 17 21;5 14 19 14");
 put("电容笔","手写笔|pencil|触控笔","3 21 5 15 17 3 21 7 9 19 3 21;5 15 9 19;14 6 18 10");
 put("平板","ipad|matepad|xiaoxin pad","R4 2 20 22;10 19 14 19");
 put("手机壳","保护壳|手机套|保护套","R5 2 19 22;R7 4 13 10;C12 15 2");
 put("手机膜","钢化膜|贴膜|水凝膜","5 2 19 2 19 16 13 22 5 22 5 2;13 22 13 16 19 16;8 10 13 5;8 14 11 11");
 put("手机","iphone|小米|红米|荣耀|oppo|vivo|一加|pixel|galaxy|realme","R6 2 18 22;10 5 14 5;11 19 13 19");
 put("阅读器","kindle|墨水屏","R4 2 20 22;8 7 16 7;8 11 16 11;8 15 12 15;11 19 13 19");
 group("电脑配件");
 put("内存条","内存|ddr|ram","R2 6 22 17;5 10 5 13;9 10 9 13;13 10 13 13;17 10 17 13;5 17 5 19;9 17 9 19;15 17 15 19;19 17 19 19");
 put("显卡","rtx|gtx|gpu|radeon","R3 5 22 17;C8 11 3;C17 11 3;1 3 3 3 3 20;8 17 8 19 18 19 18 17");
 put("处理器","cpu|锐龙|酷睿","R5 5 19 19;R9 9 15 15;9 2 9 5;15 2 15 5;9 19 9 22;15 19 15 22;2 9 5 9;2 15 5 15;19 9 22 9;19 15 22 15");
 put("主板","motherboard","R3 2 21 22;R6 5 13 12;17 5 17 13;6 16 17 16;6 19 14 19");
 put("硬盘","固态|ssd|hdd","R4 2 20 22;C12 11 5;12 11 17 16;8 19 10 19");
 put("散热器","风扇|水冷","R2 2 22 22;C12 12 2;12 10 9 7 12 5 14 6 14 11;14 12 17 9 19 12 18 14 13 14;12 14 15 17 12 19 10 18 10 13;10 12 7 15 5 12 6 10 11 10");
 put("键盘","keyboard","R2 5 22 19;5 9 6 9;9 9 10 9;13 9 14 9;17 9 18 9;6 12 7 12;10 12 11 12;14 12 15 12;8 16 16 16");
 put("鼠标","mouse","M;12 3 12 10;6 11 18 11");
 put("U盘","优盘|u盘","R6 8 18 22;8 8 8 2 16 2 16 8;11 5 13 5;10 18 14 18");
 put("路由器","wifi|交换机","R2 12 22 20;5 12 3 3;19 12 21 3;6 16 7 16;11 16 12 16;16 16 17 16");
 put("电源","充电器|充电头|适配器","R5 7 19 19;9 2 9 7;15 2 15 7;12 19 12 22;13 10 10 14 14 14 12 17");
 put("数据线","线缆|充电线|hdmi","R2 2 8 9;R16 9 22 16;5 9 5 18 8 21 16 21 19 18 19 16;5 2 5 5;19 9 19 5");
 group("影音娱乐");
 put("耳机","airpods|耳塞|头戴|wh-1000","2 14 2 10 4 6 8 3 16 3 20 6 22 10 22 14;R2 12 7 21;R17 12 22 21");
 put("音箱","音响|扬声器","R5 2 19 22;C12 15 4;C12 7 1");
 put("麦克风","话筒|麦克","R9 2 15 14;5 10 5 13 8 17 16 17 19 13 19 10;12 17 12 22;9 22 15 22");
 put("相机","单反|微单|富士|佳能|尼康","R2 6 22 20;8 6 10 3 15 3 17 6;C12 13 4;5 9 6 9");
 put("镜头","变焦|定焦","C12 12 10;C12 12 6;8 12 9 9 12 8");
 put("电视","电视机","R2 5 22 19;8 5 5 2;16 5 19 2;7 19 5 22;17 19 19 22;18 9 18 15");
 put("投影仪","投影","R2 5 22 18;C16 11.5 4;5 10 8 10;5 13 8 13;6 18 6 20;18 18 18 20");
 put("游戏手柄","手柄|xbox|ps5|游戏机","2 18 4 8 7 5 17 5 20 8 22 18 19 20 15 16 9 16 5 20 2 18;6 10 10 10;8 8 8 12;15 11 16 11;17 9 18 9");
 put("掌机","switch|steam deck","R2 5 22 19;7 5 7 19;17 5 17 19;4 9 5 9;19 14 20 14");
 put("无人机","航拍","C5 5 3;C19 5 3;C5 19 3;C19 19 3;5 5 19 19;19 5 5 19;R9 9 15 15");
 group("穿戴出行");
 put("手表","watch|手环","R5 6 19 18;8 6 9 2 15 2 16 6;8 18 9 22 15 22 16 18;12 9 12 12 15 13");
 put("眼镜","墨镜","C6 14 4;C18 14 4;10 14 14 14;2 14 4 6 6 6;22 14 20 6 18 6");
 put("背包","书包|双肩包","R4 5 20 22;9 5 9 2 15 2 15 5;R7 13 17 19;9 9 15 9");
 put("行李箱","拉杆箱","R4 6 20 20;9 6 9 2 15 2 15 6;8 10 8 16;16 10 16 16;8 20 8 22;16 20 16 22");
 put("衣服","外套|衬衫|短袖|T恤|卫衣","8 3 10 6 14 6 16 3 22 7 19 12 17 10 17 21 7 21 7 10 5 12 2 7 8 3");
 put("鞋","运动鞋|球鞋","2 17 3 8 6 8 8 11 11 11 12 7 17 13 22 15 22 19 2 19 2 17;3 16 21 16;14 10 12 13");
 put("自行车","单车|山地车","C6 16 4;C18 16 4;6 16 10 8 16 8 12 16 6 16;10 8 12 16;18 16 15 4 19 4;8 6 11 6");
 put("汽车","轿车|suv","R2 10 22 19;4 10 7 4 17 4 20 10;5 14 8 14;16 14 19 14;5 19 5 21;19 19 19 21");
 group("家居工具");
 put("电池","充电宝|移动电源","R2 6 20 18;22 10 22 14;6 10 6 14;10 10 10 14;14 10 14 14");
 put("万用表","测量仪","R5 2 19 22;R8 5 16 10;C12 16 3;12 16 14 14");
 put("工具","扳手|螺丝刀","14 3 12 6 12 10 3 18 6 21 15 12 18 12 21 9 21 6 17 9 14 6 17 2 14 3");
 put("椅子","座椅|电竞椅","R6 2 18 12;R4 12 20 16;12 16 12 21;7 22 12 20 17 22");
 put("桌子","书桌|餐桌","R2 5 22 9;5 9 5 21;19 9 19 21;12 9 12 15 19 15");
 put("台灯","灯具|落地灯","8 3 16 3 20 13 4 13 8 3;12 13 12 21;7 21 17 21;17 13 17 17");
 put("书籍","课本|教材|小说","3 4 8 4 12 6 16 4 21 4 21 19 16 19 12 21 8 19 3 19 3 4;12 6 12 21");
 put("水杯","杯子|咖啡杯|保温杯","3 7 17 7 17 17 14 20 6 20 3 17 3 7;17 9 21 9 21 14 17 14;7 2 7 4;12 2 12 4");
 put("洗衣机","烘干机","R4 2 20 22;C12 14 5;4 7 20 7;7 5 9 5");
 put("冰箱","冷柜","R5 2 19 22;5 10 19 10;8 5 8 7;8 13 8 16");
 put("空调","冷气","R2 3 22 13;5 10 19 10;7 16 5 20;12 16 12 21;17 16 19 20");
 put("钥匙","门锁","C8 8 6;12 12 21 21;16 16 19 13;19 19 22 16");
 put("收纳箱","工具箱|储物箱","R2 4 22 9;4 9 4 20 20 20 20 9;10 12 14 12");
 put("通用","包裹","2 7 12 2 22 7 22 17 12 22 2 17 2 7 12 12 22 7;12 12 12 22;7 5 17 10");
 }
 static String auto(String name){String s=name.toLowerCase(Locale.ROOT);for(String n:Arrays.asList("手机壳","手机膜","电容笔","耳机","键盘","鼠标","显卡","内存条","硬盘","处理器","主板","数据线","电池","平板","手表","笔记本"))if(matches(n,s))return n;for(String n:words.keySet())if(matches(n,s))return n;return "通用";}
 static boolean matches(String n,String s){for(String w:words.get(n).split("\\|"))if(s.contains(w.toLowerCase(Locale.ROOT)))return true;return false;}
 static String mode(R r){String m=r.v("icon");return (m.startsWith("立:")&&solidFiles.containsKey(m.substring(2)))||(m.startsWith("色:")&&files.containsKey(m.substring(2)))||paths.containsKey(m)||AUTO.equals(m)?m:r.v("photo").isEmpty()?AUTO:PHOTO;}
 static String resolve(R r){String m=mode(r);return paths.containsKey(m)?m:auto(r.name());}
 static class Glyph extends View{
  final Path shape=new Path();final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  Glyph(Context c,String n,int color){super(c);setContentDescription(n);paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.65f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
   for(String part:paths.get(n).split(";")){char kind=part.charAt(0);if(kind=='M'){shape.addRoundRect(6,2,18,22,6,6,Path.Direction.CW);continue;}String[] a=part.replaceFirst("^[RC]","").split(" ");float[] v=new float[a.length];for(int j=0;j<v.length;j++)v[j]=Float.parseFloat(a[j]);
   if(kind=='R')shape.addRoundRect(v[0],v[1],v[2],v[3],1.7f,1.7f,Path.Direction.CW);else if(kind=='C')shape.addCircle(v[0],v[1],v[2],Path.Direction.CW);else{shape.moveTo(v[0],v[1]);for(int j=2;j<v.length;j+=2)shape.lineTo(v[j],v[j+1]);}}
  }
  protected void onDraw(Canvas c){float scale=Math.min(getWidth(),getHeight())/36f;c.translate(getWidth()/2f-12*scale,getHeight()/2f-12*scale);c.scale(scale,scale);c.drawPath(shape,paint);}
 }
}
