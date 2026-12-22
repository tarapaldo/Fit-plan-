package pl.fitplan.app;
import android.app.*; import android.os.*; import android.content.*; import android.graphics.Color; import android.widget.*; import android.view.*; import org.json.*; import java.text.SimpleDateFormat; import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root, body; android.content.SharedPreferences prefs; String day, tab="Dieta"; JSONArray foods; int goal=2000;
 final AutoPlan autoPlan=new AutoPlan(this);
 final GarminWeight scale=new GarminWeight(this);
 final WorkCalendar workCalendar=new WorkCalendar(this);
 final FitnessExtras fitness=new FitnessExtras(this);
 final MealGallery mealGallery=new MealGallery(this);
 final SmartShopping smartShopping=new SmartShopping(this);
 final Pantry pantry=new Pantry(this);
 final FlyerDeals flyerDeals=new FlyerDeals(this);
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("fitplan",0);day=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());if(b!=null){scanMeal=b.getString("scanMeal");scanDay=b.getString("scanDay");day=b.getString("day",day);}goal=prefs.getInt("goal",2000);prefs.registerOnSharedPreferenceChangeListener(backupListener);render();FlyerSyncService.schedule(this);sync(false);checkUpdate(false);}
 void seedPlans(){ android.content.SharedPreferences.Editor ed=prefs.edit();if(!prefs.contains("food2026-12-07")) ed.putString("food2026-12-07","[{\"name\":\"Grahamka z ziarnami\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Mozzarella Galbani\",\"g\":100,\"k\":250,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Pomidor\",\"g\":150,\"k\":18,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr naturalny Piątnica\",\"g\":200,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Banan\",\"g\":150,\"k\":89,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy włoskie\",\"g\":20,\"k\":654,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Tortellini Rana ricotta i szpinak\",\"g\":250,\"k\":260,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":5,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Serek wiejski Piątnica\",\"g\":200,\"k\":97,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":80,\"k\":260,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Ogórek konserwowy\",\"g\":100,\"k\":25,\"meal\":\"Kolacja\",\"done\":false}]");if(!prefs.contains("food2026-12-08")) ed.putString("food2026-12-08","[{\"name\":\"Jajka\",\"g\":150,\"k\":143,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Papryka\",\"g\":150,\"k\":31,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr Piątnica\",\"g\":200,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Jabłko\",\"g\":200,\"k\":52,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy\",\"g\":25,\"k\":654,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Pierś kurczaka\",\"g\":200,\"k\":120,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Ryż suchy\",\"g\":100,\"k\":350,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Warzywa\",\"g\":250,\"k\":35,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":10,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Mozzarella Galbani\",\"g\":100,\"k\":250,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":60,\"k\":260,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Pomidor\",\"g\":150,\"k\":18,\"meal\":\"Kolacja\",\"done\":false}]");if(!prefs.contains("food2026-12-09")) ed.putString("food2026-12-09","[{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Mozzarella Galbani\",\"g\":100,\"k\":250,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Ogórek konserwowy\",\"g\":100,\"k\":25,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr Piątnica\",\"g\":200,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Banan\",\"g\":150,\"k\":89,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy\",\"g\":20,\"k\":654,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Joy Food – danie gotowe (wartość orientacyjna)\",\"g\":400,\"k\":145,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Serek wiejski Piątnica\",\"g\":200,\"k\":97,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Papryka\",\"g\":150,\"k\":31,\"meal\":\"Kolacja\",\"done\":false}]");if(!prefs.contains("food2026-12-10")) ed.putString("food2026-12-10","[{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Jajka\",\"g\":150,\"k\":143,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Pomidor\",\"g\":150,\"k\":18,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Tortellini Rana ricotta i szpinak\",\"g\":250,\"k\":260,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Oliwa\",\"g\":5,\"k\":884,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Joy Food – danie gotowe (wartość orientacyjna)\",\"g\":400,\"k\":145,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Skyr Piątnica\",\"g\":200,\"k\":64,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Jabłko\",\"g\":150,\"k\":52,\"meal\":\"Kolacja\",\"done\":false}]");ed.apply();}
 void seed(){String[] meals={"Śniadanie","II śniadanie","Obiad","Kolacja"};if(!prefs.contains("food2026-12-07"))prefs.edit().putString("food2026-12-07","[{\"name\":\"Grahamka z ziarnami\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Mozzarella\",\"g\":125,\"k\":240,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Pomidor\",\"g\":150,\"k\":18,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr naturalny\",\"g\":150,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Banan\",\"g\":120,\"k\":89,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Rana tortellini ricotta i szpinak\",\"g\":250,\"k\":260,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":5,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Serek wiejski\",\"g\":200,\"k\":97,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":80,\"k\":260,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Ogórek konserwowy\",\"g\":100,\"k\":15,\"meal\":\"Kolacja\",\"done\":false}]").apply();if(!prefs.contains("food2026-12-08"))prefs.edit().putString("food2026-12-08","[{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Jajka\",\"g\":120,\"k\":143,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Papryka\",\"g\":150,\"k\":31,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr\",\"g\":150,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Jabłko\",\"g\":180,\"k\":52,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy\",\"g\":30,\"k\":600,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Pierś kurczaka\",\"g\":200,\"k\":165,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Ryż gotowany\",\"g\":250,\"k\":130,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Warzywa\",\"g\":200,\"k\":40,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":10,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Mozzarella\",\"g\":125,\"k\":240,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":80,\"k\":260,\"meal\":\"Kolacja\",\"done\":false}]").apply();if(!prefs.contains("food2026-12-09"))prefs.edit().putString("food2026-12-09","[{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Mozzarella\",\"g\":125,\"k\":240,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Papryka\",\"g\":100,\"k\":31,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr\",\"g\":150,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Banan\",\"g\":120,\"k\":89,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy\",\"g\":25,\"k\":600,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Rana tortellini ricotta i szpinak\",\"g\":250,\"k\":260,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":5,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Serek wiejski\",\"g\":200,\"k\":97,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":80,\"k\":260,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Ogórek konserwowy\",\"g\":100,\"k\":15,\"meal\":\"Kolacja\",\"done\":false}]").apply();if(!prefs.contains("food2026-12-10"))prefs.edit().putString("food2026-12-10","[{\"name\":\"Grahamka\",\"g\":100,\"k\":260,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Serek wiejski\",\"g\":200,\"k\":97,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Pomidor\",\"g\":150,\"k\":18,\"meal\":\"Śniadanie\",\"done\":false},{\"name\":\"Skyr\",\"g\":150,\"k\":64,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Banan\",\"g\":120,\"k\":89,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Orzechy\",\"g\":30,\"k\":600,\"meal\":\"II śniadanie\",\"done\":false},{\"name\":\"Pierś kurczaka\",\"g\":200,\"k\":165,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Ryż gotowany\",\"g\":250,\"k\":130,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Warzywa\",\"g\":200,\"k\":40,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Oliwa\",\"g\":10,\"k\":884,\"meal\":\"Obiad\",\"done\":false},{\"name\":\"Mozzarella\",\"g\":125,\"k\":240,\"meal\":\"Kolacja\",\"done\":false},{\"name\":\"Grahamka\",\"g\":80,\"k\":260,\"meal\":\"Kolacja\",\"done\":false}]").apply();}
 void sync(boolean manual){new Thread(()->{try{java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://raw.githubusercontent.com/tarapaldo/Fit-plan-/main/data/meal-plans.json?ts="+System.currentTimeMillis()).openConnection();conn.setConnectTimeout(10000);conn.setReadTimeout(10000);conn.setUseCaches(false);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=conn.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>1000000)throw new java.io.IOException("Too large");}}finally{conn.disconnect();}JSONObject data=new JSONObject(out.toString("UTF-8"));runOnUiThread(()->{int count=0;Iterator<String> keys=data.keys();while(keys.hasNext()){String date=keys.next();JSONArray plan=data.optJSONArray(date);if(plan==null||!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))continue;if(prefs.getBoolean("wholeMealEdited:"+date,false))continue;String key="food"+date;String previous=prefs.getString("remote"+date,"");String current=prefs.getString(key,"");if(!prefs.contains(key)||(current.equals(previous)&&!hasConsumedFood(current))){prefs.edit().putString(key,plan.toString()).putString("remote"+date,plan.toString()).apply();if(isTortelliniBreakfastPlan(date,plan))prefs.edit().putBoolean("tortelliniBreakfast20261208",true).apply();count++;}else if(mergeTortelliniBreakfast(date,plan,current,previous)){count++;}else if(mergeLateSnack(date,plan,current,previous)){count++;}}render();if(manual)Toast.makeText(this,"Zaktualizowano dni: "+count,Toast.LENGTH_LONG).show();});}catch(Exception e){if(manual)runOnUiThread(()->Toast.makeText(this,"Nie udało się pobrać jadłospisów",Toast.LENGTH_LONG).show());}}).start();}
 boolean hasConsumedFood(String raw){try{JSONArray a=new JSONArray(raw);for(int i=0;i<a.length();i++){JSONObject f=a.optJSONObject(i);if(f!=null&&f.optBoolean("done"))return true;}return false;}catch(Exception e){return true;}}
 boolean isTortelliniBreakfastPlan(String date,JSONArray plan){
  if(!"2026-12-08".equals(date))return false;
  int count=0;
  for(int i=0;i<plan.length();i++){JSONObject f=plan.optJSONObject(i);if(f!=null&&"II śniadanie".equals(f.optString("meal"))){count++;if(!f.optString("name").startsWith("Tortellini")||f.optDouble("g")!=235)return false;}}
  return count==1;
 }
 boolean mergeTortelliniBreakfast(String date,JSONArray plan,String current,String previous){
  if(!isTortelliniBreakfastPlan(date,plan)||prefs.getBoolean("tortelliniBreakfast20261208",false))return false;
  try{
   JSONArray local=new JSONArray(current),prior=new JSONArray(previous.isEmpty()?"[]":previous),merged=new JSONArray(),baseline=new JSONArray();
   JSONObject replacement=null;
   for(int i=0;i<plan.length();i++){JSONObject f=plan.optJSONObject(i);if(f!=null&&"II śniadanie".equals(f.optString("meal")))replacement=f;}
   if(replacement==null)return false;
   if(isTortelliniBreakfastPlan(date,local)){prefs.edit().putBoolean("tortelliniBreakfast20261208",true).apply();return false;}
   // Never replace a breakfast with local changes or recorded consumption.
   if(previous.isEmpty())return false;
   JSONArray localMeal=new JSONArray(),priorMeal=new JSONArray();
   for(int i=0;i<local.length();i++){JSONObject f=local.optJSONObject(i);if(f!=null&&"II śniadanie".equals(f.optString("meal"))){if(f.optBoolean("done"))return false;localMeal.put(f);}}
   for(int i=0;i<prior.length();i++){JSONObject f=prior.optJSONObject(i);if(f!=null&&"II śniadanie".equals(f.optString("meal")))priorMeal.put(f);}
   if(!localMeal.toString().equals(priorMeal.toString()))return false;
   for(int j=0;j<2;j++){JSONArray source=j==0?local:prior,target=j==0?merged:baseline;boolean inserted=false;
    for(int i=0;i<source.length();i++){JSONObject f=source.optJSONObject(i);if(f!=null&&"II śniadanie".equals(f.optString("meal"))){if(!inserted){target.put(new JSONObject(replacement.toString()));inserted=true;}}else target.put(source.get(i));}
    if(!inserted)target.put(new JSONObject(replacement.toString()));
   }
   prefs.edit().putString("food"+date,merged.toString()).putString("remote"+date,baseline.toString()).putBoolean("tortelliniBreakfast20261208",true).apply();
   return true;
  }catch(Exception e){return false;}
 }
 boolean mergeLateSnack(String date,JSONArray plan,String current,String previous){
  if(!date.equals("2026-12-07")||prefs.getBoolean("lateSnack20261207",false))return false;
  try{
   JSONArray local=new JSONArray(current),prior=new JSONArray(previous.isEmpty()?"[]":previous);
   ArrayList<JSONObject> additions=new ArrayList<>();
   for(int i=0;i<plan.length();i++){JSONObject f=plan.optJSONObject(i);if(f!=null&&"Przekąski i napoje".equals(f.optString("meal"))&&(f.optString("name").equals("Fruvita Skyr naturalny bez laktozy")||f.optString("name").equals("Banan")))additions.add(f);}
   if(additions.size()!=2)return false;
   boolean changed=false;
   for(JSONObject f:additions){boolean exists=false;for(JSONArray list:new JSONArray[]{local,prior})for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(item!=null&&f.optString("meal").equals(item.optString("meal"))&&f.optString("name").equals(item.optString("name")))exists=true;}if(!exists){local.put(new JSONObject(f.toString()));changed=true;}}
   android.content.SharedPreferences.Editor ed=prefs.edit().putBoolean("lateSnack20261207",true);
   if(changed)ed.putString("food"+date,local.toString());
   ed.apply();return changed;
  }catch(Exception e){return false;}
 }
 void checkUpdate(boolean manual){new Thread(()->{try{java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/tarapaldo/Fit-plan-/releases/latest").openConnection();conn.setConnectTimeout(10000);conn.setReadTimeout(10000);conn.setRequestProperty("Accept","application/vnd.github+json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=conn.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>1000000)throw new java.io.IOException();}}finally{conn.disconnect();}JSONObject release=new JSONObject(out.toString("UTF-8"));int version=Integer.parseInt(release.getString("tag_name").replace("fitplan-",""));int installed=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;String url="https://github.com/tarapaldo/Fit-plan-/releases/download/fitplan-"+version+"/FitPlan.apk";runOnUiThread(()->{if(version>installed&&!isFinishing())new AlertDialog.Builder(this).setTitle("Nowa wersja FitPlan").setMessage("Pobierz aktualizację i potwierdź instalację. Nie usuwaj obecnej aplikacji.").setPositiveButton("Pobierz APK",(d,w)->startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)))).setNegativeButton("Później",null).show();else if(manual)Toast.makeText(this,"Masz aktualną wersję",0).show();});}catch(Exception e){if(manual)runOnUiThread(()->Toast.makeText(this,"Nie udało się sprawdzić aktualizacji",0).show());}}).start();}
 void load(){try{foods=new JSONArray(prefs.getString("food"+day,"[]"));}catch(Exception e){foods=new JSONArray();}}
 void save(){WeekPlan.saveMeals(this);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffeef3f5);t.setPadding(8,12,8,12);return t;}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff263b30));b.setOnClickListener(v->r.run());l.addView(b);}
 EditText field(LinearLayout l,String hint,boolean num){EditText e=new EditText(this);e.setHint(hint);if(num)e.setInputType(8194);e.setTextColor(0xfff5f8fa);e.setHintTextColor(0xffb6c4ca);e.setTextSize(16);e.setMinHeight(dpSport(48));e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff84979e));l.addView(e);return e;}
 double number(EditText e){return Double.parseDouble(e.getText().toString().replace(',','.'));}
 void weekPicker(LinearLayout host){
 Calendar selected=Calendar.getInstance();try{selected.setTime(new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(day));}catch(Exception e){}
 Calendar monday=(Calendar)selected.clone();monday.add(Calendar.DAY_OF_MONTH,-((monday.get(Calendar.DAY_OF_WEEK)+5)%7));
 java.text.SimpleDateFormat iso=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US),shortDate=new java.text.SimpleDateFormat("d MMM",new Locale("pl","PL"));
 Calendar sunday=(Calendar)monday.clone();sunday.add(Calendar.DAY_OF_MONTH,6);
 LinearLayout calendar=new LinearLayout(this);calendar.setOrientation(1);calendar.setPadding(dpSport(6),dpSport(2),dpSport(6),dpSport(5));host.addView(calendar,new LinearLayout.LayoutParams(-1,-2));
 LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER);calendar.addView(header,new LinearLayout.LayoutParams(-1,dpSport(32)));
 TextView prev=compact("‹",26,0xffa3e86b,true);prev.setGravity(Gravity.CENTER);prev.setPadding(0,0,0,0);prev.setContentDescription("Poprzedni tydzień");header.addView(prev,new LinearLayout.LayoutParams(dpSport(44),-1));prev.setOnClickListener(v->{Calendar d=(Calendar)selected.clone();d.add(Calendar.DAY_OF_MONTH,-7);day=iso.format(d.getTime());render();});
 TextView range=compact(shortDate.format(monday.getTime())+" – "+shortDate.format(sunday.getTime()),13,0xffd0dedb,true);range.setGravity(Gravity.CENTER);range.setPadding(dpSport(5),0,dpSport(5),0);header.addView(range,new LinearLayout.LayoutParams(-2,-1));
 TextView next=compact("›",26,0xffa3e86b,true);next.setGravity(Gravity.CENTER);next.setPadding(0,0,0,0);next.setContentDescription("Następny tydzień");header.addView(next,new LinearLayout.LayoutParams(dpSport(44),-1));next.setOnClickListener(v->{Calendar d=(Calendar)selected.clone();d.add(Calendar.DAY_OF_MONTH,7);day=iso.format(d.getTime());render();});
 LinearLayout week=new LinearLayout(this);week.setGravity(Gravity.CENTER_VERTICAL);calendar.addView(week,new LinearLayout.LayoutParams(-1,-2));String[] names={"Pn","Wt","Śr","Cz","Pt","So","Nd"};
 for(int k=0;k<7;k++){Calendar d=(Calendar)monday.clone();d.add(Calendar.DAY_OF_MONTH,k);final String date=iso.format(d.getTime());boolean active=date.equals(day);LinearLayout cell=new LinearLayout(this);cell.setOrientation(1);cell.setGravity(Gravity.CENTER);cell.setPadding(0,0,0,dpSport(3));TextView name=compact(names[k],10,active?0xffa7fa64:0xffc7d6d9,false);name.setGravity(Gravity.CENTER);name.setPadding(0,0,0,dpSport(3));cell.addView(name);
 TextView circle=compact(""+d.get(Calendar.DAY_OF_MONTH),14,active?0xff142010:0xffe6eeee,true);circle.setGravity(Gravity.CENTER);circle.setPadding(0,0,0,0);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);bg.setColor(active?0xff90f43c:0x00000000);circle.setBackground(bg);cell.addView(circle,new LinearLayout.LayoutParams(dpSport(29),dpSport(29)));cell.setContentDescription(date);cell.setOnClickListener(v->{day=date;render();});week.addView(cell,new LinearLayout.LayoutParams(0,-2,1));}
 }
 ScrollView sportScroll;String sportScrollKey="";
 void render(){workCalendar.refresh(day);String key=tab+day;int previousScroll=sportScroll!=null&&key.equals(sportScrollKey)?sportScroll.getScrollY():0;load();root=new LinearLayout(this);root.setOrientation(1);final int pad=(int)(8*getResources().getDisplayMetrics().density+0.5f);root.setPadding(dpSport(7),pad,dpSport(7),pad);root.setOnApplyWindowInsetsListener((view,insets)->{int left,top,right,bottom;if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout()|android.view.WindowInsets.Type.ime());left=bars.left;top=bars.top;right=bars.right;bottom=bars.bottom;}else{left=insets.getSystemWindowInsetLeft();top=insets.getSystemWindowInsetTop();right=insets.getSystemWindowInsetRight();bottom=insets.getSystemWindowInsetBottom();}view.setPadding(dpSport(7)+left,pad+top,dpSport(7)+right,pad+bottom);return insets;});final boolean gallery=tab.equals("Posiłki");root.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,gallery?new int[]{0xfff7f8f2,0xffeef1e8}:new int[]{0xff151b1e,0xff20282b,0xff151b1e}));FrameLayout heroFrame=new FrameLayout(this);heroFrame.setBackground(sportCard(0xff10191f));heroFrame.setClipToOutline(true);int photoId=getResources().getIdentifier("sport_header","drawable",getPackageName());if(photoId!=0){ImageView picture=new ImageView(this);picture.setImageResource(photoId);picture.setScaleType(ImageView.ScaleType.CENTER_CROP);heroFrame.addView(picture,new FrameLayout.LayoutParams(-1,-1));View shade=new View(this);shade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,new int[]{0xb0091319,0x30091319,0x08091319}));heroFrame.addView(shade,new FrameLayout.LayoutParams(-1,-1));}else heroFrame.addView(new MountainHeader(),new FrameLayout.LayoutParams(-1,-1));LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dpSport(10),0,dpSport(5),0);LinearLayout brand=new LinearLayout(this);brand.setOrientation(1);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));android.text.SpannableString logo=new android.text.SpannableString("FitPlan");logo.setSpan(new android.text.style.ForegroundColorSpan(0xff90ff19),0,3,33);TextView title=compact("FitPlan",30,0xfff5f8fa,true);title.setText(logo);brand.addView(title);brand.addView(compact("Cześć, Łukasz! 👋",18,0xfff4f8fa,true));brand.addView(compact("Trzymaj formę! 💪",12,0xffc7e9ae,false));brand.addView(compact(bmiSummary(),12,0xffe6f4df,true));TextView watch=compact("⌚",24,0xffb0ff64,true);watch.setGravity(Gravity.CENTER);watch.setContentDescription("Garmin");watch.setOnClickListener(v->{tab="Garmin";render();});top.addView(watch,new LinearLayout.LayoutParams(dpSport(43),dpSport(43)));TextView gear=compact("⚙",26,0xffeef3f5,true);gear.setGravity(Gravity.CENTER);gear.setOnClickListener(v->sportSettings());top.addView(gear,new LinearLayout.LayoutParams(dpSport(43),dpSport(43)));View fade=new View(this);fade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x000d171c,0x180d171c,0xe211191e}));heroFrame.addView(fade,new FrameLayout.LayoutParams(-1,-1));LinearLayout heroContent=new LinearLayout(this);heroContent.setOrientation(1);heroFrame.addView(heroContent,new FrameLayout.LayoutParams(-1,-2));heroContent.addView(top,new LinearLayout.LayoutParams(-1,dpSport(122)));weekPicker(heroContent);if(gallery){root.addView(mealGallery.header(),new LinearLayout.LayoutParams(-1,dpSport(130)));TextView dateLabel=compact("Plan na "+day+"  •  Zmień datę na ekranie Start",12,MealGallery.MUTED,false);root.addView(dateLabel);}else root.addView(heroFrame,new LinearLayout.LayoutParams(-1,dpSport(220)));LinearLayout nav=new LinearLayout(this);for(String s:new String[]{"Dieta","Posiłki","Trening","Zakupy","Waga"}){boolean selected=s.equals(tab);LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);String symbol=s.equals("Dieta")?"⌂":s.equals("Posiłki")?"🍴":s.equals("Trening")?"🏋":s.equals("Waga")?"▥":"🛒";TextView ni=compact(symbol,23,gallery?(selected?MealGallery.GREEN:MealGallery.MUTED):(selected?0xff96ff23:0xffe6ecef),true);ni.setGravity(Gravity.CENTER);item.addView(ni);TextView nt=compact(s.equals("Dieta")?"Start":s.equals("Waga")?"Postępy":s,11,gallery?(selected?MealGallery.GREEN:MealGallery.MUTED):(selected?0xff96ff23:0xffd9e3e8),true);nt.setGravity(Gravity.CENTER);item.addView(nt);item.setBackground(gallery?sportCard(selected?0xffdcebd4:0xfff7f8f2):sportGradient(selected?0xff2e4e1b:0xff18252a,selected?0xff0b1c0c:0xff111a1e,selected?0xff79e52b:0xff304047));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,dpSport(55),1);np.setMargins(dpSport(2),dpSport(4),dpSport(2),0);nav.addView(item,np);item.setOnClickListener(v->{tab=s;render();});}nav.setBackground(sportCard(gallery?0xfff7f8f2:0xff11191d));ScrollView sc=new ScrollView(this);sportScroll=sc;sportScrollKey=key;sc.setVerticalScrollBarEnabled(false);body=new LinearLayout(this);body.setOrientation(1);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));root.addView(nav);setContentView(root);root.requestApplyInsets();if(gallery)mealGallery.render(body);else if(tab.equals("Dieta"))diet();else if(tab.equals("Waga"))weight();else if(tab.equals("Zakupy"))smartShopping.render(body,previousScroll);else if(tab.equals("Magazyn"))pantry.render(body);else if(tab.equals("Garmin"))garminPanel();else training();if(previousScroll>0&&!tab.equals("Zakupy"))sc.post(()->sc.scrollTo(0,previousScroll));}
 double[] macros(JSONObject f){if(f.has("p")&&f.has("c")&&f.has("f"))return new double[]{f.optDouble("p"),f.optDouble("c"),f.optDouble("f")};String n=f.optString("name").toLowerCase(Locale.ROOT);if(n.contains("graham"))return new double[]{9,48,3};if(n.contains("skyr"))return new double[]{11,4,0.2};if(n.contains("banan"))return new double[]{1.1,20,0.3};if(n.contains("tortellini"))return new double[]{10,34,9};if(n.contains("oliwa"))return new double[]{0,0,100};if(n.contains("serek wiejski"))return new double[]{11,3,4.5};if(n.contains("ogórek"))return new double[]{0.5,2,0.1};if(n.contains("jajka"))return new double[]{12.6,0.7,9.5};if(n.contains("papryka"))return new double[]{1,5,0.3};if(n.contains("jabłko"))return new double[]{0.3,12,0.2};if(n.contains("orzechy"))return new double[]{15,10,57};if(n.contains("kurczaka"))return new double[]{31,0,3.6};if(n.contains("ryż gotowany"))return new double[]{2.7,28,0.3};if(n.contains("warzywa"))return new double[]{2,6,0.5};if(n.contains("mozzarella"))return new double[]{18,2,18};if(n.contains("pomidor"))return new double[]{0.9,3,0.2};return null;}
 String totals(String meal,boolean eaten){double kcal=0,p=0,c=0,t=0;boolean missing=false,estimated=false;for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null||(meal!=null&&!meal.equals(f.optString("meal")))||(eaten&&!f.optBoolean("done")))continue;double g=f.optDouble("g",0)/100;kcal+=g*f.optDouble("k",0);double[] m=macros(f);if(m==null){missing=true;continue;}if(!f.has("p"))estimated=true;p+=g*m[0];c+=g*m[1];t+=g*m[2];}return String.format(Locale.US,"%.0f kcal | B %.1f g | W %.1f g | T %.1f g",kcal,p,c,t)+(missing?" (niepełne makro)":estimated?" (szacunek)":"");}
 void summary(String meal){TextView t=label("Plan: "+totals(meal,false)+"\nZjedzone: "+totals(meal,true),15);t.setBackgroundColor(0xff202a30);body.addView(t);}
 String mealTime(String meal){String manual=prefs.getString("mealTime:"+day+":"+meal,null);if(manual!=null)return manual;String plannedTime=prefs.getString("week:mealTime:"+day+":"+meal,null);if(plannedTime!=null)return plannedTime;String auto=workCalendar.mealTime(day,meal);if(auto!=null)return auto;String[] times; if(day.equals("2026-12-08"))times=new String[]{"3:00","8:00","13:00","18:00"};else if(day.equals("2026-12-07"))times=new String[]{"8:00","11:00","14:00","18:30"};else if(java.util.Arrays.asList("2026-12-01","2026-12-05","2026-12-09","2026-12-15","2026-12-19","2026-12-22").contains(day))times=new String[]{"5:00","9:00","13:00","18:00"};else if(java.util.Arrays.asList("2026-12-02","2026-12-06","2026-12-10","2026-12-16","2026-12-20").contains(day))times=new String[]{"10:00","14:00","17:00","22:00"};else times=new String[]{"8:00","11:00","14:00","19:00"};int i=java.util.Arrays.asList("Śniadanie","II śniadanie","Obiad","Kolacja").indexOf(meal);return prefs.getString("mealTime:"+day+":"+meal,i<0?(day.equals("2026-12-07")&&meal.equals("Przekąski i napoje")?"23:00":""):times[i]);}
 void editMealTime(String meal){String current=mealTime(meal);String[] parts=current.isEmpty()?new String[]{"12","00"}:current.split(":");final String date=day;new android.app.TimePickerDialog(this,(view,h,m)->{prefs.edit().putString("mealTime:"+date+":"+meal,String.format(Locale.US,"%02d:%02d",h,m)).apply();render();},Integer.parseInt(parts[0]),Integer.parseInt(parts[1]),true).show();}
 void shiftTimes(){final String date=day;new TimePickerDialog(this,(view,h,m)->{String[] names={"Śniadanie","II śniadanie","Obiad","Kolacja"};int[] offsets={-60,180,480,780};android.content.SharedPreferences.Editor ed=prefs.edit();for(int i=0;i<4;i++){int t=(h*60+m+offsets[i]+1440)%1440;ed.putString("mealTime:"+date+":"+names[i],String.format(Locale.US,"%02d:%02d",t/60,t%60));}ed.apply();render();},6,0,true).show();}
 final int CREATE_BACKUP=731, OPEN_BACKUP=732;
 final android.os.Handler backupHandler=new android.os.Handler(android.os.Looper.getMainLooper());
 final java.util.concurrent.ExecutorService backupWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
 final Runnable backupTick=()->flushBackup();
 final android.content.SharedPreferences.OnSharedPreferenceChangeListener backupListener=(p,k)->{if(k!=null&&backupKey(k)&&p.contains("backupUri")){backupHandler.removeCallbacks(backupTick);backupHandler.postDelayed(backupTick,350);}};
 boolean backupKey(String k){return k!=null&&(k.matches("(food|remote|weight|shift|training)\\d{4}-\\d{2}-\\d{2}")||k.startsWith("week:")||k.startsWith("mealTime:")||k.startsWith("wholeMealEdited:")||k.startsWith("adaptiveApplied:")||k.startsWith("mealFavorite:")||k.startsWith("fitWater:")||k.startsWith("fitWorkout:")||k.equals("fitProteinGoal")||k.equals("fitStepGoal")||k.equals("fitWaterGoal")||Arrays.asList("wholeMealTemplates","goal","profileHeightCm","productCatalog","shopping","shoppingPrices","pantryStock","pantryOffers","lateSnack20261207","tortelliniBreakfast20261208").contains(k));}
 String backupJson() throws Exception{
  JSONObject values=new JSONObject();for(Map.Entry<String,?> entry:prefs.getAll().entrySet())if(backupKey(entry.getKey()))values.put(entry.getKey(),entry.getValue());
  return new JSONObject().put("format","FitPlan-backup").put("version",1).put("savedAt",System.currentTimeMillis()).put("values",values).toString();
 }
 void backupSettings(){
  boolean enabled=prefs.contains("backupUri");
  new AlertDialog.Builder(this).setTitle("Kopia danych FitPlan").setMessage((enabled?"Automatyczna kopia jest włączona.":"Automatyczna kopia jest wyłączona.")+"\n\nWybierz plik w folderze Pobrane lub Dokumenty, poza folderem aplikacji. Zapisujemy posiłki, oznaczenia zjedzonych produktów, własne produkty, wagę, listę zakupów i ustawienia, obwody i wydatki. Zdjęcia pozostają poza kopią. Plik zawiera prywatne dane. Możesz wskazać folder w chmurze dostępny w systemowym oknie wyboru. Po reinstalacji wybierz Przywróć dane z kopii.").setPositiveButton(enabled?"Zapisz teraz":"Wybierz plik",(d,w)->{if(enabled)writeBackup(true);else chooseBackup();}).setNeutralButton(enabled?"Zmień plik":"Anuluj",(d,w)->{if(enabled)chooseBackup();}).setNegativeButton(enabled?"Wyłącz":"Zamknij",(d,w)->{if(enabled)prefs.edit().remove("backupUri").apply();}).show();
 }
 void chooseBackup(){
  Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"FitPlan-kopia.json");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,CREATE_BACKUP);
 }
 JSONObject readBackupDocument(String raw) throws Exception {
  if(!raw.trim().startsWith("<"))return new JSONObject(raw);
  org.xmlpull.v1.XmlPullParser parser=android.util.Xml.newPullParser();
  parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_DOCDECL,false);
  parser.setInput(new java.io.StringReader(raw));
  parser.nextTag();parser.require(org.xmlpull.v1.XmlPullParser.START_TAG,null,"map");
  JSONObject values=new JSONObject();int event;
  while((event=parser.nextTag())==org.xmlpull.v1.XmlPullParser.START_TAG){
   String type=parser.getName(),key=parser.getAttributeValue(null,"name"),v=parser.getAttributeValue(null,"value");
   Object value;
   if("string".equals(type))value=parser.nextText();
   else if("int".equals(type)||"long".equals(type)||"float".equals(type)||"boolean".equals(type)){
    if("int".equals(type))value=Integer.valueOf(v);else if("long".equals(type))value=Long.valueOf(v);else if("float".equals(type))value=Double.valueOf(v);else value=Boolean.valueOf(v);
    parser.nextTag();parser.require(org.xmlpull.v1.XmlPullParser.END_TAG,null,type);
   }else{throw new java.io.IOException("Nieznany typ danych kopii");}
   if(backupKey(key))values.put(key,value);
  }
  parser.require(org.xmlpull.v1.XmlPullParser.END_TAG,null,"map");
  boolean hasDiary=false;Iterator<String> it=values.keys();while(it.hasNext())if(it.next().matches("food[0-9]{4}-[0-9]{2}-[0-9]{2}"))hasDiary=true;
  if(!hasDiary)throw new java.io.IOException("Brak zapisanych posiłków");
  return new JSONObject().put("format","FitPlan-backup").put("version",1).put("values",values);
 }
 void chooseRestore(){
  Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,OPEN_BACKUP);
 }
 void flushBackup(){backupHandler.removeCallbacks(backupTick);writeBackup(false);}
 void writeBackup(boolean manual){
  String raw=prefs.getString("backupUri","");if(raw.isEmpty())return;
  try{String data=backupJson();android.net.Uri uri=android.net.Uri.parse(raw);backupWorker.execute(()->{try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new java.io.IOException("Brak pliku");out.write(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));out.flush();if(manual)runOnUiThread(()->Toast.makeText(this,"Kopia zapisana",Toast.LENGTH_LONG).show());}catch(Exception e){runOnUiThread(()->{if(raw.equals(prefs.getString("backupUri",""))){prefs.edit().remove("backupUri").apply();Toast.makeText(this,"Nie udało się zapisać kopii. Włącz kopię ponownie w ustawieniach.",Toast.LENGTH_LONG).show();}});}});}catch(Exception e){if(manual)Toast.makeText(this,"Nie udało się przygotować kopii",Toast.LENGTH_LONG).show();}
 }
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
  super.onActivityResult(requestCode,resultCode,data);if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;
  android.net.Uri uri=data.getData();if(requestCode==ProgressLog.PHOTO){new ProgressLog(this).attach(uri);return;}
  if(requestCode==CREATE_BACKUP){try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);prefs.edit().putString("backupUri",uri.toString()).apply();writeBackup(true);}catch(Exception e){Toast.makeText(this,"Nie uzyskano trwałego dostępu do pliku",Toast.LENGTH_LONG).show();}}
  else if(requestCode==OPEN_BACKUP){backupWorker.execute(()->{try{java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new java.io.IOException();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>20000000)throw new java.io.IOException("Za duży plik");}}
   JSONObject backup=readBackupDocument(out.toString("UTF-8"));if(!"FitPlan-backup".equals(backup.optString("format"))||backup.optInt("version")!=1)throw new Exception();JSONObject values=backup.getJSONObject("values");int count=0;Iterator<String> keys=values.keys();while(keys.hasNext()){String k=keys.next();if(!backupKey(k))continue;Object val=values.get(k);if(k.matches("(food|remote)\\d{4}-\\d{2}-\\d{2}")){if(!(val instanceof String))throw new Exception();new JSONArray((String)val);if(k.startsWith("food"))count++;}if(k.equals("goal")&&!(val instanceof Number))throw new Exception();if(k.equals("profileHeightCm")&&!(val instanceof Number))throw new Exception();}
   final int days=count;runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Przywrócić kopię?").setMessage("Kopia obejmuje "+days+" dni posiłków. Zastąpi dane dla tych samych dni i ustawienia zawarte w pliku. Inne dni pozostaną bez zmian.").setPositiveButton("Przywróć",(d,w)->{try{android.content.SharedPreferences.Editor ed=prefs.edit();Iterator<String> it=values.keys();while(it.hasNext()){String k=it.next();if(!backupKey(k))continue;Object val=values.get(k);if(val instanceof String)ed.putString(k,(String)val);else if(val instanceof Boolean)ed.putBoolean(k,(Boolean)val);else if(k.equals("profileHeightCm")&&val instanceof Number)ed.putFloat(k,((Number)val).floatValue());else if(val instanceof Integer)ed.putInt(k,(Integer)val);else if(val instanceof Long)ed.putLong(k,(Long)val);else if(val instanceof Number)ed.putFloat(k,((Number)val).floatValue());}
   if(!ed.commit())throw new Exception();goal=prefs.getInt("goal",2000);render();Toast.makeText(this,"Przywrócono dane",Toast.LENGTH_LONG).show();
   if(!prefs.contains("backupUri"))new AlertDialog.Builder(this).setTitle("Włączyć automatyczną kopię?").setMessage("Wybierz nowy plik, aby kolejne zmiany były zapisywane automatycznie.").setPositiveButton("Wybierz plik",(x,y)->chooseBackup()).setNegativeButton("Później",null).show();
   }catch(Exception e){Toast.makeText(this,"Nie udało się przywrócić danych",Toast.LENGTH_LONG).show();}}).setNegativeButton("Anuluj",null).show());
   }catch(Exception e){runOnUiThread(()->Toast.makeText(this,"Nieprawidłowa lub uszkodzona kopia FitPlan",Toast.LENGTH_LONG).show());}});}
 }
 void sportSettings(){String[] options={"Godziny według pracy","Pobierz jadłospisy online","Sprawdź aktualizacje","Zmień cel kalorii","Automatyczna kopia danych","Przywróć dane z kopii","Kalendarz pracy – automatyczne godziny"};new AlertDialog.Builder(this).setTitle("Ustawienia FitPlan").setItems(options,(d,i)->{if(i==0)shiftTimes();else if(i==1)sync(true);else if(i==2)checkUpdate(true);else if(i==4)backupSettings();else if(i==5)chooseRestore();else if(i==6)workCalendar.settings();else{LinearLayout l=new LinearLayout(this);EditText e=field(l,"Cel kcal",true);e.setText(""+goal);new AlertDialog.Builder(this).setTitle("Cel dzienny").setView(l).setPositiveButton("Zapisz",(dd,w)->{try{int n=(int)number(e);if(n>0){goal=n;prefs.edit().putInt("goal",n).apply();render();}}catch(Exception ex){}}).setNegativeButton("Anuluj",null).show();}}).show();}
 String expandedMeal="";
 void diet(){workCalendar.panel(body,false);double sum=0;for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null&&f.optBoolean("done"))sum+=f.optDouble("g")*f.optDouble("k")/100;}if(tab.equals("Dieta")){fitness.goals(body,sum);autoPlan.ensure(false);button(body,"Zmień grafik lub budżet tygodnia",()->new WeekPlan(this).open());new ProgressLog(this).panel();garminSummary(sum);TextView daily=compact(totals(null,true),12,0xffbdcdd2,false);daily.setGravity(Gravity.CENTER);body.addView(daily);adaptivePanel(body);}TextView title=compact("🍴  Posiłki • "+day,20,0xfff0f5f6,true);title.setPadding(dpSport(4),dpSport(9),0,dpSport(7));body.addView(title);if(tab.equals("Posiłki"))button(body,"Baza całych posiłków",()->mealLibraryCategory());
 String[] meals={"Śniadanie","II śniadanie","Obiad","Kolacja","Przekąski i napoje"};String[] icons={"🍳","🥪","🍝","🥗","🍎"};
 for(int j=0;j<meals.length;j++){final String meal=meals[j];LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dpSport(4),dpSport(3),dpSport(5),dpSport(3));card.setBackground(sportGradient(0xff283a41,0xff111c21,0xff4b5c63));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dpSport(8);body.addView(card,cp);
 LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);card.addView(head);CheckBox all=new CheckBox(this);all.setButtonTintList(android.content.res.ColorStateList.valueOf(0xff83ef39));int count=0,done=0;boolean checkShopping=false;StringBuilder names=new StringBuilder();for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))continue;count++;if(f.optBoolean("checkShopping"))checkShopping=true;if(f.optBoolean("done"))done++;if(names.length()>0)names.append(" • ");names.append(f.optString("name"));}boolean completed=count>0&&count==done;all.setChecked(completed);all.setEnabled(count>0);if(completed||meal.equals(expandedMeal))card.setBackground(sportGradient(0xff233e2a,0xff101c19,0xff8ce42f));head.addView(all,new LinearLayout.LayoutParams(dpSport(40),dpSport(44)));all.setOnCheckedChangeListener((v,on)->{try{for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null&&meal.equals(f.optString("meal")))f.put("done",on);}save();render();}catch(Exception e){}});
 View art=mealPhoto(meal,icons[j]);head.addView(art);LinearLayout info=new LinearLayout(this);info.setOrientation(1);head.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView name=compact(meal+"  "+mealTime(meal),16,0xfff4f8fa,true);info.addView(name);TextView desc=compact(names.length()==0?"Dodaj produkt":(checkShopping&&!completed?"Sprawdź zakupy • ":"")+names.toString(),12,0xffc7d4da,false);desc.setMaxLines(1);desc.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(desc);TextView macro=compact(totals(meal,false),11,0xffd1e6d1,false);info.addView(macro);if(!meal.equals("Przekąski i napoje")){TextView swap=compact("⇄",23,0xffa7fa64,true);swap.setGravity(Gravity.CENTER);swap.setPadding(0,0,0,0);swap.setContentDescription("Wymień cały posiłek: "+meal);android.graphics.drawable.GradientDrawable circle=new android.graphics.drawable.GradientDrawable();circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);circle.setColor(0xff263c2d);circle.setStroke(dpSport(1),0xff80ce49);swap.setBackground(circle);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dpSport(42),dpSport(42));sp.setMargins(dpSport(4),0,dpSport(3),0);head.addView(swap,sp);swap.setOnClickListener(v->mealLibrary(meal));}TextView arrow=compact(meal.equals(expandedMeal)?"⌃":"⌄",24,0xfff2f7fa,true);arrow.setGravity(Gravity.CENTER);head.addView(arrow,new LinearLayout.LayoutParams(dpSport(26),-2));View.OnClickListener toggle=v->{expandedMeal=meal.equals(expandedMeal)?"":meal;render();};head.setOnClickListener(toggle);info.setOnClickListener(toggle);arrow.setOnClickListener(toggle);if(meal.equals(expandedMeal)){inlineMeal(card,meal);if(!meal.equals("Przekąski i napoje")){if(count>0&&done==0)new ProgressLog(this).quick(card,meal);button(card,"⇄ Wymień cały posiłek",()->mealLibrary(meal));button(card,"Zapisz cały posiłek w bazie",()->saveWholeMealTemplate(meal));}}}}
 TextView compact(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);t.setPadding(dpSport(3),dpSport(3),dpSport(3),dpSport(3));if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);return t;}
 android.graphics.drawable.GradientDrawable sportGradient(int a,int b,int stroke){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{a,b});d.setCornerRadius(dpSport(15));d.setStroke(dpSport(1),stroke);return d;}
 View sportIcon(String symbol,int size,String name){TextView t=compact(symbol,size>=dpSport(42)?27:21,0xffa4ff45,false);t.setGravity(Gravity.CENTER);t.setContentDescription(name);t.setBackground(sportGradient(0xff263a32,0xff15221e,0xff394b42));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(size,size);p.setMargins(0,dpSport(2),dpSport(5),dpSport(2));t.setLayoutParams(p);return t;}
 View foodPhoto(String name,int size){return sportIcon(foodIcon(name),size,name);}
 View mealPhoto(String meal,String icon){return sportIcon(icon,dpSport(43),meal);}
 class MountainHeader extends View {
  final android.graphics.Paint p=new android.graphics.Paint(3);
  MountainHeader(){super(MainActivity.this);}
  void ridge(android.graphics.Canvas c,int color,float[] xy){p.setShader(null);p.setColor(color);android.graphics.Path q=new android.graphics.Path();q.moveTo(0,100);for(int i=0;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);q.lineTo(400,100);q.close();c.drawPath(q,p);}
  protected void onDraw(android.graphics.Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/400f,getHeight()/100f);p.setShader(new android.graphics.LinearGradient(0,0,400,95,new int[]{0xff0a131a,0xff213b48,0xffba702f},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,0,400,100,p);p.setShader(null);p.setColor(0xfff0ac55);c.drawCircle(319,27,13,p);ridge(c,0xff354958,new float[]{0,64,32,41,52,54,102,24,128,50,175,17,211,58,249,28,282,58,334,32,400,66});ridge(c,0xff182c35,new float[]{0,69,51,50,81,73,137,43,186,69,235,48,266,72,322,44,400,77});ridge(c,0xff0c201e,new float[]{0,84,38,70,94,83,151,64,207,88,264,72,304,91,359,65,400,82});p.setShader(new android.graphics.LinearGradient(0,0,330,0,new int[]{0xe6091015,0x77091015,0x11091015},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,0,400,100,p);p.setShader(null);c.restore();}
 }
  String foodIcon(String n){n=n.toLowerCase(Locale.ROOT);if(n.contains("mlek"))return "🥛";if(n.contains("owsian"))return "🥣";if(n.contains("banan"))return "🍌";if(n.contains("pomidor"))return "🍅";if(n.contains("graham")||n.contains("buł"))return "🍞";if(n.contains("mozzarella")||n.contains("ser"))return "🧀";if(n.contains("tortellini"))return "🍝";if(n.contains("jaj"))return "🥚";if(n.contains("skyr")||n.contains("jogurt"))return "🥣";if(n.contains("orzech")||n.contains("migda"))return "🥜";if(n.contains("jabł"))return "🍎";if(n.contains("papryk"))return "🫑";if(n.contains("ogór"))return "🥒";if(n.contains("kurcz"))return "🍗";if(n.contains("ryż"))return "🍚";if(n.contains("oliw"))return "🫒";if(n.contains("rukol")||n.contains("sałat"))return "🥬";if(n.contains("awok"))return "🥑";if(n.contains("kaw"))return "☕";if(n.contains("lasag"))return "🍝";return "🍽";}


 // Suggest a modest, optional adjustment to the existing plan. Never edit consumed entries.
 final String[] adaptiveMeals={"Śniadanie","II śniadanie","Obiad","Kolacja"};
 double adaptiveEnergy(JSONObject f){double v=foodKcal(f);return Double.isFinite(v)&&v>0?v:0;}
 int adaptiveMealIndex(JSONObject f){return Arrays.asList(adaptiveMeals).indexOf(f.optString("meal"));}
 double adaptiveTotal(JSONArray rows,boolean eatenOnly){double v=0;for(int i=0;i<rows.length();i++){JSONObject f=rows.optJSONObject(i);if(f!=null&&(!eatenOnly||f.optBoolean("done")))v+=adaptiveEnergy(f);}return v;}
 boolean adaptiveEligible(JSONObject f){
  if(f.optBoolean("done")||adaptiveMealIndex(f)<0||!"g".equals(f.optString("unit","g"))||portionStep(f)!=10)return false;
  String n=f.optString("name").toLowerCase(Locale.ROOT);
  if(n.contains("joy")||n.contains("gotow")||n.contains("tortellini")||n.contains("lasagn")||n.contains("lazani"))return false;
  // Only obvious side dishes or added oils; keep protein sources and vegetables intact.
  if(!(n.matches("^(ryż|makaron|kasza|ziemniaki|oliwa|olej)( |$).*")))return false;
  double[] m=macros(f);double k=f.optDouble("k",0);
  if(m==null||!Double.isFinite(m[0])||m[0]<0||!Double.isFinite(k)||k<=0||m[0]>8)return false;
  double g=f.optDouble("g",0);return Double.isFinite(g)&&g>0;
 }
 JSONArray adaptiveProposal(JSONArray original)throws JSONException{
  JSONArray next=new JSONArray(original.toString());
  if(goal<1600||adaptiveTotal(original,true)<=0)return next;
  double excess=adaptiveTotal(original,false)-goal;
  double budget=Math.min(excess,Math.min(250,goal*.10));
  if(excess<50||budget<=0)return next;
  double[] totals=new double[4],cuts=new double[4];boolean[] started=new boolean[4];
  int latest=-1;
  for(int i=0;i<original.length();i++){JSONObject f=original.optJSONObject(i);if(f==null)continue;int m=adaptiveMealIndex(f);if(m<0)continue;totals[m]+=adaptiveEnergy(f);if(f.optBoolean("done")){started[m]=true;latest=Math.max(latest,m);}}
  int minuteNow=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)*60+Calendar.getInstance().get(Calendar.MINUTE);
  for(int m=latest+1;m<4&&budget>0;m++){
   if(started[m])continue;
   String time=mealTime(adaptiveMeals[m]);if(time==null||!time.matches("[0-9]{1,2}:[0-9]{2}"))continue;
   String[] hm=time.split(":");int plannedMinute=Integer.parseInt(hm[0])*60+Integer.parseInt(hm[1]);if(plannedMinute<minuteNow)continue;
   double floor=m==1?200:300;
   double allowance=Math.max(0,Math.min(totals[m]*.15,totals[m]-floor));
   // Spread the reduction across available meals; no meal is removed.
   for(int i=0;i<original.length()&&budget>0;i++){JSONObject f=original.optJSONObject(i);if(f==null||adaptiveMealIndex(f)!=m||!adaptiveEligible(f))continue;
    double g=f.optDouble("g"),k=f.optDouble("k");
    double step=k>=700?1:5;
    double grams=Math.floor(Math.min(g*.20,Math.min(budget,allowance-cuts[m])*100/k)/step)*step;
    if(grams<step||g-grams<=0)continue;
    double cut=grams*k/100;next.getJSONObject(i).put("g",g-grams);cuts[m]+=cut;budget-=cut;
   }
  }
  return next;
 }
 void adaptivePanel(LinearLayout host){
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  if(!day.equals(today))return;
  double eaten=adaptiveTotal(foods,true),planned=adaptiveTotal(foods,false);
  if(eaten<=0||planned-goal<50)return;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dpSport(9),dpSport(8),dpSport(9),dpSport(8));panel.setBackground(sportGradient(0xff263a32,0xff15221e,0xff394b42));host.addView(panel);
  panel.addView(compact("Inteligentny dietetyk",17,0xffa3e86b,true));
  panel.addView(compact(String.format(Locale.US,"Zjedzone %.0f kcal • plan %.0f / %d kcal (+%.0f)",eaten,planned,goal,planned-goal),13,0xffeef3f5,false));
  if(prefs.getBoolean("adaptiveApplied:"+day,false)){panel.addView(compact("Dzisiejsza korekta została już zastosowana. Bez dalszego ograniczania posiłków.",12,0xffd0dedb,false));return;}
  if(eaten>=goal){panel.addView(compact("Cel osiągnięty lub przekroczony. Nie pomijaj posiłków z powodu nadwyżki; wróć do zwykłego planu.",12,0xffd0dedb,false));return;}
  try{
   JSONArray proposal=adaptiveProposal(foods);double saved=planned-adaptiveTotal(proposal,false);
   if(saved<5){panel.addView(compact("Brak odpowiedniej korekty porcji. Zachowaj normalne posiłki.",12,0xffd0dedb,false));return;}
   panel.addView(compact(String.format(Locale.US,"Możliwa łagodna korekta: około %.0f kcal mniej. Zjedzone produkty, godziny i dania gotowe bez zmian.",saved),12,0xffd0dedb,false));
   button(panel,"Pokaż proponowane zmiany",()->adaptivePreview());
  }catch(Exception e){panel.addView(compact("Nie udało się przygotować propozycji.",12,0xffd0dedb,false));}
 }
 void adaptivePreview(){
  load();final String date=day,snapshot=foods.toString();
  if(prefs.getBoolean("adaptiveApplied:"+date,false)||adaptiveTotal(foods,true)>=goal)return;
  try{
   final JSONArray proposal=adaptiveProposal(foods);
   double before=adaptiveTotal(foods,false),after=adaptiveTotal(proposal,false);
   if(before-after<5){Toast.makeText(this,"Brak bezpiecznej korekty",Toast.LENGTH_SHORT).show();return;}
   StringBuilder msg=new StringBuilder(String.format(Locale.US,"Plan dnia: %.0f → %.0f kcal (cel %d kcal)\n\n",before,after,goal));
   for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i),p=proposal.optJSONObject(i);if(f==null||p==null||f.optDouble("g")==p.optDouble("g"))continue;msg.append(f.optString("meal")).append(": ").append(f.optString("name")).append("\n").append(amountLabel(f)).append(" → ").append(amountLabel(p)).append("\n");}
   msg.append("\nZmiana jest dobrowolna. Nie musisz wyrównywać całej nadwyżki. Zjedzone produkty pozostają bez zmian.");
   new AlertDialog.Builder(this).setTitle("Dostosuj pozostałe posiłki").setMessage(msg.toString()).setNegativeButton("Zostaw plan",null).setPositiveButton("Zastosuj",(d,w)->{
    if(!date.equals(day)||!snapshot.equals(prefs.getString("food"+date,""))||prefs.getBoolean("adaptiveApplied:"+date,false)){Toast.makeText(this,"Plan się zmienił. Otwórz propozycję ponownie.",Toast.LENGTH_LONG).show();return;}
    if(prefs.edit().putString("food"+date,proposal.toString()).putBoolean("adaptiveApplied:"+date,true).putBoolean("wholeMealEdited:"+date,true).commit()){render();Toast.makeText(this,"Zapisano korektę jadłospisu",Toast.LENGTH_SHORT).show();}else Toast.makeText(this,"Nie zapisano zmian",Toast.LENGTH_LONG).show();
   }).show();
  }catch(Exception e){Toast.makeText(this,"Nie udało się przygotować korekty",Toast.LENGTH_SHORT).show();}
 }
 void mealLibraryCategory(){new AlertDialog.Builder(this).setTitle("Baza całych posiłków — co wymienić?").setItems(new String[]{"Śniadanie","II śniadanie","Obiad","Kolacja"},(d,i)->mealLibrary(new String[]{"Śniadanie","II śniadanie","Obiad","Kolacja"}[i])).show();}
 JSONArray mealTemplates(){
  JSONArray a=new JSONArray();
  try(java.io.InputStream in=getAssets().open("whole-meals.json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
   byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);a=new JSONArray(out.toString("UTF-8"));
  }catch(Exception e){Toast.makeText(this,"Nie udało się odczytać bazy posiłków",Toast.LENGTH_LONG).show();}
  try(java.io.InputStream in=getAssets().open("grill-meals.json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
   byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
   JSONArray grill=new JSONArray(out.toString("UTF-8"));
   for(int i=0;i<grill.length();i++)a.put(grill.getJSONObject(i));
  }catch(Exception e){android.util.Log.e("FitPlan","Błąd odczytu przepisów z grilla",e);}
  addGoActiveTemplates(a);
  try{JSONArray own=new JSONArray(prefs.getString("wholeMealTemplates","[]"));for(int i=0;i<own.length();i++)a.put(own.get(i));}catch(Exception e){}
  return a;
 }
 boolean mealAlreadyEaten(String meal){for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null&&meal.equals(f.optString("meal"))&&f.optBoolean("done"))return true;}return false;}
 double[] templateTotals(JSONArray a){double[] v=new double[4];for(int i=0;i<a.length();i++){JSONObject f=a.optJSONObject(i);if(f==null)continue;double g=f.optDouble("g",0)/100;v[0]+=g*f.optDouble("k",0);double[] m=macros(f);if(m!=null)for(int j=0;j<3;j++)v[j+1]+=g*m[j];}return v;}
 double otherPlannedKcal(String meal){double sum=0;for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null&&!meal.equals(f.optString("meal")))sum+=f.optDouble("g",0)*f.optDouble("k",0)/100;}return sum;}
 double swapTarget(String meal){double share=meal.equals("Śniadanie")?0.24:meal.equals("II śniadanie")?0.18:meal.equals("Obiad")?0.32:0.23;return Math.max(0,Math.min(goal*share,goal-otherPlannedKcal(meal)));}
 double swapRank(JSONObject t,double target,double remaining,String meal){double[] v=templateTotals(t.optJSONArray("foods"));double minProtein=meal.equals("II śniadanie")?20:30;return Math.abs(v[0]-target)+Math.max(0,v[0]-remaining)*3+Math.max(0,minProtein-v[1])*6;}
 void mealLibrary(String meal){
  load();if(mealAlreadyEaten(meal)){Toast.makeText(this,"Posiłek ma zjedzone produkty. Nie można go wymienić bez odznaczenia.",Toast.LENGTH_LONG).show();return;}
  final String date=day;JSONArray all=mealTemplates();LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(12),dpSport(8),dpSport(12),dpSport(8));
  final double other=otherPlannedKcal(meal), remaining=goal-other, kcalTarget=swapTarget(meal);
  l.addView(compact(String.format(Locale.US,"Cel dnia: %d kcal • Inne posiłki: %.0f kcal",goal,other),14,0xffe6eeee,true));
  l.addView(compact(String.format(Locale.US,"Na ten posiłek: %s • sugerowane ~%.0f kcal",remaining>=0?String.format(Locale.US,"%.0f kcal",remaining):"brak wolnych kalorii",kcalTarget),13,remaining>=0?0xffa3e86b:0xffffb29f,true));
  l.addView(compact("Zamienniki dopasowane do Twojego celu. Godzina bez zmian. Makro orientacyjne.",12,0xffd0dedb,false));
  EditText search=field(l,"Szukaj całego posiłku",false);CheckBox work=new CheckBox(this);work.setText("W pracy — pokaż również Joyfood");work.setTextColor(0xffeef3f5);l.addView(work);
  CheckBox fit=new CheckBox(this);fit.setText("Tylko w dziennym limicie kcal");fit.setTextColor(0xffeef3f5);l.addView(fit);
  LinearLayout results=new LinearLayout(this);results.setOrientation(1);ScrollView sc=new ScrollView(this);sc.addView(results);l.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Baza całych posiłków").setView(l).setNegativeButton("Anuluj",null).create();
  Runnable refresh=()->{results.removeAllViews();ArrayList<JSONObject> matches=new ArrayList<>();String q=search.getText().toString().trim().toLowerCase(new Locale("pl","PL"));
   for(int i=0;i<all.length();i++){JSONObject t=all.optJSONObject(i);if(t==null||!meal.equals(t.optString("category"))||(!work.isChecked()&&t.optBoolean("work"))||!t.optString("name").toLowerCase(new Locale("pl","PL")).contains(q))continue;JSONArray a=t.optJSONArray("foods");if(a!=null&&a.length()>0&&(!fit.isChecked()||templateTotals(a)[0]<=remaining))matches.add(t);}
   Collections.sort(matches,(a,b)->Double.compare(swapRank(a,kcalTarget,remaining,meal),swapRank(b,kcalTarget,remaining,meal)));
   for(JSONObject t:matches){JSONArray a=t.optJSONArray("foods");double[] v=templateTotals(a);StringBuilder desc=new StringBuilder();for(int j=0;j<a.length();j++){JSONObject f=a.optJSONObject(j);if(f==null)continue;if(desc.length()>0)desc.append(" • ");desc.append(f.optString("name")).append(" ").append(amountLabel(f));}
    LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dpSport(8),dpSport(8),dpSport(8),dpSport(8));card.setBackground(sportGradient(0xff283a41,0xff111c21,0xff4b5c63));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dpSport(6);results.addView(card,cp);
    card.addView(compact(t.optString("name"),16,0xfff0f5f6,true));card.addView(compact(String.format(Locale.US,"~%.0f kcal | B %.1f g | W %.1f g | T %.1f g",v[0],v[1],v[2],v[3]),13,0xffa3e86b,true));double projected=other+v[0];boolean fits=projected<=goal;card.addView(compact(String.format(Locale.US,"Plan dnia po wymianie: %.0f / %d kcal • %s",projected,goal,fits?"w limicie":String.format(Locale.US,"+%.0f ponad cel",projected-goal)),12,fits?0xffa3e86b:0xffffb29f,true));card.addView(compact(desc.toString(),12,0xffd0dedb,false));card.addView(compact(t.optString("prep"),11,0xffbdcdd2,false));
    button(card,"Wybierz cały posiłek",()->new AlertDialog.Builder(this).setTitle("Wymienić "+meal+"?").setMessage(t.optString("name")+"\nZastąpi wszystkie niezjedzone składniki tego posiłku.\n"+String.format(Locale.US,"Plan dnia: %.0f / %d kcal%s",projected,goal,fits?"":" — ponad cel")).setNegativeButton("Anuluj",null).setPositiveButton("Wymień",(d,w)->{if(replaceWholeMeal(date,meal,a)){dialog.dismiss();}}).show());
   }if(matches.isEmpty())results.addView(label(fit.isChecked()?"Brak posiłków w pozostałym limicie. Odznacz filtr, aby zobaczyć inne propozycje.":"Brak pasujących posiłków",14));
  };
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable e){}});work.setOnCheckedChangeListener((v,on)->refresh.run());fit.setOnCheckedChangeListener((v,on)->refresh.run());refresh.run();dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*0.85));
 }
 boolean replaceWholeMeal(String date,String meal,JSONArray a){
  if(!day.equals(date))return false;load();if(mealAlreadyEaten(meal)){Toast.makeText(this,"Posiłek zawiera zjedzone produkty. Nie zmieniono danych.",Toast.LENGTH_LONG).show();return false;}
  try{JSONArray next=new JSONArray();for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))next.put(foods.get(i));}
   if(a.length()==0)throw new Exception();for(int i=0;i<a.length();i++){JSONObject f=new JSONObject(a.getJSONObject(i).toString());if(!Double.isFinite(f.optDouble("g"))||f.optDouble("g")<=0||!Double.isFinite(f.optDouble("k"))||f.optDouble("k")<0)throw new Exception();f.put("meal",meal);f.put("done",false);next.put(f);}
   if(!prefs.edit().putString("food"+date,next.toString()).putBoolean("wholeMealEdited:"+date,true).commit())throw new Exception();foods=next;expandedMeal=meal;render();Toast.makeText(this,"Wymieniono cały posiłek",Toast.LENGTH_SHORT).show();return true;
  }catch(Exception e){Toast.makeText(this,"Nie udało się wymienić posiłku",Toast.LENGTH_LONG).show();return false;}
 }
 void saveWholeMealTemplate(String meal){
  load();JSONArray a=new JSONArray();boolean work=false;try{for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))continue;JSONObject copy=new JSONObject(f.toString());copy.put("done",false);a.put(copy);if(f.optString("name").toLowerCase(Locale.ROOT).replace(" ","").contains("joyfood"))work=true;}}catch(Exception e){return;}
  if(a.length()==0){Toast.makeText(this,"Najpierw dodaj składniki posiłku",Toast.LENGTH_SHORT).show();return;}
  final boolean workOnly=work;LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText n=field(l,"Nazwa całego posiłku",false);
  new AlertDialog.Builder(this).setTitle("Zapisz w bazie posiłków").setView(l).setNegativeButton("Anuluj",null).setPositiveButton("Zapisz",(d,w)->{String name=n.getText().toString().trim();if(name.isEmpty())return;try{JSONArray own=new JSONArray(prefs.getString("wholeMealTemplates","[]"));own.put(new JSONObject().put("category",meal).put("name",name).put("foods",a).put("work",workOnly).put("prep","Twój zapisany posiłek"));prefs.edit().putString("wholeMealTemplates",own.toString()).apply();Toast.makeText(this,"Zapisano cały posiłek",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Nie udało się zapisać posiłku",Toast.LENGTH_SHORT).show();}}).show();
 }


 String swapGroup(JSONObject f){
  if(f.has("swapGroup"))return f.optString("swapGroup");
  String n=catalogNormalize(f.optString("name"));
  if(n.matches(".*(tortellini|ravioli|lasagn|spaghetti bolognese|joyfood|gotowe danie|pierogi).*"))return "danie";
  if(n.matches(".*(flak|kurcz|indyk|drobi|szynk|schab|wolow|wieprz|tunczyk|losos|dorsz|jajk|tofu|mieso|kielbas).*"))return "bialko";
  if(n.matches(".*(ogor|pomidor|papryk|rukol|salat|marchew|rzodkiew|brokul|kalafior|cukini|warzyw|kapust).*")&&!n.matches(".*(sos|passata|koncentrat|ketchup|zupa).*"))return "warzywa";
  if(n.matches(".*(skyr|jogurt|serek|mozzarella|twarog|kefir|ser|mleko).*"))return "nabial";
  if(n.matches(".*(graham|bulka|chleb|pieczyw|tortilla|bagiet|kajzer).*"))return "pieczywo";
  if(n.matches(".*(ryz|makaron|kasza|ziemniak|platki|owsian|kuskus).*"))return "skrobia";
  if(n.matches(".*(banan|jabl|gruszk|pomarancz|mandaryn|truskaw|borow|malin|kiwi|winogron|owoc).*"))return "owoce";
  if(n.matches(".*(oliwa|olej|maslo|orzech|migdal|awokado|pesto|majonez).*"))return "tluszcze";
  return "";
 }
 void ingredientSeed(Map<String,JSONObject> entries,String name,String group,double amount,double k,double p,double c,double fat){
  JSONObject f=catalogFood(name,"g",amount,k,p,c,fat);try{f.put("swapGroup",group).put("source","Wartości orientacyjne; sprawdź etykietę");}catch(Exception e){}catalogAdd(entries,f);
 }
 LinkedHashMap<String,JSONObject> ingredientCandidates(){
  LinkedHashMap<String,JSONObject> m=new LinkedHashMap<>();
  ingredientSeed(m,"Ogórek świeży","warzywa",100,15,.7,3.6,.1);
  ingredientSeed(m,"Pomidor","warzywa",100,18,.9,3.9,.2);
  ingredientSeed(m,"Papryka czerwona","warzywa",100,31,1,6,.3);
  ingredientSeed(m,"Rzodkiewka","warzywa",100,16,.7,3.4,.1);
  ingredientSeed(m,"Sałata","warzywa",100,15,1.4,2.9,.2);
  ingredientSeed(m,"Marchew","warzywa",100,41,.9,9.6,.2);
  ingredientSeed(m,"Pierś z kurczaka po obróbce","bialko",150,165,31,0,3.6);
  ingredientSeed(m,"Pierś z indyka po obróbce","bialko",150,135,29,0,1.6);
  ingredientSeed(m,"Dorsz po obróbce","bialko",150,105,23,0,.9);
  ingredientSeed(m,"Tuńczyk w sosie własnym (odsączony)","bialko",120,110,25,0,1);
  ingredientSeed(m,"Jajka gotowane","bialko",100,143,12.6,.7,9.5);
  ingredientSeed(m,"Twaróg półtłusty","nabial",150,133,18.7,3.7,4.7);
  ingredientSeed(m,"Skyr naturalny","nabial",150,65,11,4,.2);
  ingredientSeed(m,"Serek wiejski","nabial",200,97,11,3,4.5);
  ingredientSeed(m,"Mozzarella light","nabial",125,165,20,2,8);
  ingredientSeed(m,"Chleb żytni","pieczywo",70,230,7,45,2);
  ingredientSeed(m,"Ryż gotowany","skrobia",150,130,2.7,28,.3);
  ingredientSeed(m,"Ziemniaki gotowane","skrobia",200,87,1.9,20,.1);
  ingredientSeed(m,"Kasza gryczana gotowana","skrobia",150,92,3.4,20,.6);
  ingredientSeed(m,"Makaron gotowany","skrobia",150,150,5,30,1);
  ingredientSeed(m,"Gruszka","owoce",150,57,.4,15,.1);
  ingredientSeed(m,"Jabłko","owoce",150,52,.3,12,.2);
  ingredientSeed(m,"Banan","owoce",120,89,1.1,20,.3);
  for(JSONObject f:localCatalog().values())catalogAdd(m,f);
  JSONArray templates=mealTemplates();for(int i=0;i<templates.length();i++){JSONObject t=templates.optJSONObject(i);if(t==null||t.optBoolean("work"))continue;JSONArray a=t.optJSONArray("foods");if(a!=null)for(int j=0;j<a.length();j++)catalogAdd(m,a.optJSONObject(j));}
  return m;
 }
 boolean validSwapFood(JSONObject f){double k=f.optDouble("k",-1);return Double.isFinite(k)&&k>=0&&k<=1000&&!f.optString("name").trim().isEmpty();}
 double foodKcal(JSONObject f){return f.optDouble("g",0)*f.optDouble("k",0)/100;}
 double proposedSwapAmount(JSONObject old,JSONObject f){
  double original=old.optDouble("g",100), target=foodKcal(old), k=f.optDouble("k",0), normal=f.optDouble("g",100);
  if(!Double.isFinite(normal)||normal<=0)normal=100;
  if(!Double.isFinite(original)||original<=0)original=100;
  boolean sameUnit=old.optString("unit","g").equals(f.optString("unit","g"));
  if(sameUnit&&"warzywa".equals(swapGroup(old))&&"warzywa".equals(swapGroup(f))&&Math.abs(original*k/100-target)<=25)return original;
  if(k<=0||target<=0)return sameUnit?original:normal;
  double ideal=100*target/k;
  double min=Math.max(5,normal*.35),max=Math.max(min,Math.min(600,normal*2.5));
  if(sameUnit){min=Math.min(min,Math.max(5,original*.5));max=Math.min(600,Math.max(max,original*1.5));}
  return Math.max(1,Math.round(Math.max(min,Math.min(max,ideal))/5)*5);
 }
 double ingredientRank(JSONObject old,JSONObject f){
  double g=proposedSwapAmount(old,f), diff=Math.abs(g*f.optDouble("k")/100-foodKcal(old));
  double[] a=macros(old),b=macros(f);double proteinPenalty=0;
  if("bialko".equals(swapGroup(old))&&a!=null&&b!=null&&a[0]>=0&&b[0]>=0)proteinPenalty=Math.max(0,old.optDouble("g")*a[0]/100-g*b[0]/100)*3;
  return diff+proteinPenalty;
 }
 void ingredientSwap(int index,JSONObject selected){
  if(selected.optBoolean("done")){Toast.makeText(this,"Najpierw odznacz zjedzony produkt, jeśli chcesz go zmienić.",Toast.LENGTH_LONG).show();return;}
  final String date=day, snapshot=selected.toString(), group=swapGroup(selected);
  LinkedHashMap<String,JSONObject> local=ingredientCandidates();
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(12),dpSport(8),dpSport(12),dpSport(8));
  l.addView(compact(selected.optString("name")+" • "+amountLabel(selected)+" • "+Math.round(foodKcal(selected))+" kcal",16,0xffeef3f5,true));
  l.addView(compact("Podpowiedzi o podobnej kaloryczności. Ilość możesz zmienić przed zatwierdzeniem.",12,0xffc7d4da,false));
  EditText search=field(l,"Szukaj zamiennika (np. pomidor)",false);search.setSingleLine(true);
  CheckBox similar=new CheckBox(this);similar.setText("Podobny rodzaj produktu");similar.setChecked(!group.isEmpty());similar.setTextColor(0xffeef3f5);l.addView(similar);
  ScrollView sc=new ScrollView(this);LinearLayout results=new LinearLayout(this);results.setOrientation(1);sc.addView(results);l.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Wymień składnik").setView(l).setNegativeButton("Anuluj",null).create();
  Runnable refresh=()->{
   results.removeAllViews();String q=catalogSearchText(search.getText().toString());LinkedHashMap<String,JSONObject> pool=new LinkedHashMap<>(local);
   List<CatalogEntry> bulk=packagedCatalog;if(bulk!=null&&q.length()>=2){int added=0;for(CatalogEntry entry:bulk){if(catalogMatches(entry.hay,q)&&validSwapFood(entry.item)&&(!similar.isChecked()||group.equals(swapGroup(entry.item)))){catalogAdd(pool,entry.item);if(++added>=250)break;}}}
   ArrayList<JSONObject> matches=new ArrayList<>();HashSet<String> names=new HashSet<>();
   for(JSONObject f:pool.values()){String n=catalogNormalize(f.optString("name"));if(!validSwapFood(f)||n.equals(catalogNormalize(selected.optString("name")))||n.contains("flak")||n.contains("joyfood")||!catalogMatches(catalogHay(f),q)||(!similar.isChecked()?false:!group.equals(swapGroup(f)))||!names.add(n))continue;matches.add(f);}
   Collections.sort(matches,(a,b)->Double.compare(ingredientRank(selected,a),ingredientRank(selected,b)));
   int count=0;for(JSONObject f:matches){if(count++>=50)break;double amount=proposedSwapAmount(selected,f),k=amount*f.optDouble("k")/100,delta=k-foodKcal(selected);double[] m=macros(f);
    TextView choice=compact(f.optString("name")+"\n"+String.format(Locale.US,"%.0f %s • %.0f kcal (%+.0f) %s",amount,f.optString("unit","g"),k,delta,m!=null&&m[0]>=0?String.format(Locale.US,"• B %.1f g",amount*m[0]/100):"• makro niepełne"),14,0xffeef3f5,false);
    choice.setPadding(dpSport(10),dpSport(10),dpSport(10),dpSport(10));choice.setBackground(sportCard(0xff25353b));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dpSport(5);results.addView(choice,lp);
    choice.setOnClickListener(v->confirmIngredientSwap(date,index,snapshot,selected,f,amount,dialog));
   }
   if(matches.isEmpty())results.addView(label("Brak wyników. Zmień nazwę lub odznacz filtr podobnego rodzaju.",14));
  };
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int c,int f){}public void onTextChanged(CharSequence x,int a,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable e){}});similar.setOnCheckedChangeListener((v,on)->refresh.run());
  refresh.run();dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.85));
  if(packagedCatalog==null)new Thread(()->{try{loadPackagedCatalog();runOnUiThread(()->{if(dialog.isShowing())refresh.run();});}catch(Exception e){}}).start();
 }
 void confirmIngredientSwap(String date,int index,String snapshot,JSONObject old,JSONObject f,double amount,AlertDialog parent){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(12),dpSport(8),dpSport(12),dpSport(8));l.addView(label(f.optString("name"),16));EditText qty=field(l,"Ilość ("+f.optString("unit","g")+")",true);qty.setText(String.format(Locale.US,"%.0f",amount));TextView preview=label("",14);l.addView(preview);
  Runnable update=()->{try{double q=number(qty),k=q*f.optDouble("k")/100;preview.setText(String.format(Locale.US,"Nowa porcja: %.0f kcal (%+.0f kcal).",k,k-foodKcal(old)));}catch(Exception e){preview.setText("Podaj ilość");}};qty.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int c,int f){}public void onTextChanged(CharSequence x,int a,int b,int c){update.run();}public void afterTextChanged(android.text.Editable e){}});update.run();
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Potwierdź wymianę składnika").setView(l).setNegativeButton("Anuluj",null).setPositiveButton("Wymień",null).create();d.show();d.getButton(-1).setOnClickListener(v->{
   try{double q=number(qty);if(!Double.isFinite(q)||q<=0||q>10000||!validSwapFood(f))throw new Exception();if(!date.equals(day))throw new Exception();load();JSONObject current=foods.optJSONObject(index);if(current==null||!snapshot.equals(current.toString())||current.optBoolean("done")){Toast.makeText(this,"Posiłek zmienił się. Otwórz wymianę ponownie.",Toast.LENGTH_LONG).show();d.dismiss();parent.dismiss();return;}
    JSONObject replacement=new JSONObject();replacement.put("name",f.optString("name")).put("g",q).put("unit",f.optString("unit","g")).put("k",f.optDouble("k")).put("meal",current.optString("meal")).put("done",false);
    double[] m=macros(f);if(m!=null&&Double.isFinite(m[0])&&Double.isFinite(m[1])&&Double.isFinite(m[2])&&m[0]>=0&&m[1]>=0&&m[2]>=0)replacement.put("p",m[0]).put("c",m[1]).put("f",m[2]);
    for(String key:new String[]{"brand","pack","store","source","barcode","swapGroup"})if(f.has(key))replacement.put(key,f.get(key));
    JSONArray next=new JSONArray(foods.toString());next.put(index,replacement);
    if(!prefs.edit().putString("food"+date,next.toString()).putBoolean("wholeMealEdited:"+date,true).commit())throw new Exception();foods=next;d.dismiss();parent.dismiss();render();Toast.makeText(this,"Wymieniono składnik",Toast.LENGTH_SHORT).show();
   }catch(Exception e){Toast.makeText(this,"Nie udało się wymienić — sprawdź ilość",Toast.LENGTH_LONG).show();}
  });
 }

 void inlineMeal(LinearLayout card,String meal){for(int i=0;i<foods.length();i++){final int index=i;JSONObject f=foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))continue;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setBackground(sportCard(0xff141c21));card.addView(row);CheckBox cb=new CheckBox(this);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xff83ef39));cb.setChecked(f.optBoolean("done"));row.addView(cb,new LinearLayout.LayoutParams(dpSport(38),dpSport(42)));cb.setOnCheckedChangeListener((v,on)->{try{f.put("done",on);save();render();}catch(Exception e){}});View thumbnail=foodPhoto(f.optString("name"),dpSport(34));row.addView(thumbnail);thumbnail.setOnClickListener(v->showProductDetails(f));TextView n=compact(f.optString("name")+"\n"+Math.round(f.optDouble("g")*f.optDouble("k")/100)+" kcal",13,0xfff0f5f6,false);row.addView(n,new LinearLayout.LayoutParams(0,-2,1));n.setOnClickListener(v->showProductDetails(f));TextView amount=compact(amountLabel(f)+" ✎",12,0xffd7f0d7,true);amount.setBackground(sportGradient(0xff25353b,0xff131f24,0xff4b5d65));row.addView(amount);amount.setOnClickListener(v->editGrams(f));TextView swapItem=compact("⇄",19,0xffa7fa64,true);swapItem.setGravity(Gravity.CENTER);swapItem.setPadding(0,0,0,0);swapItem.setContentDescription("Wymień składnik: "+f.optString("name"));android.graphics.drawable.GradientDrawable swapBg=new android.graphics.drawable.GradientDrawable();swapBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);swapBg.setColor(0xff263c2d);swapBg.setStroke(dpSport(1),0xff80ce49);swapItem.setBackground(swapBg);LinearLayout.LayoutParams si=new LinearLayout.LayoutParams(dpSport(34),dpSport(34));si.setMargins(dpSport(3),0,dpSport(3),0);row.addView(swapItem,si);swapItem.setOnClickListener(v->ingredientSwap(index,f));TextView more=compact("⋮",22,0xffeef3f5,true);row.addView(more);more.setOnClickListener(v->new AlertDialog.Builder(this).setItems(new String[]{"Szczegóły","Wymień składnik","Usuń produkt"},(d,k)->{if(k==0)showProductDetails(f);else if(k==1)ingredientSwap(index,f);else{foods.remove(index);save();render();}}).show());}TextView total=compact("Zjedzone: "+totals(meal,true),12,0xff9aff37,true);card.addView(total);LinearLayout actions=new LinearLayout(this);card.addView(actions);TextView addAction=compact("+ Dodaj produkt",13,0xff9aff37,true);actions.addView(addAction,new LinearLayout.LayoutParams(0,dpSport(36),1));addAction.setGravity(Gravity.CENTER);addAction.setOnClickListener(v->add(meal));TextView hourAction=compact("Zmień godzinę",13,0xffd5e0e5,true);hourAction.setGravity(Gravity.CENTER);actions.addView(hourAction,new LinearLayout.LayoutParams(0,dpSport(36),1));hourAction.setOnClickListener(v->editMealTime(meal));}
 void mealDetails(String meal){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(12),dpSport(8),dpSport(12),dpSport(8));l.setBackgroundColor(0xff182126);ScrollView sc=new ScrollView(this);sc.addView(l);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(meal).setView(sc).setNegativeButton("Zamknij",null).create();button(l,"Zmień godzinę",()->{dialog.dismiss();editMealTime(meal);});for(int i=0;i<foods.length();i++){final int index=i;JSONObject f=foods.optJSONObject(i);if(f==null||!meal.equals(f.optString("meal")))continue;CheckBox cb=new CheckBox(this);cb.setText(f.optString("name")+" • "+amountLabel(f));cb.setTextColor(0xffeef3f5);cb.setChecked(f.optBoolean("done"));l.addView(cb);cb.setOnCheckedChangeListener((v,on)->{try{f.put("done",on);save();render();}catch(Exception e){}});LinearLayout actions=new LinearLayout(this);l.addView(actions);button(actions,"Szczegóły",()->showProductDetails(f));button(actions,"Gramatura",()->{dialog.dismiss();editGrams(f);});button(l,"Wymień składnik",()->{dialog.dismiss();ingredientSwap(index,f);});button(actions,"Usuń",()->new AlertDialog.Builder(this).setMessage("Usunąć produkt?").setPositiveButton("Usuń",(d,w)->{foods.remove(index);save();dialog.dismiss();render();}).setNegativeButton("Anuluj",null).show());}button(l,"+ Dodaj produkt",()->{dialog.dismiss();add(meal);});dialog.show();}
 void showProductDetails(JSONObject f){String brand=f.optString("brand","Nieustalona");String store=f.optString("store","Nieustalony");String pack=f.optString("pack","Nieustalona");String msg="Marka: "+brand+"\nSklep: "+store+"\nOpakowanie: "+pack+ "\nPorcja: "+amountLabel(f)+"\nEnergia: "+Math.round(f.optDouble("g")*f.optDouble("k")/100)+" kcal";double[] m=macros(f);if(m!=null)msg+=String.format(Locale.US,"\nBiałko: %.1f g\nWęglowodany: %.1f g\nTłuszcze: %.1f g",m[0]*f.optDouble("g")/100,m[1]*f.optDouble("g")/100,m[2]*f.optDouble("g")/100);new AlertDialog.Builder(this).setTitle(f.optString("name")).setMessage(msg+"\n\nDane odżywcze sprawdź na etykiecie produktu.").setPositiveButton("Sprawdź w internecie",(dialog,w)->{String q=f.optString("name")+" "+f.optString("store","")+" "+f.optString("brand","");try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.google.com/search?q="+android.net.Uri.encode(q))));}catch(Exception ex){Toast.makeText(this,"Nie można otworzyć przeglądarki",0).show();}}).setNegativeButton("Zamknij",null).setNeutralButton("Zmień ilość",(dialog,w)->editGrams(f)).show();}
 double portionStep(JSONObject f){
  String name=f.optString("name").toLowerCase(Locale.ROOT),unit=f.optString("unit","g");
  if("ml".equals(unit)&&(name.contains("okocim")||name.contains("tyskie")||name.contains("piwo")))return 500;
  if("ml".equals(unit)&&name.equals("black energy classic"))return 250;
  if("g".equals(unit)&&name.contains("grahamka ze słonecznikiem"))return 73;
  if("g".equals(unit)&&name.equals("banan"))return 120;
  if("g".equals(unit)&&name.equals("jabłko"))return 100;
  return 10;
 }
 String pieceCount(double q,double step){return String.format(Locale.US,"%.2f",q/step).replaceAll("0+$","").replaceAll("\\.$","")+" szt.";}
 String amountLabel(JSONObject f){double q=f.optDouble("g"),step=portionStep(f);String quantity=java.math.BigDecimal.valueOf(Double.isFinite(q)?q:0).stripTrailingZeros().toPlainString()+" "+f.optString("unit","g");return step==10?quantity:pieceCount(q,step)+" · "+quantity;}
 void editGrams(JSONObject f){
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(16),dpSport(8),dpSport(16),dpSport(8));
  final String unit=f.optString("unit","g");final double step=portionStep(f);
  final String stepText=String.format(Locale.US,"%.0f",step)+" "+unit;
  EditText e=field(l,"Ilość w "+unit,true);e.setText(String.format(Locale.US,"%s",f.optDouble("g",100)));e.selectAll();
  TextView info=label("",15);l.addView(info);
  LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);l.addView(controls);
  Button minus=new Button(this),plus=new Button(this);
  for(Button v:new Button[]{minus,plus}){v.setAllCaps(false);v.setTextColor(Color.WHITE);v.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff263b30));controls.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
  minus.setText(step==10?"− "+stepText:"− 1 szt.");plus.setText(step==10?"+ "+stepText:"+ 1 szt.");
  Runnable refresh=()->{try{double q=number(e);minus.setEnabled(Double.isFinite(q)&&q>step);plus.setEnabled(Double.isFinite(q)&&q>0&&q+step<=100000);String count=step==10?"":pieceCount(q,step)+" • ";info.setText(count+Math.round(q*f.optDouble("k")/100)+" kcal");}catch(Exception ex){minus.setEnabled(false);plus.setEnabled(false);info.setText("Podaj ilość");}};
  android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable x){}};
  e.addTextChangedListener(watcher);
  minus.setOnClickListener(v->{try{double q=number(e)-step;if(q>0)e.setText(java.math.BigDecimal.valueOf(q).stripTrailingZeros().toPlainString());}catch(Exception ex){}});
  plus.setOnClickListener(v->{try{double q=number(e)+step;if(q<=100000)e.setText(java.math.BigDecimal.valueOf(q).stripTrailingZeros().toPlainString());}catch(Exception ex){}});
  refresh.run();
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(f.optString("name")).setView(l).setPositiveButton("Zapisz",null).setNegativeButton("Anuluj",null).create();
  dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{double grams=number(e);if(!Double.isFinite(grams)||grams<=0||grams>100000)throw new Exception();f.put("g",grams);save();dialog.dismiss();render();}catch(Exception ex){e.setError("Podaj poprawną ilość");}});
 }
 String scanMeal, scanDay;
 @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&prefs!=null)consumeBarcode();}
 boolean barcodeLookupInFlight=false;
 JSONObject barcodeResult=null;
 String barcodeResultMeal,barcodeResultDate,barcodeResultCode,barcodeResultNotice;
 void consumeBarcode(){
  if(isFinishing()||isDestroyed()||!hasWindowFocus()||barcodeLookupInFlight)return;
  if(barcodeResult!=null){showBarcodeResult();return;}
  String code=prefs.getString("pendingBarcode",null);if(code==null)return;
  lookup(prefs.getString("pendingMeal","Obiad"),prefs.getString("pendingDate",day),code);
 }
 void showBarcodeResult(){
  if(barcodeResult==null||isFinishing()||isDestroyed()||!hasWindowFocus())return;
  JSONObject item=barcodeResult;String meal=barcodeResultMeal,date=barcodeResultDate,code=barcodeResultCode,notice=barcodeResultNotice;barcodeResult=null;
  if(code.equals(prefs.getString("pendingBarcode","")))prefs.edit().remove("pendingBarcode").remove("pendingMeal").remove("pendingDate").apply();
  if(!day.equals(date)||!tab.equals("Dieta")){day=date;tab="Dieta";render();}
  if(!notice.isEmpty())Toast.makeText(this,notice,Toast.LENGTH_LONG).show();
  chooseCatalogProduct(meal,item);
 }
 void finishBarcodeLookup(String meal,String date,String code,JSONObject item,String notice){
  runOnUiThread(()->{
   barcodeLookupInFlight=false;
   if(isDestroyed()||isFinishing())return;
   barcodeResult=item;barcodeResultMeal=meal;barcodeResultDate=date;barcodeResultCode=code;barcodeResultNotice=notice;
   showBarcodeResult();
  });
 }

 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("scanMeal",scanMeal);b.putString("scanDay",scanDay);b.putString("day",day);}

 void launchScanner(){final String meal=scanMeal, date=scanDay;try{com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions options=new com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions.Builder().setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13,com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8,com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A,com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E,com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128).enableAutoZoom().build();com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(this,options).startScan().addOnSuccessListener(b->{String code=b.getRawValue();if(code!=null&&meal!=null){prefs.edit().putString("pendingBarcode",code).putString("pendingMeal",meal).putString("pendingDate",date).apply();if(!isDestroyed()&&hasWindowFocus())consumeBarcode();}else Toast.makeText(this,"Nie odczytano kodu produktu",Toast.LENGTH_LONG).show();}).addOnFailureListener(e->Toast.makeText(this,"Skaner Google niedostępny. Spróbuj ponownie lub wpisz kod ręcznie.",Toast.LENGTH_LONG).show());}catch(Exception e){Toast.makeText(this,"Nie można uruchomić skanera Google",Toast.LENGTH_LONG).show();}}
 void add(String meal){new AlertDialog.Builder(this).setTitle("Dodaj produkt").setItems(new String[]{"Skanuj kod kreskowy","Wpisz kod kreskowy","Kawa czarna","Jabłko","Banan","Piwo jasne (orientacyjnie)","Chipsy (orientacyjnie)","Grahamka ze słonecznikiem (73 g)","Kawa z mlekiem","BLACK Energy Classic (250 ml)","Wyszukaj produkt / wpisz ręcznie"},(d,w)->{if(w==0){scanMeal=meal;scanDay=day;launchScanner();}else if(w==1){EditText e=new EditText(this);e.setInputType(2);new AlertDialog.Builder(this).setTitle("Kod kreskowy").setView(e).setPositiveButton("Szukaj",(x,y)->lookup(meal,day,e.getText().toString())).setNegativeButton("Anuluj",null).show();}else if(w==2)product(meal,"Kawa czarna", "ml",250,1,0.1,0,0);else if(w==3)product(meal,"Jabłko","g",100,52,0.3,12,0.2);else if(w==4)product(meal,"Banan","g",120,89,1.1,20,0.3);else if(w==5)product(meal,"Piwo jasne","ml",500,43,0.5,3.6,0);else if(w==6)product(meal,"Chipsy","g",50,530,6,52,33);else if(w==7)product(meal,"Grahamka ze słonecznikiem","g",73,267,9,47,5);else if(w==8)coffeeWithMilk(meal);else if(w==9)chooseCatalogProduct(meal,blackClassic());else searchProducts(meal);}).show();}

 void lookup(String meal,String date,String rawCode){
  final String code=rawCode==null?"":rawCode.trim();
  if(!code.matches("[0-9]{8,14}")){
   prefs.edit().remove("pendingBarcode").remove("pendingMeal").remove("pendingDate").apply();
   new AlertDialog.Builder(this).setTitle("Nieobsługiwany kod produktu").setMessage("Odczytano: "+code+"\nWpisz numer EAN lub wyszukaj produkt po nazwie.").setPositiveButton("Wyszukaj produkt",(d,w)->searchProducts(meal)).setNegativeButton("Zamknij",null).show();return;
  }
  if(barcodeLookupInFlight||barcodeResult!=null){Toast.makeText(this,"Trwa wyszukiwanie poprzedniego produktu",Toast.LENGTH_SHORT).show();return;}
  barcodeLookupInFlight=true;
  prefs.edit().putString("pendingBarcode",code).putString("pendingMeal",meal).putString("pendingDate",date).apply();
  Toast.makeText(this,"Szukam produktu: "+code,Toast.LENGTH_LONG).show();
  new Thread(()->{
   JSONObject cached=null;
   try{cached=findCatalogBarcode(code);}catch(Exception ignored){}
   if(cached==null&&"5900014240117".equals(code)){cached=catalogFood("Okocim Jasne Pełne (wartości orientacyjne)","ml",500,43,0.5,3.6,0);}
   if(cached!=null&&!cached.optString("name").trim().isEmpty()&&cached.optDouble("k",-1)>=0){
    finishBarcodeLookup(meal,date,code,barcodeWithCode(cached,code),"");return;
   }
   LinkedHashSet<String> variants=new LinkedHashSet<>();variants.add(code);
   if(code.length()==12)variants.add("0"+code);
   else if(code.length()==13&&code.startsWith("0"))variants.add(code.substring(1));
   else if(code.length()==14&&code.startsWith("0"))variants.add(code.substring(1));
   boolean networkProblem=false;
   for(String variant:variants){
    try{
     JSONObject response=catalogGetJson("https://world.openfoodfacts.org/api/v2/product/"+variant+".json?fields=product_name,product_name_pl,generic_name,generic_name_pl,brands,nutriments,quantity");
     JSONObject p=response.optJSONObject("product");if(p==null)continue;
     String name=p.optString("product_name_pl","").trim();
     if(name.isEmpty())name=p.optString("product_name","").trim();
     if(name.isEmpty())name=p.optString("generic_name_pl","").trim();
     if(name.isEmpty())name=p.optString("generic_name","").trim();
     if(name.isEmpty()&&cached!=null)name=cached.optString("name");
     String brand=p.optString("brands","").trim(),pack=p.optString("quantity","");
     if(!name.isEmpty()&&!brand.isEmpty()&&!catalogNormalize(name).contains(catalogNormalize(brand)))name+=" — "+brand;
     String unit=pack.toLowerCase(Locale.ROOT).matches(".*\\d\\s*(ml|cl|dl|l)\\b.*")?"ml":"g";
     JSONObject m=p.optJSONObject("nutriments");if(m==null)m=new JSONObject();
     JSONObject item=catalogFood(name,unit,catalogPortion(pack,unit),m.optDouble("energy-kcal_100g",-1),m.optDouble("proteins_100g",-1),m.optDouble("carbohydrates_100g",-1),m.optDouble("fat_100g",-1));
     item.put("barcode",code).put("brand",brand).put("pack",pack).put("source","Open Food Facts");
     finishBarcodeLookup(meal,date,code,item,name.isEmpty()||item.optDouble("k",-1)<0?"Niepełna etykieta — uzupełnij brakujące dane.":"");return;
    }catch(Exception ex){if(!"HTTP 404".equals(ex.getMessage()))networkProblem=true;}
   }
   JSONObject item=cached!=null?cached:catalogFood("","g",100,-1,-1,-1,-1);
   finishBarcodeLookup(meal,date,code,barcodeWithCode(item,code),cached!=null?"Produkt z niepełną etykietą — uzupełnij dane.":networkProblem?"Baza online niedostępna — możesz wpisać dane z etykiety.":"Brak produktu w bazie — dodaj dane z etykiety. Kod zostanie zapamiętany.");
  }).start();
 }
 JSONObject barcodeWithCode(JSONObject item,String code){try{return new JSONObject(item.toString()).put("barcode",code);}catch(Exception e){return item;}}
 String comparableBarcode(String code){return code!=null&&code.matches("[0-9]{8,14}")?code.replaceFirst("^0+(?!$)",""):"";}


 String catalogNormalize(String value){return java.text.Normalizer.normalize(value.toLowerCase(Locale.ROOT).replace('ł','l'),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+","").trim();}
 String catalogKey(JSONObject f){String code=f.optString("barcode");return code.matches("[0-9]{8,14}")?"ean:"+code:catalogNormalize(f.optString("name"))+"|"+f.optString("unit","g")+"|"+catalogNormalize(f.optString("pack")); }
 String catalogSearchText(String value){return catalogNormalize(value).replaceAll("(\\d)\\s*(ml|cl|dl|kg|g|l)\\b","$1 $2").replaceAll("[^\\p{L}\\p{N}]+"," ").trim();}
 String catalogHay(JSONObject item){return catalogSearchText(item.optString("name")+" "+item.optString("brand")+" "+item.optString("aliases")+" "+item.optString("barcode")+" "+item.optString("pack")+" "+item.optDouble("g",100)+" "+item.optString("unit","g"));}
 boolean catalogMatches(String hay,String query){for(String part:query.split("\\s+"))if(!hay.contains(part))return false;return true;}
 double catalogPortion(String pack,String unit){java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(ml|cl|dl|kg|g|l)\\b",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(pack.trim());if(!m.find())return 100;try{double amount=Double.parseDouble(m.group(1).replace(',','.'));String u=m.group(2).toLowerCase(Locale.ROOT);if("ml".equals(unit)){if("l".equals(u))amount*=1000;else if("dl".equals(u))amount*=100;else if("cl".equals(u))amount*=10;else if(!"ml".equals(u))return 100;}else{if("kg".equals(u))amount*=1000;else if(!"g".equals(u))return 100;}return amount>0&&amount<=100000?amount:100;}catch(Exception ex){return 100;}}
 void chooseCatalogProduct(String meal,JSONObject item){product(meal,item.optString("name"),item.optString("unit","g"),item.optDouble("g",100),item.optDouble("k",-1),item.optDouble("p",-1),item.optDouble("c",-1),item.optDouble("f",-1),item);}
 JSONObject findCatalogBarcode(String code){
  String key=comparableBarcode(code);if(key.isEmpty())return null;
  JSONObject partial=null;
  for(JSONObject item:localCatalog().values())if(key.equals(comparableBarcode(item.optString("barcode")))){
   if(item.optDouble("k",-1)>=0)return item;partial=item;
  }
  List<CatalogEntry> loaded=packagedCatalog;
  if(loaded!=null){
   for(CatalogEntry entry:loaded)if(key.equals(comparableBarcode(entry.item.optString("barcode")))){if(entry.item.optDouble("k",-1)>=0)return entry.item;if(partial==null)partial=entry.item;}
   return partial;
  }
  // Scan the bundled data directly: avoid building the entire search index for one barcode.
  for(String asset:new String[]{"off-pl.txt","off-pl-extra.txt"}){
   try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open(asset),java.nio.charset.StandardCharsets.UTF_8))){
    String line;boolean inData=false;
    while((line=reader.readLine())!=null){
     if(line.equals("#data")){inData=true;continue;}
     if(!inData)continue;int separator=line.indexOf('\t');if(separator<0||!key.equals(comparableBarcode(line.substring(0,separator))))continue;
     String[] a=line.split("\\t",-1);if(a.length<10)continue;
     String name=decodeCatalogText(a[1]).trim(),brand=decodeCatalogText(a[2]).trim();if(name.isEmpty())continue;
     String unit=a[5].contains("l")?"ml":"g";double amount=catalogNumber(a[3],100);if(amount<=0)amount=100;
     JSONObject item=catalogFood(name+(brand.isEmpty()||catalogNormalize(name).contains(catalogNormalize(brand))?"":" — "+brand),unit,amount,catalogNumber(a[6],-1),catalogNumber(a[7],-1),catalogNumber(a[8],-1),catalogNumber(a[9],-1));
     item.put("barcode",code).put("brand",brand).put("pack",decodeCatalogText(a[4])).put("source","Open Food Facts / ODbL 1.0");
     if(item.optDouble("k",-1)>=0)return item;if(partial==null)partial=item;
    }
   }catch(Exception ignored){}
  }
  return partial;
 }
 JSONObject catalogFood(String name,String unit,double amount,double kcal,double p,double c,double f){JSONObject item=new JSONObject();try{item.put("name",name).put("unit",unit).put("g",amount).put("k",kcal).put("p",p).put("c",c).put("f",f);}catch(Exception ignored){}return item;}
 void catalogAdd(Map<String,JSONObject> entries,JSONObject f){if(f==null||f.optString("name").trim().isEmpty())return;String key=catalogKey(f);if(!entries.containsKey(key))entries.put(key,f);}
 void rememberCatalogFood(JSONObject f){try{LinkedHashMap<String,JSONObject> entries=new LinkedHashMap<>();catalogAdd(entries,new JSONObject(f.toString()));JSONArray old=new JSONArray(prefs.getString("productCatalog","[]"));for(int i=0;i<old.length()&&entries.size()<5000;i++)catalogAdd(entries,old.optJSONObject(i));prefs.edit().putString("productCatalog",new JSONArray(entries.values()).toString()).apply();}catch(Exception ignored){}}
 void addDawtona(Map<String,JSONObject> entries,String name,String pack,String barcode,String aliases,double kcal,double p,double c,double f){
  JSONObject item=catalogFood(name+" — Dawtona","g",100,kcal,p,c,f);
  try{item.put("brand","Dawtona").put("pack",pack).put("barcode",barcode).put("aliases",aliases).put("source","Dane etykiet ze sklepów; sprawdź opakowanie");}catch(Exception ignored){}
  catalogAdd(entries,item);
 }
 void cacheCatalogResults(Collection<JSONObject> found){
  try{LinkedHashMap<String,JSONObject> entries=new LinkedHashMap<>();JSONArray old=new JSONArray(prefs.getString("productCatalog","[]"));for(int i=0;i<old.length();i++)catalogAdd(entries,old.optJSONObject(i));for(JSONObject item:found)if(entries.size()<5000)catalogAdd(entries,item);prefs.edit().putString("productCatalog",new JSONArray(entries.values()).toString()).apply();}catch(Exception ignored){}
 }
 void addRana(Map<String,JSONObject> entries,String name,String pack,String barcode,String aliases,double kcal,double p,double c,double f,String source){
  JSONObject item=catalogFood(name+" — Giovanni Rana","g",pack.equals("250 g")?250:100,kcal,p,c,f);
  try{item.put("brand","Giovanni Rana").put("pack",pack).put("barcode",barcode).put("aliases",aliases).put("source",source);}catch(Exception ignored){}
  catalogAdd(entries,item);
 }
 void addWiniary(Map<String,JSONObject> entries,String name,String unit,double amount,String pack,String aliases,double kcal,double p,double c,double f,String source){
  JSONObject item=catalogFood(name+" — Winiary",unit,amount,kcal,p,c,f);
  try{item.put("brand","Winiary").put("pack",pack).put("aliases",aliases).put("source",source);}catch(Exception ignored){}
  catalogAdd(entries,item);
 }
 JSONObject blackClassic(){
  JSONObject black=catalogFood("Black Energy Classic","ml",250,42,0,9.9,0);
  try{black.put("brand","Black").put("pack","250 ml").put("barcode","5901861002453").put("aliases","black classic energy drink energetyk napoj energetyzujacy 250 ml 250ml").put("source","Etykieta produktu: Auchan i E.Leclerc");}catch(Exception ignored){}
  return black;
 }
 List<JSONObject> goActiveMeals(){
  ArrayList<JSONObject> items=new ArrayList<>();
  items.add(goActiveFood("Kurczak z ryżem w sosie meksykańskim",420,127,7,19,2.3,"5901002502088","meksykanski ryz kurczak warzywa","https://www.fitatu.com/catalog/pl/kurczak-z-ryzem-w-sosie-meksykanskim--149037663"));
  items.add(goActiveFood("Kurczak z ryżem w sosie curry",420,131,6.9,18,3.3,"5907222798775","curry ryz kurczak warzywa","https://www.fitatu.com/catalog/pl/kurczak-z-ryzem-w-sosie-curry--112439789"));
  items.add(goActiveFood("Kurczak z ryżem po koreańsku",420,119,7,18,1.7,"","koreanski ryz kurczak","https://www.fitatu.com/catalog/pl/kurczak-z-ryzem-po-koreansku--149965077"));
  items.add(goActiveFood("Makaron z kurczakiem w sosie toskańskim",420,133,7,18,3.4,"5901002502095","toskanski penne makaron kurczak","https://www.fitatu.com/catalog/pl/makaron-z-kurczakiem-w-sosie-toskanskim--149069061"));
  items.add(goActiveFood("Kurczak z ryżem w sosie śmietanowo-kokosowym",400,135,8.3,13.5,5.1,"5901398087138","kokosowy smietanowy ryz kurczak","https://goodsframe.com/produkt/go-active-protein-kurczak-z-ryzem-w-sosie-smietanowo-kokosowym-400g/"));
  items.add(goActiveFood("Kurczak z purée marchewkowym",400,88,7.4,4.3,4.3,"","puree marchew marchewkowe kurczak","https://www.fitatu.com/catalog/pl/protein-kurczak-z-puree-marchewkowym-go-active-biedronka--111083072"));
  items.add(goActiveFood("Danie w stylu kuchni indyjskiej",400,140,8.6,10.6,5.8,"","indyjskie indian","https://www.fitatu.com/catalog/pl/go-active-protein-danie-w-stylu-kuchni-indyjskiej--118058841"));
  items.add(goActiveFood("Danie w stylu kuchni kantońskiej",400,128,8.4,10,4.8,"","kantonskie chinskie","https://www.fitatu.com/catalog/pl/danie-w-stylu-kuchnikantonskiej--118026810"));
  items.add(goActiveFood("Zupa w stylu indyjskim z kurczakiem i soczewicą",400,72,4,6,3.2,"5901002502194","zupa indyjska kurczak soczewica","https://goodsframe.com/produkt/go-active-protein-zupa-w-stylu-indyjskim-z-kurczakiem-i-soczewica-400g/"));
  return items;
 }
 JSONObject goActiveFood(String name,int grams,double k,double p,double c,double f,String barcode,String aliases,String source){
  JSONObject item=catalogFood("GO Active Protein — "+name,"g",grams,k,p,c,f);
  try{item.put("brand","GO Active Protein").put("store","Biedronka").put("pack",grams+" g").put("barcode",barcode).put("aliases","goactive go active protein biedronka danie gotowe "+aliases).put("source",source+" — sprawdź etykietę aktualnego opakowania");}catch(Exception ignored){}
  return item;
 }
 void addGoActiveTemplates(JSONArray a){
  for(String meal:new String[]{"Obiad","Kolacja"})for(JSONObject item:goActiveMeals())try{
   JSONObject food=new JSONObject(item.toString()).put("meal",meal).put("done",false);
   a.put(new JSONObject().put("category",meal).put("name",item.optString("name")).put("prep","Biedronka • przechowuj zgodnie z etykietą; podgrzej według instrukcji.").put("work",false).put("foods",new JSONArray().put(food)));
  }catch(Exception ignored){}
 }
 LinkedHashMap<String,JSONObject> localCatalog(){
  LinkedHashMap<String,JSONObject> entries=new LinkedHashMap<>();
  catalogAdd(entries,catalogFood("Grahamka ze słonecznikiem","g",73,267,9,47,5));
  addWiniary(entries,"Majonez Dekoracyjny","g",15,"Słoik 400 ml","majonez majonezy",704,1.5,2.9,76.3,"https://www.winiary.pl/produkty/majonez-dekoracyjny-winiary-400-ml/");
  addWiniary(entries,"Ketchup łagodny","g",15,"Porcja 15 g","keczup lagodny",113,1.5,25,0.5,"https://www.winiary.pl/produkty/ketchup-lagodny-winiary/ — tłuszcz poniżej 0,5 g; zapisano górną granicę");
  addWiniary(entries,"Ketchup pikantny","g",15,"Porcja 15 g","keczup ostry",101,1.4,22,0.5,"https://www.winiary.pl/produkty/ketchup-pikantny-winiary/ — tłuszcz poniżej 0,5 g; zapisano górną granicę");
  addWiniary(entries,"Sos czosnkowy w butelce","ml",15,"Porcja 15 ml","czosnek dip",516,1,8.6,52.6,"https://www.winiary.pl/produkty/sos-czosnkowy-winiary-w-butelce/");
  addWiniary(entries,"Bulion drobiowy w słoiku (po przygotowaniu)","ml",200,"Koncentrat 160 g; wartości rozcieńczonego bulionu","rosol wywar kurczak",6,0.2,0.5,0.3,"https://www.winiary.pl/produkty/bulion-drobiowy-winiary/");
  addWiniary(entries,"Budyń waniliowy z cukrem (po przygotowaniu)","g",140,"Porcja 140 g, mleko 2%","budyn wanilia deser",84,3.1,13.9,1.8,"https://leclerc.com.pl/winiary-budyn-z-cukrem-smak-waniliowy");
  addWiniary(entries,"Barszcz czerwony instant (po przygotowaniu, orientacyjnie)","ml",180,"Porcja 180 ml gotowej zupy","zupa buraki barszcz",22.4,0.2,5.1,0.1,"https://alpha.dine4fit.pl/brand/winiary — dane orientacyjne, sprawdź etykietę");
  addWiniary(entries,"Majonez lekki (orientacyjnie)","g",15,"Porcja 15 g","majonez light",333,1.1,8.4,33.2,"https://alpha.dine4fit.pl/brand/winiary — dane orientacyjne, sprawdź etykietę");

  catalogAdd(entries,catalogFood("Banan","g",120,89,1.1,20,0.3));
  catalogAdd(entries,catalogFood("Jabłko","g",100,52,0.3,12,0.2));
  catalogAdd(entries,catalogFood("Kawa czarna","ml",250,1,0.1,0,0));
   JSONObject coffee=catalogFood("Kawa z mlekiem","ml",250,10.8,0.76,0.96,0.4);
   try{coffee.put("aliases","kawa mleko z mlekiem kawa biała biala").put("coffeeRecipe",true);}catch(Exception ignored){}
   catalogAdd(entries,coffee);
   catalogAdd(entries,catalogFood("Mleko 0,5%","ml",50,39,3.4,4.8,0.5));
   catalogAdd(entries,catalogFood("Mleko 1,5%","ml",50,46,3.4,4.8,1.5));
   catalogAdd(entries,catalogFood("Mleko 2%","ml",50,50,3.4,4.8,2));
   catalogAdd(entries,catalogFood("Mleko 3,2%","ml",50,61,3.3,4.7,3.2));
  catalogAdd(entries,catalogFood("Okocim Jasne Pełne (wartości orientacyjne)","ml",500,43,0.5,3.6,0));
  catalogAdd(entries,catalogFood("Tyskie Gronie – piwo jasne","ml",500,41,0,2.8,0));
  catalogAdd(entries,catalogFood("Tyskie 0,0% – piwo bezalkoholowe","ml",500,23,0,5.5,0));
  catalogAdd(entries,blackClassic());
  for(JSONObject item:goActiveMeals())catalogAdd(entries,item);
  addDawtona(entries,"Ogórki luksusowe konserwowe","900 g / 470 g po odsączeniu","5901713000040","ogorek ogorki marynowane pikle",31,0.9,5.5,0);
  addDawtona(entries,"Ogórki kiszone","900 g / 420 g po odsączeniu","5901713001399","ogorek ogorki kwaszone",12,1,1.4,0);
  addDawtona(entries,"Passata klasyczna","690 g","5901713016270","przecier pomidorowy pomidory",34,1.3,5.5,0.5);
  addDawtona(entries,"Koncentrat pomidorowy","360 g","","przecier koncentrat pomidory",106,4.3,19,0.5);
  addDawtona(entries,"Kukurydza Gold","150 g / 140 g po odsączeniu","5901713003034","kukurydza konserwowa slodka",89,2.4,14,1.9);
  addDawtona(entries,"Groszek zielony","400 g / 240 g po odsączeniu","5901713001665","groszek konserwowy",77,3.9,8,0.6);
  addRana(entries,"Tortellini z szynką parmeńską","250 g","8001665128681","prosciutto di parma szynka tortellini",282,13,40,7,"E.Leclerc – wartości z etykiety");
  addRana(entries,"Tortellini z grzybami","250 g","8001665128698","tortelloni borowiki funghi porcini",269,9.5,33,9.6,"E.Leclerc – wartości z etykiety");
  addRana(entries,"Ravioli z ricottą i szpinakiem","250 g","8001665128674","ricotta spinaci szpinak",239,9.2,26,9.9,"E.Leclerc – wartości z etykiety");
  addRana(entries,"Tortellini z ricottą i szpinakiem","250 g","8001665723916","ricotta spinaci szpinak",262,9.8,38,7.3,"Frisco – archiwalna karta produktu; sprawdź etykietę");
  addRana(entries,"Ravioli cztery sery (orientacyjne)","Sprawdź gramaturę na opakowaniu","","4 formaggi cztery sery serowe",262,8.1,40,6.7,"Dine4Fit – sprawdź etykietę");
  addRana(entries,"Tortellini z mięsem (orientacyjne)","Sprawdź gramaturę na opakowaniu","","carne mieso",303,13,39,9.8,"Dine4Fit – sprawdź etykietę");
  try{JSONArray saved=new JSONArray(prefs.getString("productCatalog","[]"));for(int i=0;i<saved.length();i++)catalogAdd(entries,saved.optJSONObject(i));}catch(Exception ignored){}
  for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){if(!entry.getKey().matches("food\\d{4}-\\d{2}-\\d{2}")||!(entry.getValue() instanceof String))continue;try{JSONArray a=new JSONArray((String)entry.getValue());for(int i=0;i<a.length();i++)catalogAdd(entries,a.optJSONObject(i));}catch(Exception ignored){}}
  return entries;
 }

 static class CatalogEntry{
  final JSONObject item;final String hay;
  CatalogEntry(JSONObject item,String hay){this.item=item;this.hay=hay;}
 }
 volatile List<CatalogEntry> packagedCatalog=null;
 String decodeCatalogText(String raw){
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(raw);
  StringBuffer result=new StringBuffer();
  while(m.find())m.appendReplacement(result,java.util.regex.Matcher.quoteReplacement(String.valueOf((char)Integer.parseInt(m.group(1),16))));
  m.appendTail(result);return result.toString();
 }
 double catalogNumber(String raw,double fallback){try{double n=Double.parseDouble(raw);return Double.isFinite(n)&&n>=0?n:fallback;}catch(Exception e){return fallback;}}
 List<CatalogEntry> loadPackagedCatalog()throws Exception{
  if(packagedCatalog!=null)return packagedCatalog;
  ArrayList<CatalogEntry> entries=new ArrayList<>();HashSet<String> seen=new HashSet<>();
  for(String asset:new String[]{"off-pl.txt","off-pl-extra.txt"}){
  try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open(asset),java.nio.charset.StandardCharsets.UTF_8))){
   String line;boolean inData=false;
   while((line=reader.readLine())!=null){
    if(line.equals("#data")){inData=true;continue;}
    if(!inData||line.startsWith("#")||line.isEmpty())continue;
    String[] a=line.split("\\t",-1);if(a.length<10)continue;
    String code=a[0],name=decodeCatalogText(a[1]).trim(),brand=decodeCatalogText(a[2]).trim(),flags=a[5];
    if(name.isEmpty()||!code.matches("[0-9]{8,14}")||!seen.add(code))continue;
    double k=catalogNumber(a[6],-1),p=catalogNumber(a[7],-1),carb=catalogNumber(a[8],-1),fat=catalogNumber(a[9],-1);
    // Keep incomplete records searchable; the product form requests missing kcal.
    String unit=flags.contains("l")?"ml":"g";double amount=catalogNumber(a[3],100);if(amount<=0)amount=100;
    String fullName=brand.isEmpty()||catalogNormalize(name).contains(catalogNormalize(brand))?name:name+" — "+brand;
    JSONObject item=catalogFood(fullName,unit,amount,k,p,carb,fat);
    item.put("brand",brand).put("barcode",code).put("source",asset.equals("off-pl-extra.txt")?"Open Food Facts / oficjalny eksport, ODbL 1.0":"Open Food Facts / Feed Me, ODbL 1.0; https://www.feed-me-app.com/open-data.html");
    if(!a[4].isEmpty())item.put("pack",decodeCatalogText(a[4]));
    entries.add(new CatalogEntry(item,catalogHay(item)));
   }
  }
  catch(java.io.FileNotFoundException ex){if(asset.equals("off-pl.txt"))throw ex;}
  }
  if(entries.size()<1000)throw new java.io.IOException("Incomplete food catalog: "+entries.size());
  packagedCatalog=Collections.unmodifiableList(entries);return packagedCatalog;
 }

 JSONObject catalogGetJson(String url)throws Exception{
  java.net.HttpURLConnection conn=(java.net.HttpURLConnection)new java.net.URL(url).openConnection();
  conn.setConnectTimeout(12000);conn.setReadTimeout(12000);conn.setRequestProperty("User-Agent","FitPlan/0.63 Android (github.com/tarapaldo/Fit-plan-)");
  try{if(conn.getResponseCode()!=200)throw new java.io.IOException("HTTP "+conn.getResponseCode());
   java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();try(java.io.InputStream in=conn.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>3000000)throw new java.io.IOException("Response too large");}}
   return new JSONObject(out.toString("UTF-8"));
  }finally{conn.disconnect();}
 }
 JSONArray catalogRemoteSearch(String raw,int page)throws Exception{
  String fields="code,product_name,product_name_pl,brands,quantity,nutriments";
  String encoded=java.net.URLEncoder.encode(raw,"UTF-8");
  Exception first=null;JSONArray empty=null;
  try{JSONArray a=catalogGetJson("https://pl.openfoodfacts.org/cgi/search.pl?search_terms="+encoded+"&search_simple=1&action=process&json=1&page_size=75&page="+page+"&fields="+fields).optJSONArray("products");if(a!=null){if(a.length()>0)return a;empty=a;}}catch(Exception e){first=e;}
  try{String plain=raw.replaceAll("[^\\p{L}\\p{N}\\s]"," ").trim();
   JSONArray a=catalogGetJson("https://search.openfoodfacts.org/search?q="+java.net.URLEncoder.encode(plain,"UTF-8")+"&langs=pl,en&page_size=75&page="+page+"&fields="+fields).optJSONArray("hits");
   if(a!=null)return a;
  }catch(Exception e){if(first==null)first=e;}
  if(empty!=null)return empty;throw first!=null?first:new java.io.IOException("No search response");
 }
 long lastCatalogOnline=0;
 void searchProducts(String meal){
  final String selectedDay=day;
  LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(dpSport(14),dpSport(8),dpSport(14),dpSport(8));layout.setBackgroundColor(0xff182126);
  EditText query=field(layout,"Nazwa lub marka, np. grahamka",false);query.setSingleLine(true);query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
  TextView status=compact("Wczytywanie katalogu polskich produktów…",12,0xffbeced3,false);layout.addView(status);
  LinearLayout actions=new LinearLayout(this);layout.addView(actions);
  Button online=new Button(this);online.setText("Szukaj online");online.setAllCaps(false);actions.addView(online,new LinearLayout.LayoutParams(0,-2,1));
  Button manual=new Button(this);manual.setText("Wpisz ręcznie");manual.setAllCaps(false);actions.addView(manual,new LinearLayout.LayoutParams(0,-2,1));
  ScrollView scroll=new ScrollView(this);layout.addView(scroll,new LinearLayout.LayoutParams(-1,dpSport(290)));LinearLayout results=new LinearLayout(this);results.setOrientation(1);scroll.addView(results);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Wyszukaj produkt").setView(layout).setNegativeButton("Anuluj",null).create();
  LinkedHashMap<String,JSONObject> local=localCatalog(), remote=new LinkedHashMap<>();
  final String[] remoteQuery={""};final boolean[] loading={false};final int[] generation={0};
  Runnable display=()->{results.removeAllViews();String q=catalogSearchText(query.getText().toString());LinkedHashMap<String,JSONObject> matches=new LinkedHashMap<>();
   JSONObject black=blackClassic();if(!q.isEmpty()&&catalogMatches(catalogHay(black),q))catalogAdd(matches,black);
   for(JSONObject item:local.values())if(catalogMatches(catalogHay(item),q))catalogAdd(matches,item);
   if(q.equals(remoteQuery[0]))for(JSONObject item:remote.values())catalogAdd(matches,item);
   List<CatalogEntry> bulk=packagedCatalog;if(bulk!=null&&q.length()>=2){for(CatalogEntry entry:bulk){if(catalogMatches(entry.hay,q))catalogAdd(matches,entry.item);if(matches.size()>=250)break;}}
   int count=0;for(JSONObject item:matches.values()){if(count++>=100)break;double k=item.optDouble("k",-1);String brand=item.optString("brand",""),pack=item.optString("pack","");
    String detail=(brand.isEmpty()?"":brand+" • ")+(pack.isEmpty()?"":pack+" • ")+(k>=0?Math.round(k)+" kcal / 100 "+item.optString("unit","g"):"brak danych kcal");
    TextView title=compact(item.optString("name")+"\n"+detail,14,0xffeef3f5,false);title.setPadding(dpSport(10),dpSport(9),dpSport(10),dpSport(9));title.setBackground(sportCard(0xff25353b));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dpSport(5);results.addView(title,lp);
    title.setOnClickListener(v->{if(!day.equals(selectedDay))return;dialog.dismiss();if(item.optBoolean("coffeeRecipe")||"Kawa z mlekiem".equals(item.optString("name"))){coffeeWithMilk(meal);return;}if(item.optDouble("k",-1)<0&&item.optString("barcode").matches("[0-9]{8,14}")){lookup(meal,selectedDay,item.optString("barcode"));return;}double amount=item.optDouble("g",100);product(meal,item.optString("name"),item.optString("unit","g"),amount,item.optDouble("k",-1),item.optDouble("p",-1),item.optDouble("c",-1),item.optDouble("f",-1),item);});}
   if(matches.isEmpty())results.addView(compact(packagedCatalog==null?"Wczytuję katalog produktów…":"Brak w bazie lokalnej. Wybierz Szukaj online lub zeskanuj kod.",13,0xffbeced3,false));if(matches.size()>100)results.addView(compact("Więcej wyników — doprecyzuj nazwę, markę lub pojemność.",12,0xffbeced3,false));
  };
  Runnable request=()->{String raw=query.getText().toString().trim();String q=catalogSearchText(raw);if(q.length()<3){query.setError("Wpisz co najmniej 3 znaki");return;}if(loading[0])return;if(q.equals(remoteQuery[0])&&!remote.isEmpty()){display.run();return;}
   long now=android.os.SystemClock.elapsedRealtime();if(lastCatalogOnline!=0&&now-lastCatalogOnline<7000){status.setText("Odczekaj kilka sekund przed kolejnym wyszukiwaniem online.");return;}lastCatalogOnline=now;loading[0]=true;online.setEnabled(false);status.setText("Szukam w Open Food Facts…");final int token=++generation[0];
   new Thread(()->{try{JSONArray a=catalogRemoteSearch(raw,1);LinkedHashMap<String,JSONObject> found=new LinkedHashMap<>();
    if(a!=null)for(int i=0;i<a.length();i++){JSONObject p=a.optJSONObject(i);if(p==null)continue;String name=p.optString("product_name_pl",p.optString("product_name")).trim();if(name.isEmpty())name=p.optString("product_name").trim();if(name.isEmpty())continue;String brand=p.optString("brands","").trim(),pack=p.optString("quantity","");JSONArray bs=p.optJSONArray("brands");if(bs!=null){ArrayList<String> names=new ArrayList<>();for(int j=0;j<bs.length();j++)names.add(bs.optString(j));brand=android.text.TextUtils.join(", ",names);}String unit=pack.toLowerCase(Locale.ROOT).matches(".*\\d\\s*(ml|cl|dl|l)\\b.*")?"ml":"g";JSONObject m=p.optJSONObject("nutriments");if(m==null)m=new JSONObject();
     JSONObject item=catalogFood(name+(brand.isEmpty()||catalogNormalize(name).contains(catalogNormalize(brand))?"":" — "+brand),unit,catalogPortion(pack,unit),m.optDouble("energy-kcal_100g",-1),m.optDouble("proteins_100g",-1),m.optDouble("carbohydrates_100g",-1),m.optDouble("fat_100g",-1));item.put("brand",brand).put("pack",pack).put("source","Open Food Facts").put("barcode",p.optString("code"));catalogAdd(found,item);}
    runOnUiThread(()->{if(!dialog.isShowing()||token!=generation[0])return;loading[0]=false;online.setEnabled(true);remote.clear();remote.putAll(found);cacheCatalogResults(found.values());for(JSONObject item:found.values())catalogAdd(local,item);remoteQuery[0]=q;status.setText("Open Food Facts: "+found.size()+" wyników dla „"+raw+"”");display.run();});
   }catch(Exception ex){runOnUiThread(()->{if(!dialog.isShowing()||token!=generation[0])return;loading[0]=false;online.setEnabled(true);status.setText("Wyszukiwanie online niedostępne. Spróbuj ponownie lub wpisz ręcznie.");});}}).start();
  };
  query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void onTextChanged(CharSequence s,int a,int b,int c){display.run();}public void afterTextChanged(android.text.Editable e){}});
  query.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){request.run();return true;}return false;});
  online.setOnClickListener(v->request.run());manual.setOnClickListener(v->{String raw=query.getText().toString().trim();dialog.dismiss();if(day.equals(selectedDay)){String q=catalogNormalize(raw);if(q.contains("kaw")&&q.contains("mlek"))coffeeWithMilk(meal);else product(meal,raw,"g",100,-1,-1,-1,-1);}});
  dialog.show();display.run();
  if(packagedCatalog!=null){status.setText("Katalog: "+packagedCatalog.size()+" produktów • Open Food Facts / Feed Me (ODbL)");}
  else new Thread(()->{try{List<CatalogEntry> loaded=loadPackagedCatalog();runOnUiThread(()->{if(dialog.isShowing()){status.setText("Katalog: "+loaded.size()+" produktów • Open Food Facts / Feed Me (ODbL)");display.run();}});}catch(Exception ex){runOnUiThread(()->{if(dialog.isShowing())status.setText("Katalog niedostępny. Możesz wyszukiwać online.");});}}).start();
  query.requestFocus();if(dialog.getWindow()!=null)dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE|android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
 }

 void coffeeWithMilk(String meal){
  final String selectedDay=day;
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dpSport(16),dpSport(8),dpSport(16),dpSport(8));
  EditText coffee=field(l,"Ilość czarnej kawy (ml)",true),milk=field(l,"Ilość mleka (ml)",true);
  coffee.setText("200");milk.setText("50");
  l.addView(label("Rodzaj mleka",15));
  Spinner type=new Spinner(this);String[] names={"0,5%","1,5%","2%","3,2%"};
  type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));type.setSelection(2);l.addView(type);
  double[][] nutrition={{39,3.4,4.8,0.5},{46,3.4,4.8,1.5},{50,3.4,4.8,2},{61,3.3,4.7,3.2}};
  TextView preview=label("",16);l.addView(preview);l.addView(label("Wartości orientacyjne, bez cukru. Cukier dodaj osobno.",12));
  ScrollView sc=new ScrollView(this);sc.addView(l);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Kawa z mlekiem").setView(sc).setPositiveButton("Dodaj",null).setNegativeButton("Anuluj",null).create();
  Runnable refresh=()->{try{double a=number(coffee),b=number(milk);if(!Double.isFinite(a)||!Double.isFinite(b)||a<0||b<=0||a+b>100000)throw new Exception();double[] m=nutrition[type.getSelectedItemPosition()];preview.setText(String.format(Locale.getDefault(),"%.0f ml • %.1f kcal\nBiałko: %.1f g • Węglowodany: %.1f g • Tłuszcz: %.1f g",a+b,(a+b*m[0])/100,(a*0.1+b*m[1])/100,b*m[2]/100,b*m[3]/100));if(dialog.isShowing())dialog.getButton(-1).setEnabled(true);}catch(Exception ex){preview.setText("Podaj poprawną ilość kawy i mleka.");if(dialog.isShowing())dialog.getButton(-1).setEnabled(false);}};
  android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable e){}};
  coffee.addTextChangedListener(watcher);milk.addTextChangedListener(watcher);
  type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){refresh.run();}public void onNothingSelected(android.widget.AdapterView<?> parent){}});
  dialog.show();refresh.run();
  dialog.getButton(-1).setOnClickListener(v->{try{if(!day.equals(selectedDay)){dialog.dismiss();return;}double a=number(coffee),b=number(milk),total=a+b;if(!Double.isFinite(a)||!Double.isFinite(b)||a<0||b<=0||total>100000)throw new Exception();int i=type.getSelectedItemPosition();double[] m=nutrition[i];
   JSONObject f=catalogFood("Kawa z mlekiem "+names[i],"ml",total,(a+b*m[0])/total,(a*0.1+b*m[1])/total,b*m[2]/total,b*m[3]/total);
   f.put("meal",meal).put("done",false).put("source","Wartości orientacyjne; bez cukru");foods.put(f);save();dialog.dismiss();render();
  }catch(Exception ex){Toast.makeText(this,"Sprawdź ilość kawy i mleka",0).show();}});
 }
 void product(String meal,String name,String unit,double amount,double kcal,double protein,double carbs,double fat){product(meal,name,unit,amount,kcal,protein,carbs,fat,null);}
 void product(String meal,String name,String unit,double amount,double kcal,double protein,double carbs,double fat,JSONObject template){LinearLayout l=new LinearLayout(this);l.setOrientation(1);ScrollView sc=new ScrollView(this);sc.addView(l);EditText n=field(l,"Nazwa i marka",false);n.setText(name);Spinner u=new Spinner(this);u.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"g","ml"}));u.setSelection(unit.equals("ml")?1:0);l.addView(u);EditText g=field(l,"Ilość",true),k=field(l,"kcal / 100 jednostek",true),pr=field(l,"Białko / 100 jednostek",true),ca=field(l,"Węglowodany / 100 jednostek",true),fa=field(l,"Tłuszcze / 100 jednostek",true);g.setText(""+amount);if(kcal>=0)k.setText(""+kcal);if(protein>=0)pr.setText(""+protein);if(carbs>=0)ca.setText(""+carbs);if(fat>=0)fa.setText(""+fat);TextView preview=label("",16);l.addView(preview);Runnable refresh=()->{try{preview.setText(String.format(Locale.US,"Porcja: %.1f kcal",number(g)*number(k)/100));}catch(Exception ex){preview.setText("Podaj ilość i kcal");}};android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable e){}};g.addTextChangedListener(watcher);k.addTextChangedListener(watcher);refresh.run();AlertDialog dialog=new AlertDialog.Builder(this).setTitle(template!=null&&!template.optString("barcode").isEmpty()?meal+" • EAN "+template.optString("barcode"):meal).setView(sc).setPositiveButton("Dodaj",null).setNegativeButton("Anuluj",null).create();dialog.show();dialog.getButton(-1).setOnClickListener(v->{try{double q=number(g),energy=number(k);if(!Double.isFinite(q)||!Double.isFinite(energy)||q<=0||energy<0||n.length()==0)throw new Exception();JSONObject f=new JSONObject();f.put("name",n.getText().toString());f.put("g",q);f.put("unit",u.getSelectedItem().toString());f.put("k",energy);if(pr.length()>0&&ca.length()>0&&fa.length()>0){f.put("p",number(pr));f.put("c",number(ca));f.put("f",number(fa));}if("Grahamka ze słonecznikiem".equals(f.optString("name"))){f.put("brand","Produkt luzem / bez stałej marki");f.put("store","Biedronka lub Kaufland – dostępność do sprawdzenia");f.put("pack","73 g / szt.");}if(template!=null)for(String key:new String[]{"brand","pack","store","source","barcode"})if(template.has(key)&&!template.optString(key).isEmpty())f.put(key,template.opt(key));f.put("meal",meal);f.put("done",false);foods.put(f);save();rememberCatalogFood(f);dialog.dismiss();render();}catch(Exception ex){Toast.makeText(this,"Sprawdź dane produktu",0).show();}});}
 void shopping(){smartShopping.render(body,0);}
 void saveShopping(JSONArray items){prefs.edit().putString("shopping",items.toString()).apply();render();}
  double latestWeight(){String newest="";double kg=Double.NaN;for(Map.Entry<String,?> entry:prefs.getAll().entrySet()){String key=entry.getKey();if(!key.matches("weight\\d{4}-\\d{2}-\\d{2}"))continue;try{double w=Double.parseDouble(entry.getValue().toString().replace(',','.'));if(Double.isFinite(w)&&w>0&&key.compareTo(newest)>0){newest=key;kg=w;}}catch(Exception ignored){}}return kg;}
 double heightCm(){return prefs.getFloat("profileHeightCm",183f);}
 String bmiSummary(){double kg=latestWeight(),h=heightCm()/100.0;boolean estimated=Double.isNaN(kg);if(estimated)kg=130.0;return String.format(new Locale("pl","PL"),"%s%.1f kg • BMI %.1f",estimated?"ok. ":"",kg,kg/(h*h));}
 void weight(){scale.panel();button(body,"Obwody, cel i zdjęcia postępów",()->new ProgressLog(this).measure());body.addView(label("Pomiar masy ciała",23));TextView bmi=compact(bmiSummary(),20,0xffadff58,true);bmi.setBackground(sportGradient(0xff263c29,0xff121c19,0xff76ba36));body.addView(bmi);body.addView(compact("Wzrost: "+Math.round(heightCm())+" cm • "+(Double.isNaN(latestWeight())?"Wartość początkowa, wpisz aktualną wagę":"BMI z ostatniego zapisanego pomiaru"),12,0xffbeced3,false));TextView heightAction=compact("Zmień wzrost",13,0xff9aff37,true);body.addView(heightAction);heightAction.setOnClickListener(v->{LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText input=field(l,"Wzrost w cm",true);input.setText(String.valueOf(Math.round(heightCm())));new AlertDialog.Builder(this).setTitle("Wzrost").setView(l).setPositiveButton("Zapisz",(d,w)->{try{double n=number(input);if(n>=100&&n<=250){prefs.edit().putFloat("profileHeightCm",(float)n).apply();render();}}catch(Exception ignored){}}).setNegativeButton("Anuluj",null).show();});EditText e=field(body,"Waga w kg",true);e.setText(prefs.getString("weight"+day,""));scale.manual=e;scale.initial=e.getText().toString();button(body,"Zapisz pomiar",()->{try{double n=number(e);if(n>0){prefs.edit().putString("weight"+day,""+n).remove("week:scaleTime:"+day).apply();render();}}catch(Exception ex){}});TreeMap<String,String> m=new TreeMap<>(Collections.reverseOrder());for(Map.Entry<String,?> a:prefs.getAll().entrySet())if(a.getKey().startsWith("weight"))m.put(a.getKey().substring(6),a.getValue().toString());for(Map.Entry<String,String> a:m.entrySet())body.addView(label(a.getKey()+" • "+a.getValue()+" kg"+(prefs.contains("week:scaleTime:"+a.getKey())?" • Garmin":" • ręcznie"),18));}
 void training(){workCalendar.panel(body,true);fitness.workoutPanel(body);new ExerciseLibrary(this).render(body);body.addView(label("Notatki i zmiana",19));Spinner shift=new Spinner(this);String[] shifts={"Wolne","6–18","18–6"};shift.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,shifts));shift.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffb6c4ca));shift.setMinimumHeight(dpSport(48));shift.setSelection(prefs.getInt("shift"+day,0));body.addView(shift);EditText e=field(body,"Trening / czas / notatki",false);e.setText(prefs.getString("training"+day,""));button(body,"Zapisz",()->{prefs.edit().putInt("shift"+day,shift.getSelectedItemPosition()).putString("training"+day,e.getText().toString()).apply();Toast.makeText(this,"Zapisano",0).show();});}

 String balanceText(double n){return (n>0?"deficyt ":n<0?"nadwyżka ":"równowaga ")+Math.round(Math.abs(n))+" kcal";}
 void attachGarminCard(){LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(0,dpSport(4),0,dpSport(4));panel.addView(garminText);body.addView(panel);}
 View energyTile(String name,Double value,double max,int color,String caption){
 LinearLayout tile=new LinearLayout(this);tile.setOrientation(0);tile.setGravity(Gravity.CENTER_VERTICAL);boolean green=color==0xff8cff22;
 tile.setBackground(sportGradient(green?0xff2c4b1b:0xff53351b,0xff10181b,color));
 tile.setPadding(dpSport(5),dpSport(4),dpSport(5),dpSport(4));
 tile.addView(new SportRing(name,value,max,color),new LinearLayout.LayoutParams(dpSport(58),dpSport(58)));
 LinearLayout numbers=new LinearLayout(this);numbers.setOrientation(1);numbers.setGravity(Gravity.CENTER_VERTICAL);numbers.setPadding(dpSport(3),0,0,0);
 tile.addView(numbers,new LinearLayout.LayoutParams(0,-1,1));
 TextView heading=compact(name,13,0xfff2f6f7,true);heading.setPadding(0,0,0,0);numbers.addView(heading);
 String amount=value==null?"— kcal":String.format(new Locale("pl","PL"),"%,.0f kcal",value);
 TextView calories=compact(amount,22,0xfff6f9fa,true);calories.setPadding(0,0,0,0);calories.setSingleLine(true);calories.setAutoSizeTextTypeUniformWithConfiguration(13,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);numbers.addView(calories,new LinearLayout.LayoutParams(-1,dpSport(28)));
 TextView sub=compact(caption,10,0xffd9e3e3,false);sub.setPadding(0,0,0,0);sub.setMaxLines(2);numbers.addView(sub);
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dpSport(84),1);lp.setMargins(dpSport(2),0,dpSport(2),0);tile.setLayoutParams(lp);return tile;
 }
 void metric(LinearLayout row,String symbol,String name,String value,int color){if(row.getChildCount()>0){View divider=new View(this);divider.setBackgroundColor(0xff63747a);LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(dpSport(1),dpSport(34));line.gravity=Gravity.CENTER_VERTICAL;line.setMargins(dpSport(5),0,dpSport(5),0);row.addView(divider,line);}LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setGravity(Gravity.CENTER);TextView l=compact(symbol+" "+name,11,color,true);l.setGravity(Gravity.CENTER);col.addView(l);TextView v=compact(value,14,0xfff1f5f7,true);v.setGravity(Gravity.CENTER);col.addView(v);row.addView(col,new LinearLayout.LayoutParams(0,-2,1));}
  int dpSport(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable sportCard(int color){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dpSport(14));return d;}
 class SportRing extends View {
 final String name;final Double value;final double max;final int color;final android.graphics.Paint p=new android.graphics.Paint(3);
 SportRing(String n,Double v,double m,int c){super(MainActivity.this);name=n;value=v;max=m;color=c;setContentDescription(n+": "+(v==null?"brak danych":Math.round(v)+" kcal"));}
 protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-dpSport(5);if(r<=0)return;p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(dpSport(5));p.setStrokeCap(android.graphics.Paint.Cap.ROUND);p.setColor(0xff45514a);canvas.drawCircle(x,y,r,p);p.setColor(color);if(value!=null)canvas.drawArc(x-r,y-r,x+r,y+r,-90,(float)(360*Math.max(0,Math.min(1,value/Math.max(1,max)))),false,p);
 canvas.save();canvas.translate(x,y);canvas.scale(dpSport(1),dpSport(1));p.setStrokeWidth(2.2f);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
 if(name.equals("Zjedzone")){p.setStyle(android.graphics.Paint.Style.STROKE);canvas.drawLine(-6,-9,-6,9,p);canvas.drawLine(-10,-9,-10,-3,p);canvas.drawLine(-2,-9,-2,-3,p);android.graphics.Path fork=new android.graphics.Path();fork.moveTo(-10,-3);fork.quadTo(-6,2,-2,-3);canvas.drawPath(fork,p);android.graphics.Path knife=new android.graphics.Path();knife.moveTo(6,9);knife.lineTo(6,-10);knife.quadTo(1,-5,2,1);knife.lineTo(6,1);canvas.drawPath(knife,p);}
 else{p.setStyle(android.graphics.Paint.Style.FILL);android.graphics.Path flame=new android.graphics.Path();flame.moveTo(0,-12);flame.cubicTo(12,-2,13,5,7,10);flame.cubicTo(2,15,-9,12,-11,5);flame.cubicTo(-13,-1,-6,-5,-5,-9);flame.cubicTo(-3,-5,-2,-3,0,-12);flame.close();canvas.drawPath(flame,p);p.setColor(0xff19201c);android.graphics.Path inner=new android.graphics.Path();inner.moveTo(0,1);inner.cubicTo(6,6,5,10,0,11);inner.cubicTo(-6,10,-4,5,0,1);inner.close();canvas.drawPath(inner,p);}
 canvas.restore();
 }
 }
 void energyBar(LinearLayout panel,String name,double value,double max,int color,String amount){TextView t=label(name+"   "+amount,16);panel.addView(t);ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgress((int)Math.max(0,Math.min(1000,1000*value/Math.max(1,max))));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffdce5df));panel.addView(bar,new LinearLayout.LayoutParams(-1,(int)(14*getResources().getDisplayMetrics().density)));}
 void burnBar(LinearLayout panel,double total,Double active){if(active==null||total<=0){panel.addView(label("Brak podziału na aktywne i spoczynkowe",13));return;}double rest=total-active;LinearLayout strip=new LinearLayout(this);strip.setOrientation(0);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xffdce5df);bg.setCornerRadius(18);strip.setBackground(bg);strip.setClipToOutline(true);if(rest>0){View v=new View(this);v.setBackgroundColor(0xff5577bd);strip.addView(v,new LinearLayout.LayoutParams(0,-1,(float)rest));}if(active>0){View v=new View(this);v.setBackgroundColor(0xffed8a32);strip.addView(v,new LinearLayout.LayoutParams(0,-1,active.floatValue()));}panel.addView(strip,new LinearLayout.LayoutParams(-1,(int)(24*getResources().getDisplayMetrics().density)));TextView resting=label("● Spoczynkowe (w tym sen): "+Math.round(rest)+" kcal",14);resting.setTextColor(0xff9abaff);panel.addView(resting);TextView moving=label("● Aktywność i treningi: "+Math.round(active)+" kcal",14);moving.setTextColor(0xffffad55);panel.addView(moving);}
 void balanceBar(LinearLayout panel,String name,double total,double intake){double diff=total-intake;int color=diff>0?0xff27834e:diff<0?0xffc53939:0xffd68a20;energyBar(panel,name,Math.abs(diff),Math.max(total,intake),color,balanceText(diff));}
 TextView garminText;
 int garminGeneration=0;
 static final String[] HEALTH_PERMISSIONS={"android.permission.health.READ_ACTIVE_CALORIES_BURNED","android.permission.health.READ_TOTAL_CALORIES_BURNED","android.permission.health.READ_STEPS","android.permission.health.READ_DISTANCE","android.permission.health.READ_SLEEP",GarminWeight.READ};
 private final android.os.Handler garminTimer=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable garminTick=new Runnable(){public void run(){autoPlan.ensure(false);if(scale.granted())scale.refresh();if(garminText!=null&&garminText.isAttachedToWindow())refreshGarmin();garminTimer.postDelayed(this,60000);}};
 final Runnable garminRetry=()->{if(garminText!=null&&garminText.isAttachedToWindow())refreshGarmin();};
 @Override public void onResume(){super.onResume();workCalendar.resume();autoPlan.ensure(!autoPlan.busy);scale.refresh();garminTimer.removeCallbacks(garminTick);garminTimer.removeCallbacks(garminRetry);if(garminText!=null)refreshGarmin();garminTimer.postDelayed(garminRetry,5000);garminTimer.postDelayed(garminRetry,20000);garminTimer.postDelayed(garminTick,60000);}
 @Override public void onPause(){scale.generation++;workCalendar.pause();garminTimer.removeCallbacks(garminTick);garminTimer.removeCallbacks(garminRetry);flushBackup();super.onPause();}
 void openGarminConnect(){try{Intent intent=getPackageManager().getLaunchIntentForPackage("com.garmin.android.apps.connectmobile");if(intent!=null)startActivity(intent);else Toast.makeText(this,"Otwórz Garmin Connect ręcznie",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(this,"Otwórz Garmin Connect ręcznie",Toast.LENGTH_LONG).show();}}
 void garminSummary(double eaten){garminText=compact("Garmin • oczekiwanie na dane",11,0xffb3c5ca,false);attachGarminCard();refreshGarmin();}
 void garminPanel(){body.addView(label("Aktywność Garmin • "+day,22));garminText=label("Oczekiwanie na dane",18);attachGarminCard();scale.panel();new ProgressLog(this).recovery(body);button(body,"Połącz Health Connect",()->{if(Build.VERSION.SDK_INT>=34)requestPermissions(HEALTH_PERMISSIONS,901);else Toast.makeText(this,"Wymagany Android 14 lub nowszy",0).show();});button(body,"Odśwież dane Health Connect",()->refreshGarmin());button(body,"Otwórz Garmin Connect i zsynchronizuj zegarek",()->openGarminConnect());button(body,"Ustawienia Health Connect",()->{try{startActivity(new Intent("android.health.connect.action.HEALTH_CONNECT_SETTINGS"));}catch(Exception e){Toast.makeText(this,"Otwórz Health Connect w ustawieniach telefonu",0).show();}});body.addView(label("FitPlan odczytuje dane Garmin z Health Connect co minutę, gdy aplikacja jest otwarta. Garmin Connect musi najpierw zsynchronizować zegarek i przekazać dane. FitPlan nie może wymusić przesłania danych przez Garmin.",14));refreshGarmin();}
 @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] results){super.onRequestPermissionsResult(requestCode,permissions,results);if(requestCode==GarminWeight.REQUEST)scale.refresh();else if(requestCode==901){scale.refresh();refreshGarmin();}else if(requestCode==WorkCalendar.REQUEST)workCalendar.permissionResult();}
 void refreshGarmin(){final TextView view=garminText; if(view==null||!view.isAttachedToWindow()) { if(view!=null)view.post(()->{if(view==garminText&&view.isAttachedToWindow())refreshGarmin();});return;} final int generation=++garminGeneration;if(Build.VERSION.SDK_INT<34){view.setText("Garmin: wymagany Android 14+");return;}try{readGarmin(view,generation);}catch(Exception e){view.setText("Garmin: nie można odczytać danych. Sprawdź uprawnienia.");}}
 @android.annotation.TargetApi(34)
 void readGarmin(TextView view,int generation){
 android.health.connect.HealthConnectManager manager=getSystemService(android.health.connect.HealthConnectManager.class);
 if(manager==null){view.setText("Health Connect niedostępny");return;}
 java.time.LocalDate date=java.time.LocalDate.parse(day);java.time.ZoneId zone=java.time.ZoneId.systemDefault();
 android.health.connect.TimeInstantRangeFilter range=new android.health.connect.TimeInstantRangeFilter.Builder().setStartTime(date.atStartOfDay(zone).toInstant()).setEndTime(date.plusDays(1).atStartOfDay(zone).toInstant()).build();
 android.health.connect.datatypes.DataOrigin origin=new android.health.connect.datatypes.DataOrigin.Builder().setPackageName("com.garmin.android.apps.connectmobile").build();
 final String[] values={"—","—","—","—","—"};final Double[] energy={null,null};final String[] recordStatus={"sprawdzam zapis kalorii…"};double consumed=0;for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null&&f.optBoolean("done"))consumed+=f.optDouble("g")*f.optDouble("k")/100;}final double eaten=consumed;
 double planSum=0;for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f!=null)planSum+=f.optDouble("g")*f.optDouble("k")/100;}final double planned=planSum;final int dailyGoal=goal;
 Runnable display=()->{if(generation!=garminGeneration||view!=garminText)return;fitness.steps(day,values[2]);LinearLayout panel=(LinearLayout)view.getParent();if(panel==null)return;while(panel.getChildCount()>1)panel.removeViewAt(1);view.setText("Garmin • "+recordStatus[0]+"\nOdczyt FitPlan: "+new SimpleDateFormat("HH:mm:ss",Locale.US).format(new Date())+(energy[1]==null&&!"—".equals(values[1])?" • "+values[1]:""));view.setOnClickListener(v->{tab="Garmin";render();});LinearLayout rings=new LinearLayout(this);rings.addView(energyTile("Zjedzone",eaten,dailyGoal,0xff8cff22,Math.round(100*eaten/Math.max(1,dailyGoal))+"% celu ("+dailyGoal+" kcal)"));rings.addView(energyTile("Spalone",energy[1],energy[1]==null?dailyGoal:Math.max(dailyGoal,energy[1]),0xffff9623,"Aktywność + spoczynkowe"));panel.addView(rings);LinearLayout stats=new LinearLayout(this);stats.setPadding(dpSport(6),dpSport(9),dpSport(6),dpSport(9));stats.setGravity(Gravity.CENTER_VERTICAL);stats.setBackground(sportGradient(0xff263b43,0xff111b21,0xff53636a));metric(stats,"👟","Kroki",values[2],0xff9aff37);metric(stats,"⌖","Dystans",values[3],0xffbe83ff);metric(stats,"🔥","Aktywne",energy[0]==null?"—":Math.round(energy[0])+" kcal",0xffffa032);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dpSport(7);panel.addView(stats,sp);panel.addView(compact("Sen w tej dobie • "+values[4],13,0xffd0dedb,false));if(energy[1]!=null&&tab.equals("Garmin")){double total=energy[1];double active=energy[0]==null?0:Math.min(total,Math.max(0,energy[0]));burnBar(panel,total,energy[0]==null?null:active);balanceBar(panel,"Obecny bilans",total,eaten);}};

 display.run();
 garminAggregate(manager,range,origin,android.health.connect.datatypes.ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL,0,values,energy,display);
 garminAggregate(manager,range,origin,android.health.connect.datatypes.TotalCaloriesBurnedRecord.ENERGY_TOTAL,1,values,energy,display);
 garminAggregate(manager,range,origin,android.health.connect.datatypes.StepsRecord.STEPS_COUNT_TOTAL,2,values,energy,display);
 garminAggregate(manager,range,origin,android.health.connect.datatypes.DistanceRecord.DISTANCE_TOTAL,3,values,energy,display);
 garminAggregate(manager,range,origin,android.health.connect.datatypes.SleepSessionRecord.SLEEP_DURATION_TOTAL,4,values,energy,display);
 garminRecordStatus(manager,range,origin,date,zone,recordStatus,display);
 }
 @android.annotation.TargetApi(34)
 void garminRecordStatus(android.health.connect.HealthConnectManager manager,android.health.connect.TimeInstantRangeFilter range,android.health.connect.datatypes.DataOrigin origin,java.time.LocalDate date,java.time.ZoneId zone,String[] status,Runnable display){
  if(checkSelfPermission(HEALTH_PERMISSIONS[1])!=android.content.pm.PackageManager.PERMISSION_GRANTED){status[0]="brak zgody na kalorie całkowite";display.run();return;}
  try{
   android.health.connect.ReadRecordsRequestUsingFilters<android.health.connect.datatypes.TotalCaloriesBurnedRecord> request=new android.health.connect.ReadRecordsRequestUsingFilters.Builder<>(android.health.connect.datatypes.TotalCaloriesBurnedRecord.class).setTimeRangeFilter(range).addDataOrigins(origin).setAscending(false).setPageSize(50).build();
   manager.readRecords(request,getMainExecutor(),new android.os.OutcomeReceiver<android.health.connect.ReadRecordsResponse<android.health.connect.datatypes.TotalCaloriesBurnedRecord>,android.health.connect.HealthConnectException>(){
    public void onResult(android.health.connect.ReadRecordsResponse<android.health.connect.datatypes.TotalCaloriesBurnedRecord> response){
     java.time.Instant latest=null,modified=null;for(android.health.connect.datatypes.TotalCaloriesBurnedRecord r:response.getRecords()){if(latest==null||r.getEndTime().isAfter(latest))latest=r.getEndTime();java.time.Instant m=r.getMetadata().getLastModifiedTime();if(modified==null||m.isAfter(modified))modified=m;}
     java.time.format.DateTimeFormatter format=java.time.format.DateTimeFormatter.ofPattern("HH:mm");
     if(latest==null){status[0]="brak zapisów kalorii całkowitych Garmin";}
     else{status[0]="Dane kalorii do "+latest.atZone(zone).format(format);if(modified!=null&&!modified.equals(java.time.Instant.EPOCH))status[0]+=" • zapis "+modified.atZone(zone).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM HH:mm"));if(date.equals(java.time.LocalDate.now(zone))&&java.time.Duration.between(latest,java.time.Instant.now()).toMinutes()>15)status[0]+=" • możliwe opóźnienie";}
     display.run();
    }
    public void onError(android.health.connect.HealthConnectException e){status[0]="nie udało się sprawdzić czasu zapisu";display.run();}
   });
  }catch(Exception e){status[0]="czas zapisu niedostępny";display.run();}
 }
 @android.annotation.TargetApi(34)
 <T> void garminAggregate(android.health.connect.HealthConnectManager manager,android.health.connect.TimeInstantRangeFilter range,android.health.connect.datatypes.DataOrigin origin,android.health.connect.datatypes.AggregationType<T> type,int index,String[] values,Double[] energy,Runnable display){
 if(checkSelfPermission(HEALTH_PERMISSIONS[index])!=android.content.pm.PackageManager.PERMISSION_GRANTED){values[index]="brak zgody";display.run();return;}
 try{android.health.connect.AggregateRecordsRequest<T> request=new android.health.connect.AggregateRecordsRequest.Builder<T>(range).addAggregationType(type).addDataOriginsFilter(origin).build();
 manager.aggregate(request,getMainExecutor(),new android.os.OutcomeReceiver<android.health.connect.AggregateRecordsResponse<T>,android.health.connect.HealthConnectException>(){public void onResult(android.health.connect.AggregateRecordsResponse<T> response){T result=response.get(type);if(result instanceof android.health.connect.datatypes.units.Energy){double kcal=((android.health.connect.datatypes.units.Energy)result).getInCalories()/1000;energy[index]=kcal;values[index]=Math.round(kcal)+" kcal";}else if(result instanceof android.health.connect.datatypes.units.Length){values[index]=String.format(Locale.US,"%.2f km",((android.health.connect.datatypes.units.Length)result).getInMeters()/1000);}else if(index==4&&result instanceof Long){long minutes=((Long)result)/60000L;values[index]=(minutes/60)+" h "+(minutes%60)+" min";}else if(result!=null)values[index]=result.toString();else values[index]="brak danych";display.run();}public void onError(android.health.connect.HealthConnectException e){values[index]="brak dostępu lub danych";display.run();}});}catch(Exception e){values[index]="błąd odczytu";display.run();}
 }
}
