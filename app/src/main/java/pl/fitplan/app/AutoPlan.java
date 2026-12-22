package pl.fitplan.app;

import android.content.SharedPreferences;
import android.widget.Toast;
import java.time.*;
import java.util.*;
import org.json.*;

final class AutoPlan {
 final MainActivity a;
 boolean busy,pending;
 String last="";
 long checked;
 AutoPlan(MainActivity a){this.a=a;}
 void ensure(boolean force){
  LocalDate today=LocalDate.now(),selected=LocalDate.parse(a.day);
  String key=today+"|"+(selected.isAfter(today.plusDays(6))?selected:"")+"|"+a.goal+"|"+a.workCalendar.enabled()+"|"+a.workCalendar.permission()+"|"+a.prefs.getLong("workCalendarId",-1);
  if(!force&&key.equals(last)&&android.os.SystemClock.elapsedRealtime()-checked<300000)return;
  if(busy){if(!key.equals(last)||force)pending=true;return;}
  busy=true;last=key;checked=android.os.SystemClock.elapsedRealtime();
  new Thread(()->{
   try{
    WeekPlan week=plan(today,7);
    a.runOnUiThread(()->{
     if(a.isDestroyed()||a.isFinishing())return;
     if(!save(week)){pending=true;finish();return;}
     if(selected.isAfter(today.plusDays(6))){
      new Thread(()->{
       try{
        WeekPlan extra=plan(selected,1);
        a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing()){if(!save(extra))pending=true;finish();}});
       }catch(Exception e){failure();}
      }).start();
     }else finish();
    });
   }catch(Exception e){failure();}
  }).start();
 }
 void failure(){
  a.runOnUiThread(()->{
   busy=false;
   if(!a.isDestroyed()&&!a.isFinishing())Toast.makeText(a,"Nie udało się uzupełnić jadłospisu. Spróbuję ponownie przy otwarciu.",Toast.LENGTH_LONG).show();
  });
 }
 void finish(){
  busy=false;
  if(pending){pending=false;ensure(true);}
 }
 static boolean replaceable(String raw,String generated,String previous,String next){
  return !generated.isEmpty()&&raw.equals(generated)&&!previous.equals(next);
 }
 WeekPlan plan(LocalDate start,int count)throws Exception{
  WeekPlan w=new WeekPlan(a,start);
  w.dayCount=count;w.automatic=true;
  w.travel=a.prefs.getBoolean("week:travel",true);
  try{w.budget=Double.parseDouble(a.prefs.getString("week:budget","0").replace(',','.'))*count/7.0;}catch(NumberFormatException ignored){}
  boolean calendar=a.workCalendar.enabled()&&a.workCalendar.permission();
  long id=a.prefs.getLong("workCalendarId",-1);
  ZoneId zone=ZoneId.systemDefault();
  List<WorkCalendar.Shift> all=new ArrayList<>();
  Set<Long> seen=new HashSet<>();
  String config=a.goal+"|"+a.fitness.goal("fitProteinGoal",140)+"|"+w.travel+"|"+w.budget+"|"+a.prefs.getString("week:labels","").hashCode();
  for(int i=0;i<count;i++){
   LocalDate date=start.plusDays(i);
   List<WorkCalendar.Shift> list=null;
   if(calendar)try{list=a.workCalendar.readDay(date.toString(),id);}catch(Exception ignored){}
   if(list==null){
    list=new ArrayList<>();
    for(int offset=-1;offset<=0;offset++){
     LocalDate d=date.plusDays(offset);
     String value=a.prefs.getString("week:shift:"+d,"");
     WorkCalendar.Shift s=WorkCalendar.shiftFromTitle(value,d,zone);
     if(s!=null&&s.end>date.atStartOfDay(zone).toInstant().toEpochMilli())list.add(s);
    }
   }
   StringBuilder signature=new StringBuilder(config);
   if(!date.isBefore(WeekPlan.GRILL_START))signature.append("|grill1");
   for(WorkCalendar.Shift s:list){
    signature.append('|').append(s.begin).append('-').append(s.end);
    if(seen.add(s.begin))all.add(s);
   }
   w.signatures.put(date.toString(),signature.toString());
  }
  all.sort(Comparator.comparingLong(s->s.begin));
  w.prepare();
  for(int i=0;i<count;i++)w.build(start.plusDays(i),all);
  return w;
 }
 boolean save(WeekPlan w){
  SharedPreferences p=a.prefs;
  if(!w.stockText.equals(p.getString(Pantry.STOCK,"{}")))return false;
  for(String d:w.days.keySet())if(!w.before.get(d).equals(p.getString("food"+d,"[]")))return false;
  SharedPreferences.Editor ed=p.edit();
  boolean refresh=false;
  for(String d:w.days.keySet()){
   String raw=w.before.get(d),next=w.days.get(d).toString();
   if(next.equals("[]")||next.equals(raw))continue;
   boolean own=raw.equals("[]")||raw.equals(p.getString("week:auto:"+d,""));
   ed.putString("food"+d,next).putBoolean("wholeMealEdited:"+d,true);
   if(own)ed.putString("week:auto:"+d,next).putString("week:context:"+d,w.signatures.get(d));
   else ed.remove("week:auto:"+d).remove("week:context:"+d);
   if(a.day.equals(d))refresh=true;
  }
  for(Map.Entry<String,String> entry:w.times.entrySet())ed.putString(entry.getKey(),entry.getValue());
  ed.apply();
  if(refresh){a.load();if(a.tab.equals("Dieta"))a.render();}
  return true;
 }
}
