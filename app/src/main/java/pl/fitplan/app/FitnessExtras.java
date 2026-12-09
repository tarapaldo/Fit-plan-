package pl.fitplan.app;

import android.app.*;
import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

final class FitnessExtras {
 final MainActivity a;
 final HashMap<String,Long> stepCache=new HashMap<>();
 final int green=0xffa3e86b,muted=0xffb7c8ce;
 Rings rings;
 String ringDay="";
 FitnessExtras(MainActivity a){this.a=a;}
 int goal(String key,int fallback){try{return Math.max(1,a.prefs.getInt(key,fallback));}catch(Exception e){return fallback;}}
 int water(String day){return Math.max(0,a.prefs.getInt("fitWater:"+day,0));}
 void steps(String day,String value){
 try{stepCache.put(day,Long.parseLong(value));}catch(Exception e){stepCache.remove(day);}
 if(rings!=null&&day.equals(ringDay)&&rings.isAttachedToWindow()){rings.steps=stepCache.get(day);rings.invalidate();}
 }
 void goals(LinearLayout body,double kcal){
 final String day=a.day;
 double protein=0;boolean incomplete=false;
 for(int i=0;i<a.foods.length();i++){JSONObject f=a.foods.optJSONObject(i);if(f==null||!f.optBoolean("done"))continue;double[] mac=a.macros(f);if(mac==null||!Double.isFinite(mac[0])||mac[0]<0){incomplete=true;continue;}protein+=f.optDouble("g",0)*mac[0]/100;}
 LinearLayout panel=new LinearLayout(a);panel.setOrientation(1);panel.setPadding(a.dpSport(8),a.dpSport(7),a.dpSport(8),a.dpSport(7));panel.setBackground(a.sportCard(0xff1a282b));body.addView(panel);
 LinearLayout top=new LinearLayout(a);top.setGravity(Gravity.CENTER_VERTICAL);panel.addView(top);top.addView(a.compact("Realizacja celów",17,0xffeff5f5,true),new LinearLayout.LayoutParams(0,-2,1));
 TextView gear=a.compact("⚙ Cele",13,green,true);top.addView(gear);gear.setOnClickListener(v->goalSettings());
 ringDay=day;rings=new Rings(a,kcal,protein,incomplete,stepCache.get(day),water(day),a.goal,goal("fitProteinGoal",140),goal("fitStepGoal",8000),goal("fitWaterGoal",2000));panel.addView(rings,new LinearLayout.LayoutParams(-1,a.dpSport(108)));
 LinearLayout buttons=new LinearLayout(a);panel.addView(buttons);
 for(int n:new int[]{250,500,1000}){Button b=small("+ "+n+" ml");buttons.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->changeWater(day,n));}
 Button undo=small("−");buttons.addView(undo,new LinearLayout.LayoutParams(a.dpSport(44),-2));undo.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Korekta wody").setItems(new String[]{"Odejmij 250 ml","Odejmij 500 ml","Odejmij 1000 ml","Ustaw dokładną ilość"},(d,i)->{if(i<3)changeWater(day,-new int[]{250,500,1000}[i]);else waterEdit(day);}).show());
 panel.addView(a.compact("Woda • osobny licznik wypitej wody; napoje z dziennika nie są doliczane automatycznie.",10,muted,false));
 if(incomplete)panel.addView(a.compact("Białko: niepełne dane o składnikach.",11,0xffffb563,false));
 }
 Button small(String text){Button b=new Button(a);b.setText(text);b.setAllCaps(false);b.setTextSize(12);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(a.dpSport(3),0,a.dpSport(3),0);b.setTextColor(0xffe6f4df);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff294134));return b;}
 void changeWater(String day,int delta){int w=Math.max(0,Math.min(20000,water(day)+delta));a.prefs.edit().putInt("fitWater:"+day,w).apply();if(day.equals(ringDay)&&rings!=null){rings.water=w;rings.invalidate();}}
 void waterEdit(String day){LinearLayout l=new LinearLayout(a);l.setOrientation(1);EditText v=a.field(l,"Wypita woda (ml)",true);v.setText(""+water(day));AlertDialog d=new AlertDialog.Builder(a).setTitle("Woda").setView(l).setPositiveButton("Zapisz",null).setNegativeButton("Anuluj",null).create();d.show();d.getButton(-1).setOnClickListener(x->{try{int n=Integer.parseInt(v.getText().toString());if(n<0||n>20000)throw new Exception();changeWater(day,n-water(day));d.dismiss();}catch(Exception e){v.setError("Podaj poprawną ilość");}});}
 void goalSettings(){LinearLayout l=new LinearLayout(a);l.setOrientation(1);EditText k=a.field(l,"Kalorie (kcal)",true),p=a.field(l,"Białko (g)",true),s=a.field(l,"Kroki",true),w=a.field(l,"Woda (ml)",true);k.setText(""+a.goal);p.setText(""+goal("fitProteinGoal",140));s.setText(""+goal("fitStepGoal",8000));w.setText(""+goal("fitWaterGoal",2000));AlertDialog d=new AlertDialog.Builder(a).setTitle("Twoje cele • edytowalne").setView(l).setPositiveButton("Zapisz",null).setNegativeButton("Anuluj",null).create();d.show();d.getButton(-1).setOnClickListener(v->{try{int kk=Integer.parseInt(k.getText().toString()),pp=Integer.parseInt(p.getText().toString()),ss=Integer.parseInt(s.getText().toString()),ww=Integer.parseInt(w.getText().toString());if(kk<=0||pp<=0||ss<=0||ww<=0||ww>20000)throw new Exception();a.goal=kk;a.prefs.edit().putInt("goal",kk).putInt("fitProteinGoal",pp).putInt("fitStepGoal",ss).putInt("fitWaterGoal",ww).apply();d.dismiss();a.render();}catch(Exception e){Toast.makeText(a,"Wpisz dodatnie liczby całkowite",0).show();}});}
 static class Rings extends View{
 final Paint p=new Paint(3);final double kcal,protein;final boolean incomplete;Long steps;int water;final int[] targets;final long start=SystemClock.uptimeMillis();
 Rings(Context c,double k,double pr,boolean inc,Long st,int w,int kg,int pg,int sg,int wg){super(c);kcal=k;protein=pr;incomplete=inc;steps=st;water=w;targets=new int[]{kg,pg,sg,wg};setContentDescription("Cele kalorii, białka, kroków i wody");}
 void text(Canvas c,String s,float x,float y,float size,int color,boolean bold){p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float density=getResources().getDisplayMetrics().density;float cell=getWidth()/4f,cy=36*density,r=Math.min(cell*.38f,28*density);float progress=Math.min(1,(SystemClock.uptimeMillis()-start)/650f);double[] vals={kcal,protein,steps==null?-1:steps,water};String[] names={"Kalorie","Białko","Kroki","Woda"},units={"kcal","g","","ml"};int[] colors={0xff9bf54c,0xffffad55,0xffbd9bff,0xff56c9f5};
 for(int i=0;i<4;i++){float x=cell*(i+.5f);double v=vals[i];int target=targets[i];int color=i==0&&v>target?0xffff6969:colors[i];p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(5*density);p.setColor(0xff39494d);c.drawCircle(x,cy,r,p);p.setColor(color);if(v>=0)c.drawArc(x-r,cy-r,x+r,cy+r,-90,(float)(360*Math.min(1,v/target)*progress),false,p);p.setStyle(Paint.Style.FILL);String val=v<0?"—":Long.toString(Math.round(v));text(c,val,x,cy+4*density,Math.min(12*density,cell/(val.length()+1)),0xfff0f7f7,true);text(c,names[i],x,cy+r+15*density,11*density,color,true);text(c,"/"+target+(units[i].isEmpty()?"":" "+units[i]),x,cy+r+28*density,10*density,0xffbccbd0,false);}
 if(progress<1&&isAttachedToWindow())postInvalidateOnAnimation();}
 }
 MuscleMap muscleMap(LinearLayout body,Spinner part,String[] parts){
 TextView header=a.compact("Mapa mięśni • dotknij partii ciała",15,green,true);body.addView(header);
 MuscleMap map=new MuscleMap(a,name->{for(int i=0;i<parts.length;i++)if(parts[i].equals(name)){part.setSelection(i);break;}});
 body.addView(map,new LinearLayout.LayoutParams(-1,a.dpSport(270)));
 return map;
 }
 interface Pick {void select(String n);}
 static class MuscleMap extends View{
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 final Pick pick;
 final RectF bounds=new RectF();
 Bitmap original,display;
 int[] pixels;
 byte[] regions;
 String selected="";
 static final String[] GROUPS={"","Barki","Biceps","Triceps","Przedramiona","Klatka","Brzuch","Plecy","Pośladki","Nogi","Łydki"};
 MuscleMap(Context c,Pick listener){
   super(c);pick=listener;setFocusable(true);
   setContentDescription("Dotknij mięśnia na sylwetce z przodu lub z tyłu, aby wybrać ćwiczenia. Partie można też wybrać z listy.");
   try(java.io.InputStream stream=c.getAssets().open("anatomy/athlete.webp")){
     BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
     original=BitmapFactory.decodeStream(stream,null,opts);
     int w=original.getWidth(),h=original.getHeight();
     pixels=new int[w*h];regions=new byte[w*h];original.getPixels(pixels,0,w,0,0,w,h);
     for(int y=0;y<h;y++)for(int x=0;x<w;x++){
       int i=y*w+x,color=pixels[i];
       if(Math.max(Color.red(color),Math.max(Color.green(color),Color.blue(color)))<20)pixels[i]=Color.TRANSPARENT;
       else regions[i]=(byte)region(x*800f/w,y*533f/h);
     }
     display=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
   }catch(java.io.IOException error){android.util.Log.w("FitPlan","Mapa mięśni",error);}
 }
 static int region(float x,float y){
   boolean back=x>400;float side=Math.abs(x-(back?579:222));
   if(y<87||y>496)return 0;
   if(y<277 && side>Math.max(46,45+(y-115)*.53f)){
     if(y<131)return 1;
     if(y<175)return back?3:2;
     return 4;
   }
   if(y<151)return back?7:5;
   if(y<(back?215:246))return back?7:6;
   if(back&&y<274)return 8;
   if(y<353)return 9;
   return 10;
 }
 void select(String name){
   if(name.equals(selected)||original==null)return;
   selected=name;int group=java.util.Arrays.asList(GROUPS).indexOf(name);
   int[] tinted=pixels.clone();
   for(int i=0;i<tinted.length;i++)if(group>0&&regions[i]==group){
     int c=tinted[i],v=(Color.red(c)*3+Color.green(c)*2+Color.blue(c))/6;
     tinted[i]=Color.rgb(Math.min(255,154+v),Math.min(215,75+v/2),24+v/5);
   }
   int w=original.getWidth(),h=original.getHeight();
   if(!display.isMutable())display=display.copy(Bitmap.Config.ARGB_8888,true);
   display.setPixels(tinted,0,w,0,0,w,h);invalidate();
 }
 @Override protected void onDraw(Canvas c){
   super.onDraw(c);if(display==null)return;
   float label=getResources().getDisplayMetrics().scaledDensity*12;
   float scale=Math.min(getWidth()/800f,(getHeight()-label*1.6f)/533f);
   float w=800*scale,h=533*scale,left=(getWidth()-w)/2,top=(getHeight()-label*1.6f-h)/2;
   bounds.set(left,top,left+w,top+h);paint.setColor(Color.WHITE);
   c.drawBitmap(display,null,bounds,paint);
   paint.setColor(0xffc7d7d9);paint.setTextSize(label);paint.setTextAlign(Paint.Align.CENTER);
   c.drawText("PRZÓD",left+222*scale,bounds.bottom+label,paint);
   c.drawText("TYŁ",left+579*scale,bounds.bottom+label,paint);
 }
 @Override public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_UP && original!=null && bounds.contains(e.getX(),e.getY())){
     int w=original.getWidth(),h=original.getHeight();
     int x=(int)((e.getX()-bounds.left)*w/bounds.width()),y=(int)((e.getY()-bounds.top)*h/bounds.height());
     int group=regions[Math.min(h-1,y)*w+Math.min(w-1,x)];
     if(group>0){pick.select(GROUPS[group]);select(GROUPS[group]);performClick();}
   }
   return true;
 }
 @Override public boolean performClick(){super.performClick();return true;}
 }
 JSONObject workout(String day){try{return new JSONObject(a.prefs.getString("fitWorkout:"+day,"{}"));}catch(Exception e){return new JSONObject();}}
 JSONArray sets(JSONObject w){JSONArray s=w.optJSONArray("sets");return s==null?new JSONArray():s;}
 void store(String day,JSONObject w){a.prefs.edit().putString("fitWorkout:"+day,w.toString()).apply();}
 void workoutPanel(LinearLayout body){final String date=a.day;JSONObject w=workout(date);LinearLayout card=new LinearLayout(a);card.setOrientation(1);card.setPadding(a.dpSport(8),a.dpSport(6),a.dpSport(8),a.dpSport(6));card.setBackground(a.sportCard(0xff23352d));body.addView(card);card.addView(a.compact("🏋 Aktywny trening",19,green,true));card.addView(a.compact(sets(w).length()+" zapisanych serii • "+(w.optBoolean("active")?"trening w toku":"trening nieaktywny"),12,muted,false));
 a.button(card,w.optBoolean("active")?"Kontynuuj trening":"Rozpocznij trening",()->session(date,true));a.button(card,"Historia i rekordy",()->history());}
 void session(String date,boolean start){JSONObject w=workout(date);if(start&&!w.optBoolean("active")){try{w.put("active",true).put("start",System.currentTimeMillis()).put("restUntil",0);store(date,w);}catch(Exception e){}}
 LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(a.dpSport(12),a.dpSport(8),a.dpSport(12),a.dpSport(8));ScrollView sc=new ScrollView(a);sc.addView(l);
 TextView timer=a.compact("",32,green,true);timer.setGravity(Gravity.CENTER);l.addView(timer);
 LinearLayout rest=new LinearLayout(a);l.addView(rest);for(int seconds:new int[]{30,60,90,120}){Button b=small(seconds+" s");rest.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->rest(date,seconds));}a.button(l,"Zakończ przerwę",()->rest(date,0));
 TextView entries=a.label("",15);l.addView(entries);AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Trening • "+date).setView(sc).setNegativeButton("Zamknij",null).create();
 a.button(l,"+ Dodaj serię",()->choose(date));
 a.button(l,"Zakończ trening",()->{JSONObject x=workout(date);try{x.put("active",false).put("end",System.currentTimeMillis()).put("restUntil",0);store(date,x);}catch(Exception ignored){}dialog.dismiss();if(date.equals(a.day))a.render();});
 Handler handler=new Handler(Looper.getMainLooper());Runnable tick=new Runnable(){public void run(){if(!dialog.isShowing())return;JSONObject x=workout(date);long left=Math.max(0,(x.optLong("restUntil")-System.currentTimeMillis()+999)/1000);timer.setText(left>0?String.format(Locale.US,"Przerwa %02d:%02d",left/60,left%60):"Gotowy na serię");JSONArray s=sets(x);StringBuilder b=new StringBuilder("Serie: "+s.length());for(int i=0;i<s.length();i++){JSONObject item=s.optJSONObject(i);if(item!=null)b.append("\n").append(i+1).append(". ").append(format(item));}String value=b.toString();if(!value.contentEquals(entries.getText()))entries.setText(value);handler.postDelayed(this,500);}};
 dialog.setOnDismissListener(d->{handler.removeCallbacks(tick);if(date.equals(a.day)&&a.tab.equals("Trening"))a.render();});dialog.show();handler.post(tick);}
 void rest(String date,int seconds){JSONObject w=workout(date);try{w.put("restUntil",seconds==0?0:System.currentTimeMillis()+seconds*1000L);store(date,w);}catch(Exception ignored){}}
 void choose(String date){String[] names=new String[ExerciseLibrary.ALL.length];for(int i=0;i<names.length;i++)names[i]=ExerciseLibrary.ALL[i].n;new AlertDialog.Builder(a).setTitle("Wybierz ćwiczenie").setItems(names,(d,i)->logExercise(date,ExerciseLibrary.ALL[i])).setNegativeButton("Anuluj",null).show();}
 void logExercise(ExerciseLibrary.E e){logExercise(a.day,e);}
 void logExercise(String date,ExerciseLibrary.E e){LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(a.dpSport(12),a.dpSport(8),a.dpSport(12),a.dpSport(8));
 boolean timed=e.g.equals("Cardio")||e.n.startsWith("Deska");String unit=timed?"sekundy":"powtórzenia";
 EditText reps=a.field(l,timed?"Czas (sekundy)":"Powtórzenia",true),kg=a.field(l,"Obciążenie dodatkowe (kg)",true);reps.setText(timed?"30":"10");kg.setText("0");
 TextView best=a.label("Rekord: "+best(e.n),14);l.addView(best);l.addView(a.label("Po zapisie rozpocznie się 60 s przerwy.",12));
 AlertDialog dialog=new AlertDialog.Builder(a).setTitle(e.n+" • seria").setView(l).setPositiveButton("Zapisz serię",null).setNegativeButton("Anuluj",null).create();dialog.show();dialog.getButton(-1).setOnClickListener(v->{try{int n=Integer.parseInt(reps.getText().toString());double weight=a.number(kg);if(n<=0||n>86400||!Double.isFinite(weight)||weight<0||weight>2000)throw new Exception();JSONObject w=workout(date);if(!w.optBoolean("active"))w.put("active",true).put("start",System.currentTimeMillis());JSONArray s=sets(w);s.put(new JSONObject().put("exercise",e.n).put("count",n).put("unit",unit).put("kg",weight).put("at",System.currentTimeMillis()));w.put("sets",s).put("restUntil",System.currentTimeMillis()+60000);store(date,w);dialog.dismiss();Toast.makeText(a,"Seria zapisana",0).show();}catch(Exception ex){Toast.makeText(a,"Sprawdź liczbę i ciężar",0).show();}});}
 static String format(JSONObject i){return i.optString("exercise")+" • "+i.optInt("count")+" "+(i.optString("unit").equals("sekundy")?"s":"powt.")+" • "+i.optDouble("kg",0)+" kg";}
 String best(String exercise){JSONObject top=null;for(String key:a.prefs.getAll().keySet())if(key.startsWith("fitWorkout:")){JSONArray s=sets(workout(key.substring(11)));for(int i=0;i<s.length();i++){JSONObject x=s.optJSONObject(i);if(x==null||!exercise.equals(x.optString("exercise")))continue;if(top==null||x.optDouble("kg")>top.optDouble("kg")||(x.optDouble("kg")==top.optDouble("kg")&&x.optInt("count")>top.optInt("count")))top=x;}}return top==null?"brak zapisanych serii":top.optDouble("kg")+" kg × "+top.optInt("count")+(top.optString("unit").equals("sekundy")?" s":" powt.");}
 void history(){LinearLayout l=new LinearLayout(a);l.setOrientation(1);ScrollView sc=new ScrollView(a);sc.addView(l);ArrayList<String> dates=new ArrayList<>();for(String key:a.prefs.getAll().keySet())if(key.startsWith("fitWorkout:"))dates.add(key.substring(11));Collections.sort(dates,Collections.reverseOrder());TreeSet<String> names=new TreeSet<>();for(String date:dates){JSONArray s=sets(workout(date));if(s.length()==0)continue;l.addView(a.compact(date+" • "+s.length()+" serii",16,green,true));for(int i=0;i<s.length();i++){JSONObject x=s.optJSONObject(i);if(x!=null){l.addView(a.label(format(x),13));names.add(x.optString("exercise"));}}}if(names.isEmpty())l.addView(a.label("Brak zapisanych serii.",15));else{l.addView(a.compact("Rekordy osobiste",18,green,true));for(String n:names)l.addView(a.label(n+" • "+best(n),14));}new AlertDialog.Builder(a).setTitle("Historia treningów").setView(sc).setNegativeButton("Zamknij",null).show();}
}
