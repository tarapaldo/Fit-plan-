package pl.fitplan.app;

import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

final class WeekPlan {
 final MainActivity a;
 final LocalDate start;
 final String[] slots=WorkCalendar.MEALS;
 static final String[] flavors={"śmietanowo-ziołowy","paprykowo-pomidorowy","śmietanowo-grzybowy","curry","tajski","szpinak","bolognese","paprykowo-serowy","pieczarkowy","bolońsko-serowy","carbonara"};
 WeekPlan(MainActivity parent){this(parent,LocalDate.parse(parent.day));}
 WeekPlan(MainActivity parent,LocalDate first){a=parent;start=first;}
 boolean automatic;
 final Map<String,String> signatures=new HashMap<>();
 LinearLayout box(){
  LinearLayout b=new LinearLayout(a); b.setOrientation(1);
  int p=a.dpSport(14);b.setPadding(p,p,p,p);b.setBackgroundColor(0xff142127);return b;
 }
 void line(LinearLayout b,String s,boolean bold){
  TextView v=a.compact(s,bold?17:14,bold?0xffaff076:0xffe1e9ed,bold);
  v.setPadding(0,a.dpSport(bold?12:5),0,a.dpSport(5));b.addView(v);
 }
 AlertDialog dialog(String title,LinearLayout b,String ok,Runnable action){
  ScrollView sc=new ScrollView(a);sc.addView(b);
  AlertDialog.Builder h=new AlertDialog.Builder(a).setTitle(title).setView(sc).setNegativeButton("Zamknij",null);
  if(ok!=null)h.setPositiveButton(ok,null);
  AlertDialog d=h.show();
  if(ok!=null)d.getButton(-1).setOnClickListener(v->{try{action.run();d.dismiss();}catch(RuntimeException ex){msg(ex.getMessage());}});
  return d;
 }
 void msg(String m){Toast.makeText(a,m,Toast.LENGTH_LONG).show();}
 static String name(int i){return "Joyfood Performance "+flavors[i];}
 static String key(JSONObject f){return SmartShopping.key(f);}
 EditText[][] fields=new EditText[flavors.length][5];
 void fillPreset(){for(int i=0;i<fields.length;i++)fields[i][0].setText(i==0?"3":"2");}
 static void saveMeals(MainActivity a){
  SharedPreferences.Editor ed=a.prefs.edit();
  JSONObject stock=a.pantry.stock();boolean changed=false;
  try{
   for(int i=0;i<a.foods.length();i++){
    JSONObject f=a.foods.optJSONObject(i);if(f==null||!f.optBoolean("stockPlan"))continue;
    JSONObject row=stock.optJSONObject(key(f));if(row==null)continue;
    double counted=f.optDouble("stockUsed",0),g=row.optDouble("g",0);
    double target=f.optBoolean("done")?Math.min(g+counted,f.optDouble("g",0)):0;
    if(counted!=target){
     row.put("g",Math.max(0,g+counted-target));f.put("stockUsed",target);changed=true;
    }
   }
   if(changed)ed.putString(Pantry.STOCK,stock.toString());
  }catch(JSONException e){Toast.makeText(a,"Sprawdź stan magazynu",Toast.LENGTH_SHORT).show();}
  ed.putString("food"+a.day,a.foods.toString()).apply();
 }
 void inventory(){
  LinearLayout b=box();
  JSONObject stock=a.pantry.stock();
  line(b,"400 g • tylko na służbę",true);

  a.button(b,"Wczytaj zestaw 23 szt. do sprawdzenia",()->fillPreset());
  line(b,"Sprawdź liczbę opakowań. Wartości na 100 g można uzupełnić z etykiety. Bez kcal planer pominie ten wariant. Pola makro są opcjonalne.",false);

  String[] keys={"packs","k","p","c","f"},labels={"szt.","kcal","B","W","T"};
  JSONObject saved=a.pantry.data("week:labels");
  Map<String,JSONObject> catalog=new HashMap<>();
  for(JSONObject item:a.localCatalog().values())catalog.put(key(item),item);
  for(int i=0;i<flavors.length;i++){
   line(b,flavors[i],true);
   LinearLayout header=new LinearLayout(a);b.addView(header);
   for(String label:labels)header.addView(a.compact(label,13,0xffbbd0d5,true),new LinearLayout.LayoutParams(0,-2,1));
   JSONObject row=stock.optJSONObject(name(i).toLowerCase(Locale.ROOT)+"|g");
   JSONObject data=saved.optJSONObject(name(i));
   if(data==null)data=catalog.get(name(i).toLowerCase(Locale.ROOT)+"|g");
   LinearLayout r=new LinearLayout(a);b.addView(r);
   for(int j=0;j<5;j++){
    EditText e=fields[i][j]=a.field(r,labels[j],true);
    e.setTextSize(13);e.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    e.setContentDescription(flavors[i]+" "+labels[j]);
    if(j==0)e.setText(row==null?"0":SmartShopping.num(row.optDouble("g",0)/400));
    else if(data!=null)e.setText(data.optString(keys[j]));
    else if(i==1||i==2)e.setText((i==1?new String[]{"","133.75","10","17.8","2.4"}:new String[]{"","132.5","10","16.9","2.6"})[j]);
   }
   if(i==0||i==3){
    final int index=i;
    // Joyfood Performance, EAN 5907222798355 (546 kcal per pack) and 5907222798393.
    a.button(b,i==0?"Makaron • 5907222798355 • wpisz z etykiety":"Red curry z ciecierzycą • 5907222798393 • wpisz z etykiety",()->{
     String[] preset=index==0?new String[]{"","136.5","10","17.1","3"}:new String[]{"","141","10","18","3.2"};
     for(int j=1;j<5;j++)fields[index][j].setText(preset[j]);
    });
   }
  }
  line(b,"Dwa warianty mają wstępne dane z bazy FitPlan. Porównaj z opakowaniem. Kolejność pól w każdym wierszu to sztuki, kcal, białko, węglowodany i tłuszcz.",false);
  dialog("JoyFood • stan magazynu",b,"Zapisz",()->{
   try{
    JSONObject all=new JSONObject(stock.toString()),nutrition=new JSONObject();
    int total=0;
    for(int i=0;i<fields.length;i++){
     double count=a.number(fields[i][0]);
     if(!Double.isFinite(count)||count<0||count>999||count!=Math.floor(count))throw new Exception();
     total+=(int)count;
     String id=name(i).toLowerCase(Locale.ROOT)+"|g";
     JSONObject row=all.optJSONObject(id);
     if(row==null)row=new JSONObject().put("name",name(i)).put("unit","g");
     row.put("g",count*400);all.put(id,row);
     JSONObject data=new JSONObject();
     for(int j=1;j<5;j++)if(fields[i][j].length()>0){
      double v=a.number(fields[i][j]);if(!Double.isFinite(v)||v<0||v>(j==1?900:100)||(j==1&&v==0))throw new Exception();
      data.put(keys[j],v);
     }
     nutrition.put(name(i),data);
    }
    a.prefs.edit().putString(Pantry.STOCK,all.toString()).putString("week:labels",nutrition.toString()).apply();
    msg("Zapisano "+total+" opakowań");a.render();a.autoPlan.ensure(true);
   }catch(Exception e){throw new IllegalArgumentException("Sprawdź liczbę całych opakowań i dane na 100 g");}
  });
 }
 final ArrayList<List<WorkCalendar.Shift>> shifts=new ArrayList<>();
 int dayCount=7;
 static boolean dayOff(String value){
  String code=value.trim().toUpperCase(Locale.ROOT);
  return code.isEmpty()||Arrays.asList("WOLNE","WOLNY","W","DW","DW5","DN","URLOP").contains(code);
 }
 void open(){
  if(start.isBefore(LocalDate.now())){msg("Wybierz dzisiaj lub przyszły dzień");return;}
  boolean read=a.workCalendar.enabled()&&a.workCalendar.permission();
  long id=a.prefs.getLong("workCalendarId",-1);
  new Thread(()->{
   for(int i=0;i<dayCount;i++){
    try{shifts.add(read?a.workCalendar.readDay(start.plusDays(i).toString(),id):null);}
    catch(Exception e){shifts.add(null);}
   }
   a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())options();});
  }).start();
 }
 final ArrayList<EditText> shiftFields=new ArrayList<>();
 boolean travel,strict;
 double budget;
 void options(){
  LinearLayout b=box();
  a.button(b,"Sprawdź JoyFood w magazynie",this::inventory);
  line(b,"Od "+start+" do "+start.plusDays(6),true);
  line(b,"Przeliczę automatyczne propozycje. Zachowam ręczne wpisy i zaznaczone posiłki. Sprawdź zmianę zaczynającą się każdego dnia. Wpisz np. 6-18 lub 18-6. Puste pole, wolne, DW5 i DN oznaczają dzień bez nowej zmiany.",false);
  for(int i=0;i<dayCount;i++){
   LocalDate date=start.plusDays(i);List<WorkCalendar.Shift> list=shifts.get(i);
   line(b,date.toString(),true);EditText e=a.field(b,"Puste = wolne",false);shiftFields.add(e);
   if(list==null){e.setText(a.prefs.getString("week:shift:"+date,""));continue;}
   String text="wolne";
   for(WorkCalendar.Shift s:list)if(local(s.begin).equals(date)){text=WorkCalendar.clock(s.begin)+"-"+WorkCalendar.clock(s.end);break;}
   e.setText(text);
  }
  line(b,"Budżet na brakujące produkty (zł)",true);
  EditText money=a.field(b,"Bez limitu",true);money.setText(a.prefs.getString("week:budget",""));
  CheckBox trip=check(b,"Delegacja • do 25 min, bez piekarnika",a.prefs.getBoolean("week:travel",true));
  CheckBox only=check(b,"Na służbie tylko potwierdzony zapas",true);
  line(b,"Po wyłączeniu dopuszczam zakupy na kanapki i inne posiłki do zabrania. JoyFood zawsze wyłącznie z zapasu. Na służbę zabierz torbę chłodzącą do produktów wymagających chłodu.",false);
  dialog("Ułóż mi cały tydzień",b,"Podgląd",()->{
   try{budget=money.length()==0?0:a.number(money);if(!Double.isFinite(budget)||budget<0)throw new Exception();}
   catch(Exception e){throw new IllegalArgumentException("Sprawdź budżet");}
   List<WorkCalendar.Shift> all=new ArrayList<>();
   if(shifts.get(0)!=null)for(WorkCalendar.Shift s:shifts.get(0))if(local(s.begin).isBefore(start))all.add(s);
   if(shifts.get(0)==null){
    LocalDate previous=start.minusDays(1);
    WorkCalendar.Shift prev=WorkCalendar.shiftFromTitle(a.prefs.getString("week:shift:"+previous,""),previous,ZoneId.systemDefault());
    if(prev!=null&&prev.end>start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli())all.add(prev);
   }
   for(int i=0;i<dayCount;i++){
    String v=shiftFields.get(i).getText().toString().trim();if(dayOff(v))continue;
    WorkCalendar.Shift s=WorkCalendar.shiftFromTitle(v,start.plusDays(i),ZoneId.systemDefault());
    if(s==null||(!all.isEmpty()&&all.get(all.size()-1).end>s.begin))throw new IllegalArgumentException("Sprawdź zmianę "+start.plusDays(i));
    all.add(s);
   }
   travel=trip.isChecked();strict=only.isChecked();
   a.prefs.edit().putString("week:budget",money.getText().toString()).putBoolean("week:travel",travel).apply();
   generate(all);
  });
 }
 CheckBox check(LinearLayout b,String title,boolean state){CheckBox c=new CheckBox(a);c.setTextColor(0xfff0f5f6);c.setText(title);c.setChecked(state);b.addView(c);return c;}
 static LocalDate local(long t){return Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).toLocalDate();}

 final Set<Long> joyShifts=new HashSet<>();
 final Map<String,String> before=new LinkedHashMap<>(),times=new HashMap<>();
 final Map<String,JSONArray> days=new LinkedHashMap<>();
 final Map<String,Double> left=new HashMap<>(),rates=new HashMap<>(),missing=new HashMap<>();
 final Map<String,JSONObject> products=new HashMap<>();
 final Map<String,Integer> repeats=new HashMap<>();
 final Map<String,LocalDate> expiry=new HashMap<>();
 final Set<String> unknown=new HashSet<>(),deals=new HashSet<>();
 final List<String> preview=new ArrayList<>();
 final List<JSONObject> menu=new ArrayList<>();
 String stockText;
 double spent;
 int gaps,added,unlabeled;
 void generate(List<WorkCalendar.Shift> all){
  msg(dayCount==1?"Układam posiłki na "+start:"Układam posiłki…");
  new Thread(()->{
   try{
    prepare();
    for(int i=0;i<dayCount;i++)build(start.plusDays(i),all);
    a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())show();});
   }catch(Exception e){a.runOnUiThread(()->msg("Nie można ułożyć planu. Sprawdź dane posiłków i magazynu."));}
  }).start();
 }
 void prepare()throws Exception{
  stockText=a.prefs.getString(Pantry.STOCK,"{}");JSONObject stock=new JSONObject(stockText);
  JSONObject labels=a.pantry.data("week:labels");
  for(Iterator<String> it=stock.keys();it.hasNext();){
   String id=it.next();JSONObject row=stock.getJSONObject(id);
   double g=row.optDouble("g",0);
   String end=row.optString("expiry").trim();
   if(!end.isEmpty())try{expiry.put(id,LocalDate.parse(end));}catch(Exception e){g=0;}
   left.put(id,g);
   if(g<400||!id.startsWith("joyfood performance ")||!id.endsWith("|g"))continue;
   String name=row.optString("name");
   JSONObject data=labels.optJSONObject(name);
   if(data==null||data.optDouble("k",0)<=0){unlabeled++;continue;}
   JSONObject food=new JSONObject(data.toString()).put("name",name).put("g",400).put("unit","g");
   menu.add(new JSONObject().put("name",name).put("work",true).put("foods",new JSONArray().put(food)));
  }
  JSONArray lib=a.mealTemplates();
  for(int i=0;i<lib.length();i++){
   JSONObject t=lib.optJSONObject(i);if(t==null||t.optBoolean("work"))continue;
   String raw=FlyerDeals.normalize(t.toString());
   if(raw.contains("joyfood")||raw.contains("joy food")||raw.contains("flaki")||raw.contains("kasza manna")||raw.contains("kaszy manny"))continue;
   if(travel&&(t.optInt("minutes",999)>25||raw.contains("piekarnik")||raw.contains("zapiecz")))continue;
   JSONArray f=t.optJSONArray("foods");if(f==null||f.length()==0)continue;
   boolean ok=true;
   for(int j=0;j<f.length();j++){
    JSONObject v=f.optJSONObject(j);
    if(v==null||v.optDouble("g",0)<=0||v.optDouble("k",-1)<0){ok=false;break;}
   }
   if(ok)menu.add(t);
  }
  JSONObject prices=a.smartShopping.prices();
  JSONArray offers=a.flyerDeals.data().optJSONArray("offers");
  for(JSONObject t:menu){
   JSONArray fs=t.getJSONArray("foods");
   for(int i=0;i<fs.length();i++){
    JSONObject f=fs.getJSONObject(i);String k=key(f);if(rates.containsKey(k))continue;
    double rate=prices.optDouble(k,-1);if(rate<0)rate=a.smartShopping.automaticRate(f);rates.put(k,rate);
    for(int j=0;offers!=null&&j<offers.length();j++){
     JSONObject o=offers.optJSONObject(j);
     if(o!=null&&a.flyerDeals.valid(o)&&a.flyerDeals.matches(o,f.optString("name"))&&!LocalDate.parse(o.getString("from")).isAfter(start)&&!LocalDate.parse(o.getString("to")).isBefore(start)){deals.add(k);break;}
    }
   }
  }
  // Reserve the user's existing entries before choosing anything new.
  for(int i=0;i<dayCount;i++){
   LocalDate date=start.plusDays(i);String d=date.toString();
   String raw=a.prefs.getString("food"+d,"[]");before.put(d,raw);
   String generated=a.prefs.getString("week:auto:"+d,"");
   boolean redraw=automatic?AutoPlan.replaceable(raw,generated,a.prefs.getString("week:context:"+d,""),signatures.get(d)):raw.equals(generated);
   JSONArray fs=new JSONArray(redraw?"[]":raw);days.put(d,fs);
   Set<String> usedTitles=new HashSet<>();
   for(int j=0;j<fs.length();j++){
    JSONObject f=fs.getJSONObject(j);
    String title=f.optString("recipeTitle");
    if(!title.isEmpty()&&usedTitles.add(title))repeats.put(title,repeats.getOrDefault(title,0)+1);
    if(!f.optBoolean("done")&&!f.optString("meal").startsWith("Rezerwa"))reserve(f,date);
   }
  }
  for(Map.Entry<String,?> entry:a.prefs.getAll().entrySet()){
   String k=entry.getKey();
   if(!k.matches("food\\d{4}-\\d{2}-\\d{2}")||days.containsKey(k.substring(4))||k.substring(4).compareTo(LocalDate.now().toString())<0)continue;
   JSONArray fs=new JSONArray(entry.getValue().toString());
   for(int j=0;j<fs.length();j++){
    JSONObject f=fs.getJSONObject(j);String id=key(f);
    if(!f.optBoolean("done")&&id.startsWith("joyfood "))left.put(id,Math.max(0,left.getOrDefault(id,0d)-f.optDouble("g",0)));
   }
  }
 }
 double available(String k,LocalDate d){return expiry.containsKey(k)&&expiry.get(k).isBefore(d)?0:left.getOrDefault(k,0d);}
 double cost(String k,JSONObject f,double q){
  double rate=rates.computeIfAbsent(k,id->a.smartShopping.automaticRate(f));
  if(rate<0)return -1;
  double w=SmartShopping.pieceWeight(f);
  return SmartShopping.cost(w>0?Math.ceil(q/w-1e-9)*w:q,SmartShopping.unit(f),rate);
 }
 void reserve(JSONObject f,LocalDate d){
  String k=key(f);double g=f.optDouble("g",0),used=Math.min(available(k,d),g);
  left.put(k,left.getOrDefault(k,0d)-used);
  if(g<=used)return;
  double old=missing.getOrDefault(k,0d),q=old+g-used;
  missing.put(k,q);products.put(k,f);
  double v=cost(k,f,q);
  if(v<0)unknown.add(k);else spent+=v-cost(k,f,old);
 }
 static final LocalDate GRILL_START=LocalDate.of(2027,1,1);
 static boolean grillSlot(LocalDate date,String meal,boolean work){
  if(work||date.isBefore(GRILL_START))return false;
  long offset=date.toEpochDay()-GRILL_START.toEpochDay();
  return offset%4==0&&"Obiad".equals(meal)||offset%4==2&&"Kolacja".equals(meal);
 }
 JSONObject choose(LocalDate d,int slot,boolean work,double target,double protein,Set<String> today,boolean allowJoy)throws Exception{
  JSONObject best=null;double rank=Double.POSITIVE_INFINITY;
  for(JSONObject t:menu){
   boolean joy=t.optBoolean("work");String title=t.optString("name");
   if(joy?(!work||!allowJoy):!slots[slot].equals(t.optString("category")))continue;
   boolean grill=t.optBoolean("grill");
   if(grill&&!grillSlot(d,slots[slot],work))continue;
   if(work&&!joy&&!FlyerDeals.normalize(title).matches(".*(graham|kanapk|wrap|tortilla|skyr|serek|salatka|pudding|twaro|pasta ).*"))continue;
   JSONArray fs=t.getJSONArray("foods");double[] v=a.templateTotals(fs);
   if(!(v[0]>0)||!Double.isFinite(v[0]))continue;
   double score=Math.abs(target-v[0])+Math.max(0,protein-v[1])*2.5;
   score+=repeats.getOrDefault(title,0)*65+(today.contains(title)?500:0);
   if(a.mealGallery.favorite(t))score-=35;
   if(joy)score-=150;
   if(grill){
    if(Math.abs(target-v[0])>Math.min(100,target*.2))continue;
    score-=budget>0?85:150;
   }
   boolean valid=true;double price=0;
   Map<String,Double> used=new HashMap<>();
   for(int i=0;i<fs.length();i++){
    JSONObject f=fs.getJSONObject(i);String k=key(f);double g=f.optDouble("g");
    double prior=used.getOrDefault(k,0d);used.put(k,prior+g);
    double q=Math.max(0,g-Math.max(0,available(k,d)-prior));
    if(q>0&&(joy||work&&strict)){valid=false;break;}
    if(q<g){
     score-=6;
     if(expiry.containsKey(k)&&!expiry.get(k).isAfter(d.plusDays(2)))score-=25;
    }
    if(q>0){
     double c=cost(k,f,q);if(c<0)score+=budget>0?90:15;else price+=c;
     if(deals.contains(k))score-=9;
    }
   }
   if(!valid)continue;
   score+=price*(budget>0?10:2);
   if(budget>0)score+=Math.max(0,price-Math.max(0,budget-spent)/Math.max(1,dayCount*4-added))*12;
   if(score<rank){rank=score;best=t;}
  }
  return best;
 }
 void build(LocalDate date,List<WorkCalendar.Shift> all)throws Exception{
  String d=date.toString();JSONArray fs=days.get(d);
  List<WorkCalendar.Shift> active=new ArrayList<>();
  ZoneId zone=ZoneId.systemDefault();
  long midnight=date.atStartOfDay(zone).toInstant().toEpochMilli(),end=date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
  for(WorkCalendar.Shift s:all)if(s.begin<end&&s.end>midnight)active.add(s);
  int[] minutes=WorkCalendar.calculate(d,active);
  double[] share={.25,.19,.32,.24};double remain=1;
  Set<String> today=new HashSet<>();boolean joy=false;
  for(int j=0;j<fs.length();j++){
   JSONObject f=fs.getJSONObject(j);today.add(f.optString("meal"));if(key(f).contains("joyfood"))joy=true;
  }
  for(int i=0;i<4;i++)if(today.contains(slots[i]))remain-=share[i];
  StringBuilder out=new StringBuilder();
  for(int i=0;i<4;i++){
   String timeKey="mealTime:"+d+":"+slots[i];
   String time=a.prefs.getString(timeKey,WorkCalendar.fmt(minutes[i]));
   out.append("\n").append(time).append("  ");
   if(today.contains(slots[i])){out.append(slots[i]+" • zachowano");continue;}
   long at=date.atTime(LocalTime.parse(time.length()==4?"0"+time:time)).atZone(zone).toInstant().toEpochMilli();
   boolean work=false;long shiftId=-1;
   for(WorkCalendar.Shift s:active)if(at>=s.begin&&at<s.end){work=true;shiftId=s.begin;}
   double[] old=a.templateTotals(fs);
   double target=(a.goal-old[0])*share[i]/remain;
   double protein=(a.fitness.goal("fitProteinGoal",140)-old[1])*share[i]/remain;
   remain-=share[i];
   if(target<100){out.append("Pomijam • mało miejsca w celu");continue;}
   if(automatic)strict=work;
   JSONObject meal=choose(date,i,work,target,protein,today,!joy&&!joyShifts.contains(shiftId));
   boolean needsShopping=false;
   if(automatic&&work&&meal==null){
    strict=false;needsShopping=true;
    meal=choose(date,i,true,target,protein,today,false);
   }
   if(meal==null){out.append(work?"Służba • brak pasującego zapasu":"Brak propozycji");gaps++;continue;}
   String title=meal.getString("name");today.add(title);joy|=meal.optBoolean("work");if(meal.optBoolean("work"))joyShifts.add(shiftId);
   repeats.put(title,repeats.getOrDefault(title,0)+1);
   out.append(work?"🚂 ":"").append(title);
   times.put("week:"+timeKey,time);added++;
   JSONArray parts=meal.getJSONArray("foods");
   for(int j=0;j<parts.length();j++){
    JSONObject f=new JSONObject(parts.getJSONObject(j).toString()).put("meal",slots[i]).put("done",false).put("recipeTitle",title);
    if(needsShopping)f.put("checkShopping",true);
    if(meal.optBoolean("work"))f.put("stockPlan",true);
    fs.put(f);reserve(f,date);
   }
  }
  double[] sum=a.templateTotals(fs);
  preview.add(d+"   •   "+Math.round(sum[0])+" kcal   •   B "+Math.round(sum[1])+" g"+out);
 }
 void show(){
  LinearLayout b=box();
  line(b,"Zakupy • ok. "+SmartShopping.money(spent)+(unknown.isEmpty()?"":" + "+unknown.size()+" bez ceny"),true);
  if(budget>0)line(b,spent>budget?"Ponad budżet o co najmniej "+SmartShopping.money(spent-budget):"Budżet "+SmartShopping.money(budget)+(unknown.isEmpty()?"":" • niepełna wycena"),false);
  line(b,"Koszt zużytych ilości po odjęciu zapasów. Promocje wpływają na wybór, rabaty warunkowe sprawdź w zakupach. Makro może być niepełne.",false);
  if(unlabeled>0)line(b,"JoyFood bez kcal • "+unlabeled+" wariantów pominięto",true);
  if(gaps>0)line(b,"Do uzupełnienia • "+gaps+" posiłków. Sprawdź magazyn.",true);
  for(String row:preview){int p=row.indexOf('\n');line(b,row.substring(0,p),true);line(b,row.substring(p+1),false);}
  for(String k:unknown)line(b,"Bez ceny • "+products.get(k).optString("name"),false);
  CheckBox shopping=check(b,"Dodaj brakujące produkty do zakupów",true);
  if(dayCount==1)line(b,"Dzień wolny • zachowuję istniejące posiłki. Uzupełniam tylko wybrany dzień.",false);
  else line(b,"Zaplanowanie rezerwuje JoyFood. Zaznaczenie zaplanowanego JoyFood jako zjedzonego odejmie porcję z magazynu.",false);
  dialog((dayCount==1?"Dzień wolny • ":"Podgląd • ")+added+" nowych posiłków",b,"Zapisz",()->{
   if(!a.day.equals(start.toString())||!stockText.equals(a.prefs.getString(Pantry.STOCK,"{}")))throw new IllegalArgumentException("Dane zmienione. Ponów planowanie.");
   SharedPreferences.Editor ed=a.prefs.edit();
   for(String d:days.keySet()){
    if(!before.get(d).equals(a.prefs.getString("food"+d,"[]")))throw new IllegalArgumentException("Jadłospis zmieniony. Ponów planowanie.");
    ed.remove("week:auto:"+d).remove("week:context:"+d);
    if(!days.get(d).toString().equals(before.get(d)))ed.putString("food"+d,days.get(d).toString()).putBoolean("wholeMealEdited:"+d,true);
   }
   for(int i=0;i<dayCount;i++){
    String v=dayCount==1?"wolne":shiftFields.get(i).getText().toString().trim();
    ed.putString("week:shift:"+start.plusDays(i),dayOff(v)?"wolne":v);
   }
   for(String key:times.keySet())ed.putString(key,times.get(key));
   ed.apply();a.render();
   if(shopping.isChecked()){a.smartShopping.filter="Wszystkie";a.smartShopping.importPlan(dayCount);}else msg("Zapisano plan");
  });
 }
}
