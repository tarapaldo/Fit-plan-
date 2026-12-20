package pl.fitplan.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.widget.*;
import java.util.*;
import java.time.*;
import java.time.temporal.*;
import org.json.*;

final class ProgressLog {
 final MainActivity a;
 final WeekPlan ui;
 final LocalDate day;
 static final int PHOTO=7091;
 static final String[] fields={"Pas","Brzuch","Klatka","Biodra"};
 ProgressLog(MainActivity a){this.a=a;ui=new WeekPlan(a);day=ui.start;}
 double value(String key){
  try{double v=Double.parseDouble(a.prefs.getString(key,"").replace(',','.'));if(Double.isFinite(v)&&v>=0)return v;}catch(Exception ignored){}
  return Double.NaN;
 }
 String fmt(double v){return String.format(new Locale("pl","PL"),"%.1f",v);}
 void panel(){
  LinearLayout b=new LinearLayout(a);b.setOrientation(1);int p=a.dpSport(10);b.setPadding(p,0,p,p);b.setBackground(a.sportCard(0xff1d3033));a.body.addView(b);
  double kg=a.latestWeight(),goal=value("week:target");
  if(Double.isNaN(goal))goal=95;
  if(Double.isFinite(kg)){
   ui.line(b,fmt(kg)+" kg   →   "+fmt(goal)+" kg",true);
   double first=value("week:initial");
   if(first>goal){
    int percent=(int)Math.max(0,Math.min(100,Math.round((first-kg)*100/(first-goal))));
    ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);bar.setProgress(percent);b.addView(bar);
    ui.line(b,"Start "+fmt(first)+" kg   •   "+percent+"%   •   pozostało "+fmt(Math.max(0,kg-goal))+" kg",false);
   }
  }
  LocalDate sunday=day.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
  if(day.equals(sunday)&&day.equals(LocalDate.now()))ui.line(b,summary(sunday),true);
  LinearLayout actions=new LinearLayout(a);b.addView(actions);
  a.button(actions,"Raport tygodnia",()->report(sunday));
  a.button(actions,"Więcej",()->new AlertDialog.Builder(a).setTitle("Mój plan").setItems(new String[]{"Pomiary i zdjęcia","Wydatki spożywcze","Impreza • dodaj do bilansu","Cele dzienne","Kopia danych","JoyFood • stan magazynu"},(d,i)->{
   switch(i){case 0:measure();break;case 1:spend();break;case 2:party();break;case 3:a.fitness.goalSettings();break;case 4:a.backupSettings();break;case 5:ui.inventory();}
  }).show());
  for(int i=0;i<actions.getChildCount();i++)actions.getChildAt(i).setLayoutParams(new LinearLayout.LayoutParams(0,-2,i==0?1.6f:1f));
 }
 void recovery(LinearLayout b){
  int current=a.prefs.getInt("week:rest:"+day,0);
  int sum=0,count=0;
  for(int i=1;i<=7;i++){int v=a.prefs.getInt("week:rest:"+day.minusDays(i),0);if(v>0){sum+=v;count++;}}
  ui.line(b,"Regeneracja • samoocena",true);
  ui.line(b,(current==0?"Jak się dziś czujesz?":"Dzisiaj "+current+"/5")+(count==0?"":"   •   poprzednie 7 dni "+fmt((double)sum/count)+"/5 ("+count+" wpisów)"),false);
  a.button(b,"Oceń wypoczęcie",()->new AlertDialog.Builder(a).setTitle("Wypoczęcie • "+day).setItems(new String[]{"1 • bardzo słabe","2 • słabe","3 • przeciętne","4 • dobre","5 • bardzo dobre"},(d,i)->{
   a.prefs.edit().putInt("week:rest:"+day,i+1).apply();a.render();
  }).show());
 }
 void party(){
  new AlertDialog.Builder(a).setTitle("Impreza • orientacyjna porcja").setItems(new String[]{"Pizza • 150 g","Kiełbasa z grilla • 100 g","Piwo jasne • 500 ml","Chipsy • 50 g","Inny produkt"},(d,i)->{
   String slot="Przekąski i napoje";
   if(i==4){a.add(slot);return;}
   double[][] data={{150,266,11,33,10},{100,280,15,2,24},{500,43,0.5,3.5,0},{50,530,6,53,33}};
   double[] r=data[i];a.product(slot,new String[]{"Pizza","Kiełbasa z grilla","Piwo jasne","Chipsy"}[i]+" (szacunek)",i==2?"ml":"g",r[0],r[1],r[2],r[3],r[4]);
  }).show();
 }
 EditText input(LinearLayout b,String label,String key,String fallback){
  ui.line(b,label,false);EditText e=a.field(b,label,true);e.setText(a.prefs.getString(key,fallback));return e;
 }
 String checked(EditText e,double max,boolean zero){
  if(e.length()==0)return "";
  try{double v=a.number(e);if(Double.isFinite(v)&&v<=max&&(zero?v>=0:v>0))return SmartShopping.num(v);}catch(Exception ignored){}
  throw new IllegalArgumentException("Sprawdź wpisane liczby");
 }
 void spend(){
  LinearLayout b=ui.box();String k="week:spent:"+day;
  EditText e=input(b,"Łączna kwota z paragonów za dzień (zł)",k,"");
  ui.dialog("Wydatki • "+day,b,"Zapisz",()->{a.prefs.edit().putString(k,checked(e,100000,true)).apply();a.render();});
 }
 void measure(){
  LinearLayout b=ui.box();
  EditText first=input(b,"Masa startowa (kg)","week:initial",""),goal=input(b,"Cel (kg)","week:target","95");
  EditText[] body=new EditText[fields.length];
  for(int i=0;i<fields.length;i++)body[i]=input(b,fields[i]+" (cm)","week:"+fields[i]+":"+day,"");
  ui.line(b,"Zdjęcia pozostają w wybranym folderze. Kopia FitPlan nie zawiera zdjęć ani dostępu do nich.",false);
  a.button(b,"Wybierz zdjęcie • "+day,()->{
   Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
   intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
   try{a.startActivityForResult(intent,PHOTO);}catch(Exception e){ui.msg("Brak aplikacji do wyboru zdjęcia");}
  });
  TreeSet<String> dates=new TreeSet<>(Collections.reverseOrder());
  for(String k:a.prefs.getAll().keySet())if(k.matches("(photo|week:(Pas|Brzuch|Klatka|Biodra)):\\d{4}-\\d{2}-\\d{2}"))dates.add(k.substring(k.length()-10));
  for(String date:dates){
   StringBuilder s=new StringBuilder();
   for(String label:fields){String val=a.prefs.getString("week:"+label+":"+date,"");if(!val.isEmpty())s.append(label+" "+val+" cm   ");}
   String uri=a.prefs.getString("photo:"+date,"");
   if(s.length()>0||!uri.isEmpty())ui.line(b,date+"\n"+s,false);
   if(!uri.isEmpty())a.button(b,"Zobacz zdjęcie • "+date,()->photo(date,Uri.parse(uri)));
  }
  ui.dialog("Pomiary • "+day,b,"Zapisz",()->{
   SharedPreferences.Editor ed=a.prefs.edit().putString("week:initial",checked(first,600,false)).putString("week:target",checked(goal,600,false));
   for(int i=0;i<fields.length;i++)ed.putString("week:"+fields[i]+":"+day,checked(body[i],350,false));
   ed.apply();a.render();
  });
 }
 void attach(Uri uri){
  try{
   a.getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
   a.prefs.edit().putString("photo:"+day,uri.toString()).apply();photo(day.toString(),uri);
  }catch(Exception e){ui.msg("Nie udało się zapamiętać dostępu do zdjęcia");}
 }
 void photo(String date,Uri uri){
  ImageView image=new ImageView(a);image.setAdjustViewBounds(true);image.setMaxHeight(a.dpSport(460));
  new AlertDialog.Builder(a).setTitle(date).setView(image).setNegativeButton("Zamknij",null).setNeutralButton("Odłącz",(d,w)->{
   a.prefs.edit().remove("photo:"+date).apply();
   if(!a.prefs.getAll().containsValue(uri.toString()))try{a.getContentResolver().releasePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
  }).show();
  new Thread(()->{
   try{
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
    try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
    opts.inJustDecodeBounds=false;opts.inSampleSize=1;
    while(Math.max(opts.outHeight,opts.outWidth)/opts.inSampleSize>1500)opts.inSampleSize*=2;
    try(java.io.InputStream in=a.getContentResolver().openInputStream(uri)){
     Bitmap pic=BitmapFactory.decodeStream(in,null,opts);if(pic==null)throw new Exception();
     a.runOnUiThread(()->image.setImageBitmap(pic));
    }
   }catch(Exception e){a.runOnUiThread(()->ui.msg("Brak dostępu do zdjęcia"));}
  }).start();
 }
 static final class Week {
  double kcal,protein,weight,spent;int logged,weighed,receipts,incomplete;
  TreeMap<String,Integer> titles=new TreeMap<>();
  double mean(){return weighed==0?Double.NaN:weight/weighed;}
 }
 Week week(LocalDate end){
  Week w=new Week();
  for(int i=0;i<7;i++){
   String d=end.minusDays(i).toString();double kg=value("weight"+d),pln=value("week:spent:"+d);
   if(kg>0){w.weight+=kg;w.weighed++;}
   if(Double.isFinite(pln)){w.spent+=pln;w.receipts++;}
   JSONArray fs=a.smartShopping.plan(d);boolean any=false;Set<String> meals=new HashSet<>();
   for(int j=0;j<fs.length();j++){
    JSONObject f=fs.optJSONObject(j);if(f==null||!f.optBoolean("done"))continue;
    double amount=f.optDouble("g",0)/100;any=true;w.kcal+=f.optDouble("k",0)*amount;
    double[] m=a.macros(f);if(m==null)w.incomplete++;else w.protein+=m[0]*amount;
    String title=f.optString("recipeTitle",f.optString("name"));
    if(meals.add(f.optString("meal")+"|"+title))w.titles.put(title,w.titles.getOrDefault(title,0)+1);
   }
   if(any)w.logged++;
  }
  return w;
 }
 String summary(LocalDate end){
  Week w=week(end);
  return w.logged==0?"Niedziela • podsumuj tydzień":"Niedziela • "+w.logged+"/7 dni z wpisami\nŚrednio "+Math.round(w.kcal/w.logged)+" kcal i "+Math.round(w.protein/w.logged)+" g białka"+(w.incomplete>0?" (niepełne)":"");
 }
 void report(LocalDate end){
  Week w=week(end),prior=week(end.minusWeeks(1)),early=week(end.minusWeeks(3));
  LinearLayout b=ui.box();
  ui.line(b,end.minusDays(6)+" – "+end,true);
  ui.line(b,summary(end)+"\nTylko zaznaczone produkty. Niepełne dni mogą zaniżyć wynik.",false);
  ui.line(b,w.receipts>0?"Wydatki • "+SmartShopping.money(w.spent)+" ("+w.receipts+" dni z kwotą)":"Brak wpisanych wydatków",false);
  if(!w.titles.isEmpty()){
   List<String> names=new ArrayList<>(w.titles.keySet());names.sort((x,y)->w.titles.get(y)-w.titles.get(x));
   ui.line(b,"Najczęściej zaznaczane",true);
   for(int i=0;i<Math.min(3,names.size());i++)ui.line(b,w.titles.get(names.get(i))+" × "+names.get(i),false);
  }
  ui.line(b,"Trend masy ciała",true);
  ui.line(b,w.weighed==0?"Brak pomiarów":fmt(w.mean())+" kg • średnia z "+w.weighed+" pomiarów",false);
  if(w.weighed>=2&&prior.weighed>=2)ui.line(b,"Zmiana średniej względem poprzedniego tygodnia • "+fmt(w.mean()-prior.mean())+" kg",false);
  if(w.weighed>=2&&early.weighed>=2&&prior.weighed>=2&&week(end.minusWeeks(2)).weighed>=2){
   double rate=(early.mean()-w.mean())/3;
   ui.line(b,"Tempo z 4 tygodni • "+fmt(-rate)+" kg/tydz.",false);
   if(rate>.1){
    double target=value("week:target");if(Double.isNaN(target))target=95;
    SortedSet<Double> marks=new TreeSet<>(Collections.reverseOrder());marks.addAll(Arrays.asList(120d,110d,100d,target));
    for(double kg:marks)if(kg>=target&&kg<w.mean())ui.line(b,fmt(kg)+" kg   ≈   "+end.plusDays(Math.round(7*(w.mean()-kg)/rate)),false);
    ui.line(b,"Orientacyjnie przy takim samym tempie. Następne tygodnie mogą wyglądać inaczej.",false);
   }else ui.line(b,"Brak wyraźnego spadku. Sprawdź kompletność wpisów, porcje i napoje przed zmianą celu.",false);
  }else ui.line(b,"Do prognozy potrzeba minimum 2 pomiarów tygodniowo przez 4 tygodnie.",false);
  ui.line(b,"Na kolejny tydzień",true);
  if(w.logged<7)ui.line(b,"Uzupełnij brakujące dni przed oceną celu.",false);
  else{
   double delta=w.kcal/7-a.goal;
   ui.line(b,Math.abs(delta)<50?"Średnia blisko bieżącego celu.":"Średnio "+Math.round(Math.abs(delta))+" kcal "+(delta>0?"powyżej":"poniżej")+" bieżącego celu. Sprawdź porcje, zanim zmienisz ustawienia.",false);
   if(w.protein/7<a.fitness.goal("fitProteinGoal",140)&&w.incomplete==0)ui.line(b,"Przy zamianie posiłku wybierz wariant z większą ilością białka.",false);
  }
  a.button(b,"Ustawienia celów",()->a.fitness.goalSettings());
  AlertDialog d=ui.dialog("Raport niedzielny",b,null,null);
  a.button(b,"Poprzedni tydzień",()->{d.dismiss();report(end.minusWeeks(1));});
 }

 void quick(LinearLayout card,String meal){
  JSONArray current=new JSONArray();Set<String> names=new HashSet<>();
  for(int i=0;i<a.foods.length();i++){
   JSONObject f=a.foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))continue;
   if(WeekPlan.key(f).contains("joyfood"))return;
   names.add(WeekPlan.key(f));current.put(f);
  }
  double[] old=a.templateTotals(current);
  double score=Double.POSITIVE_INFINITY;JSONObject best=null;
  JSONArray lib=a.mealTemplates();
  for(int i=0;i<lib.length();i++){
   JSONObject t=lib.optJSONObject(i);
   if(t==null||!meal.equals(t.optString("category"))||t.optBoolean("work"))continue;
   JSONArray f=t.optJSONArray("foods");if(f==null||f.length()==0)continue;
   String raw=FlyerDeals.normalize(t.toString());
   if(raw.matches(".*(joyfood|joy food|flaki|kasza manna|kaszy manny|piekarnik).*"))continue;
   Set<String> ingredients=new HashSet<>();
   for(int j=0;j<f.length();j++)if(f.optJSONObject(j)!=null)ingredients.add(WeekPlan.key(f.optJSONObject(j)));
   if(ingredients.equals(names))continue;
   double[] v=a.templateTotals(f);
   if(Math.abs(v[0]-old[0])>Math.max(60,old[0]*.15)||Math.abs(v[1]-old[1])>8)continue;
   double rank=Math.abs(v[0]-old[0])+5*Math.abs(v[1]-old[1]);
   if(rank<score){score=rank;best=t;}
  }
  if(best==null)return;
  JSONArray foods=best.optJSONArray("foods");double[] v=a.templateTotals(foods);
  a.button(card,"Zamień na "+best.optString("name")+" • "+Math.round(v[0])+" kcal, B "+Math.round(v[1])+" g",()->{
   String previous=a.foods.toString();
   if(a.replaceWholeMeal(day.toString(),meal,foods)){
    String after=a.foods.toString();
    new AlertDialog.Builder(a).setTitle("Zamieniono posiłek").setMessage("Jeśli masz już zakupy, odśwież je z jadłospisu.").setPositiveButton("Gotowe",null).setNegativeButton("Cofnij",(d,w)->{
     if(after.equals(a.prefs.getString("food"+day,""))){a.prefs.edit().putString("food"+day,previous).apply();a.render();}
    }).show();
   }
  });
 }
}
