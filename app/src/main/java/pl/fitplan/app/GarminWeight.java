package pl.fitplan.app;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

final class GarminWeight {
 static final String READ="android.permission.health.READ_WEIGHT";
 static final String SOURCE="com.garmin.android.apps.connectmobile";
 static final int REQUEST=917;
 final MainActivity a;
 int generation;
 String status="Włącz odczyt masy ciała z Garmin Connect.";
 TextView message;
 EditText manual;
 String initial;
 GarminWeight(MainActivity a){this.a=a;}
 boolean granted(){return Build.VERSION.SDK_INT>=34&&a.checkSelfPermission(READ)==PackageManager.PERMISSION_GRANTED;}
 void display(String value){status=value;if(message!=null&&message.isAttachedToWindow())message.setText(value);}
 void panel(){
  MainActivity host=a;
  message=a.compact(status,14,0xffb5e98d,true);host.body.addView(message);
  host.button(host.body,granted()?"Odśwież wagę z Garmina":"Połącz wagę Garmin",()->{
   if(Build.VERSION.SDK_INT<34){display("Odczyt wymaga Androida 14 lub nowszego.");return;}
   if(!granted()){a.requestPermissions(new String[]{READ},REQUEST);return;}
   refresh();
  });
  host.body.addView(a.compact("W Health Connect zezwól Garmin Connect na zapis masy ciała, a FitPlan na odczyt. Po synchronizacji pobieram ostatni pomiar z każdego dnia z maksymalnie 28 dni. Wpis ręczny ma pierwszeństwo.",13,0xffc7d4da,false));
  String day=a.day;
  String cached=a.prefs.getString("week:scale:"+day,"");
  if(!cached.isEmpty()&&!a.prefs.contains("week:scaleTime:"+day)){
   host.button(host.body,"Użyj pomiaru Garmin • "+cached+" kg",()->new AlertDialog.Builder(a).setTitle("Zastąpić ręczny wpis z "+day+"?").setMessage(cached+" kg z Garmin Connect").setNegativeButton("Anuluj",null).setPositiveButton("Użyj",(d,i)->{
    a.prefs.edit().putString("weight"+day,cached).putLong("week:scaleTime:"+day,a.prefs.getLong("week:scaleStamp:"+day,0L)).apply();a.render();
   }).show());
  }
 }
 void refresh(){
  int request=++generation;
  if(!granted()){display(Build.VERSION.SDK_INT<34?"Wymagany Android 14 lub nowszy":"Brak zgody na odczyt masy ciała. Sprawdź uprawnienia FitPlan w Health Connect.");return;}
  display("Sprawdzam wagę w Garmin Connect…");
  try{Reader.fetch(this,request);}catch(Exception e){display("Odczyt masy ciała niedostępny. Sprawdź Health Connect.");}
 }
 static final class Sample{
  final long time;final String kg;
  Sample(long t,double grams){time=t;kg=SmartShopping.num(grams/1000.0);}
 }
 static void collect(Map<String,Sample> records,ZoneId zone,long now,long time,double grams,String source){
  if(!SOURCE.equals(source)||!Double.isFinite(grams)||grams<=0||time>now)return;
  String d=Instant.ofEpochMilli(time).atZone(zone).toLocalDate().toString();
  Sample old=records.get(d);
  if(old==null||old.time<time)records.put(d,new Sample(time,grams));
 }
 static boolean writable(boolean hasWeight,boolean fromScale,long previous,long incoming){
  return !hasWeight||(fromScale&&incoming>=previous);
 }
 void save(int request,TreeMap<String,Sample> records){
  if(generation!=request||!granted()||a.isFinishing()||a.isDestroyed())return;
  if(records.isEmpty()){display("Brak pomiarów Garmin z 28 dni. Zsynchronizuj wagę w Garmin Connect i sprawdź udostępnianie masy ciała.");return;}
  SharedPreferences p=a.prefs;SharedPreferences.Editor ed=p.edit();boolean changed=false;
  for(Map.Entry<String,Sample> entry:records.entrySet()){
   String day=entry.getKey(),weight="weight"+day,stamp="week:scaleTime:"+day;
   Sample s=entry.getValue();
   if(s.time<p.getLong("week:scaleStamp:"+day,0L))continue;
   if(!s.kg.equals(p.getString("week:scale:"+day,""))||s.time!=p.getLong("week:scaleStamp:"+day,0L)){
    ed.putString("week:scale:"+day,s.kg).putLong("week:scaleStamp:"+day,s.time);changed=true;
   }
   if(!writable(p.contains(weight),p.contains(stamp),p.getLong(stamp,0L),s.time))continue;
   if(!s.kg.equals(p.getString(weight,""))||s.time!=p.getLong(stamp,0L)){
    ed.putString(weight,s.kg).putLong(stamp,s.time);changed=true;
   }
  }
  if(changed)ed.apply();
  Sample latest=records.lastEntry().getValue();
  String date=Instant.ofEpochMilli(latest.time).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
  display("Garmin • "+latest.kg+" kg • "+date+(p.contains("week:scaleTime:"+records.lastKey())?"":" • zachowano ręczny wpis"));
  boolean editing=manual!=null&&manual.isAttachedToWindow()&&!manual.getText().toString().equals(initial);
  if(changed&&!editing&&(a.tab.equals("Dieta")||a.tab.equals("Waga")||a.tab.equals("Garmin")))a.render();
 }
 @android.annotation.TargetApi(34)
 static final class Reader {
  static void fetch(GarminWeight owner,int request){
   MainActivity a=owner.a;
   android.health.connect.HealthConnectManager manager=a.getSystemService(android.health.connect.HealthConnectManager.class);
   ZoneId zone=ZoneId.systemDefault();Instant now=Instant.now();
   android.health.connect.TimeInstantRangeFilter range=new android.health.connect.TimeInstantRangeFilter.Builder()
    .setStartTime(LocalDate.now(zone).minusDays(27).atStartOfDay(zone).toInstant()).setEndTime(now).build();
   android.health.connect.datatypes.DataOrigin origin=new android.health.connect.datatypes.DataOrigin.Builder().setPackageName(SOURCE).build();
   android.health.connect.ReadRecordsRequestUsingFilters<android.health.connect.datatypes.WeightRecord> query=
     new android.health.connect.ReadRecordsRequestUsingFilters.Builder<>(android.health.connect.datatypes.WeightRecord.class)
       .setTimeRangeFilter(range).addDataOrigins(origin).setAscending(false).setPageSize(1000).build();
   manager.readRecords(query,a.getMainExecutor(),new android.os.OutcomeReceiver<android.health.connect.ReadRecordsResponse<android.health.connect.datatypes.WeightRecord>,android.health.connect.HealthConnectException>(){
    public void onResult(android.health.connect.ReadRecordsResponse<android.health.connect.datatypes.WeightRecord> response){
     TreeMap<String,Sample> records=new TreeMap<>();
     for(android.health.connect.datatypes.WeightRecord r:response.getRecords()){
      collect(records,zone,now.toEpochMilli(),r.getTime().toEpochMilli(),r.getWeight().getInGrams(),r.getMetadata().getDataOrigin().getPackageName());
     }
     owner.save(request,records);
    }
    public void onError(android.health.connect.HealthConnectException e){
     if(owner.generation==request)owner.display("Nie udało się odczytać wagi z Garmin Connect. Sprawdź zgody w Health Connect.");
    }
   });
  }
 }
}
