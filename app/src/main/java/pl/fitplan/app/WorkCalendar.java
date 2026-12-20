package pl.fitplan.app;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.CalendarContract;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

final class WorkCalendar {
 static final int REQUEST=917;
 final MainActivity a;
 final Handler timer=new Handler(Looper.getMainLooper());
 boolean active=false, loading=false;
 String loadedDay="",status="";
 long loadedAt=0, generation=0;
 int[] times=null;
 final ArrayList<Shift> shifts=new ArrayList<>();
 TextView summary, trainingHint;
 static final String[] MEALS={"Śniadanie","II śniadanie","Obiad","Kolacja"};
 static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm");
 WorkCalendar(MainActivity a){this.a=a;}
 boolean permission(){return a.checkSelfPermission(Manifest.permission.READ_CALENDAR)==PackageManager.PERMISSION_GRANTED;}
 boolean enabled(){return a.prefs!=null&&a.prefs.getBoolean("workCalendarEnabled",false);}
 boolean past(String day){return day.compareTo(LocalDate.now().toString())<0;}
 static final class Shift{
 final long begin,end;Shift(long b,long e){begin=b;end=e;}
 }
 final Runnable tick=new Runnable(){public void run(){if(!active)return;refresh(a.day,true);timer.postDelayed(this,60000);}};
 void resume(){active=true;timer.removeCallbacks(tick);refresh(a.day,true);timer.postDelayed(tick,60000);}
 void pause(){active=false;timer.removeCallbacks(tick);}
 void permissionResult(){if(permission())selectCalendar();else{Toast.makeText(a,"Bez dostępu do kalendarza godziny pozostają ręczne.",Toast.LENGTH_LONG).show();}}
 void settings(){
 if(!permission()){new AlertDialog.Builder(a).setTitle("Kalendarz pracy").setMessage("FitPlan odczyta godziny pracy wyłącznie z tytułów wydarzeń, np. 6-18, 18-6 lub 10:30-22:30. Godziny ustawione w wydarzeniu nie mają znaczenia. Nie zmienia wydarzeń. Dane grafiku nie są wysyłane do serwera.").setPositiveButton("Zezwól na odczyt",(d,w)->a.requestPermissions(new String[]{Manifest.permission.READ_CALENDAR},REQUEST)).setNegativeButton("Anuluj",null).show();return;}
 new AlertDialog.Builder(a).setTitle("Kalendarz pracy").setItems(new String[]{"Wybierz kalendarz i włącz synchronizację","Odśwież grafik","Przywróć automatyczne godziny wybranego dnia","Wyłącz synchronizację"},(d,i)->{
 if(i==0)selectCalendar();
 else if(i==1){refresh(a.day,true);Toast.makeText(a,"Odczytuję kalendarz telefonu",Toast.LENGTH_SHORT).show();}
 else if(i==2){new AlertDialog.Builder(a).setMessage("Usunąć ręczne godziny tylko dla niezjedzonych posiłków wybranego dnia?").setPositiveButton("Przywróć",(dd,w)->{android.content.SharedPreferences.Editor ed=a.prefs.edit();for(String meal:MEALS)if(!a.mealAlreadyEaten(meal))ed.remove("mealTime:"+a.day+":"+meal);ed.apply();a.render();}).setNegativeButton("Anuluj",null).show();}
 else {a.prefs.edit().putBoolean("workCalendarEnabled",false).apply();invalidate();a.render();}
 }).show();
 }
 void selectCalendar(){
 ArrayList<String> names=new ArrayList<>();ArrayList<Long> ids=new ArrayList<>();names.add("Wszystkie kalendarze – tylko rozpoznane zmiany");ids.add(-1L);
 try(Cursor c=a.getContentResolver().query(CalendarContract.Calendars.CONTENT_URI,new String[]{"_id","calendar_displayName","account_name"},null,null,"calendar_displayName ASC")){
 if(c!=null)while(c.moveToNext()){ids.add(c.getLong(0));names.add(c.getString(1)+" ("+c.getString(2)+")");}
 }catch(Exception e){Toast.makeText(a,"Nie można odczytać listy kalendarzy",Toast.LENGTH_LONG).show();return;}
 new AlertDialog.Builder(a).setTitle("Wybierz kalendarz służbowy").setItems(names.toArray(new String[0]),(d,i)->{
 long id=ids.get(i);
 enable(id,false);
 }).setNegativeButton("Anuluj",null).show();
 }
 void enable(long id,boolean all){a.prefs.edit().putBoolean("workCalendarEnabled",true).putLong("workCalendarId",id).putBoolean("workCalendarAll",all).apply();invalidate();a.render();}
 void invalidate(){generation++;loadedAt=0;loadedDay="";loading=false;times=null;shifts.clear();status="";}
 static final java.util.regex.Pattern TITLE_HOURS=java.util.regex.Pattern.compile("^\\s*([01]?\\d|2[0-3])(?::([0-5]\\d))?\\s*[-–—−]\\s*([01]?\\d|2[0-3]|24)(?::([0-5]\\d))?\\s*$");
 static Shift shiftFromTitle(String title,LocalDate day,ZoneId zone){
  if(title==null)return null;
  java.util.regex.Matcher m=TITLE_HOURS.matcher(title);
  if(!m.matches())return null;
  int h1=Integer.parseInt(m.group(1)),h2=Integer.parseInt(m.group(3));
  int m1=m.group(2)==null?0:Integer.parseInt(m.group(2)),m2=m.group(4)==null?0:Integer.parseInt(m.group(4));
  if(h2==24&&m2!=0)return null;
  int from=h1*60+m1,to=h2*60+m2;
  if(to<=from)to+=1440;
  int duration=to-from;
  if(duration<240||duration>1080)return null;
  LocalDateTime midnight=day.atStartOfDay();
  return new Shift(midnight.plusMinutes(from).atZone(zone).toInstant().toEpochMilli(),midnight.plusMinutes(to).atZone(zone).toInstant().toEpochMilli());
 }
 void refresh(String date){refresh(date,false);}
 void refresh(String date,boolean force){
 if(a.prefs==null)return;
 if(!enabled()||!permission()){if(!loadedDay.isEmpty())invalidate();updatePanel();return;}
 if(past(date)){if(!date.equals(loadedDay)){invalidate();loadedDay=date;status="Dzień archiwalny – zachowano poprzedni harmonogram";}updatePanel();return;}
 if(!date.equals(loadedDay)){invalidate();loadedDay=date;}
 if(loading||(!force&&System.currentTimeMillis()-loadedAt<60000))return;
 loading=true;final long token=++generation;final long id=a.prefs.getLong("workCalendarId",-1);
 new Thread(()->{
 ArrayList<Shift> result=new ArrayList<>();String failure=null;
 try{result.addAll(readDay(date,id));}
 catch(Exception ex){failure="Nie udało się odczytać kalendarza – zachowano ręczne godziny";}
 final String error=failure;
 a.runOnUiThread(()->{
 if(token!=generation||!date.equals(a.day)||!enabled()||!permission())return;
 loading=false;loadedAt=System.currentTimeMillis();
 if(error!=null){status=error;updatePanel();return;}
 int[] prior=times;shifts.clear();shifts.addAll(result);times=calculate(date,result);status=describe(date,result);
 updatePanel();
 if(!Arrays.equals(prior,times)&&(a.tab.equals("Dieta")||a.tab.equals("Posiłki")))a.render();
 });
 }).start();
 }
 ArrayList<Shift> readDay(String date,long id){
 ArrayList<Shift> result=new ArrayList<>();
 LocalDate day=LocalDate.parse(date);ZoneId zone=ZoneId.systemDefault();
 long start=day.atStartOfDay(zone).toInstant().toEpochMilli(),end=day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
 Uri.Builder uri=CalendarContract.Instances.CONTENT_URI.buildUpon();ContentUris.appendId(uri,start-86400000L);ContentUris.appendId(uri,end);
 String selection=id>=0?"calendar_id = ?":null;
 String[] args=id>=0?new String[]{Long.toString(id)}:null;
 try(Cursor c=a.getContentResolver().query(uri.build(),new String[]{"begin","title","eventStatus","allDay"},selection,args,"begin ASC")){
 if(c==null)throw new IllegalStateException("calendar unavailable");
 while(c.moveToNext()){
 if(c.getInt(2)==CalendarContract.Events.STATUS_CANCELED)continue;
 // Calendar timestamp determines the event date only; the title determines both shift hours.
 LocalDate eventDay=Instant.ofEpochMilli(c.getLong(0)).atZone(c.getInt(3)!=0?ZoneOffset.UTC:zone).toLocalDate();
 Shift shift=shiftFromTitle(c.getString(1),eventDay,zone);
 if(shift==null||shift.end<=start||shift.begin>=end)continue;
 boolean duplicate=false;for(Shift v:result)if(v.begin==shift.begin&&v.end==shift.end){duplicate=true;break;}
 if(!duplicate)result.add(shift);
 }
 result.sort(Comparator.comparingLong(v->v.begin));
 }
 return result;
 }
 static int minute(long epoch){LocalTime t=Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()).toLocalTime();return t.getHour()*60+t.getMinute();}
 static String clock(long epoch){return Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()).format(CLOCK);}
 static String fmt(int minute){return String.format(Locale.US,"%02d:%02d",minute/60,minute%60);}
 static int[] calculate(String date,List<Shift> s){
 if(s.isEmpty())return new int[]{480,660,840,1140};
 LocalDate d=LocalDate.parse(date);ZoneId z=ZoneId.systemDefault();long start=d.atStartOfDay(z).toInstant().toEpochMilli();
 Shift next=null,carry=null;for(Shift v:s){if(v.begin>=start&&next==null)next=v;else if(v.begin<start)carry=v;}
 if(next==null&&carry!=null){int end=minute(carry.end);int first=Math.max(0,end-240),second=Math.min(900,end+30),third=Math.min(1200,end+480),fourth=Math.min(1380,third+240);return new int[]{first,second,third,fourth};}
 int b=minute(next.begin);
 if(b<360){int first=Math.max(0,b-60);return new int[]{first,first+240,first+480,first+720};}
 if(b<660){int first=b-60;return new int[]{first,first+240,first+480,Math.min(1380,first+780)};}
 if(b<960)return new int[]{480,Math.max(660,b-60),Math.min(1140,b+180),Math.min(1380,b+420)};
 int first=Math.max(540,b-480);return new int[]{first,first+240,b-60,Math.min(1410,b+240)};
 }
 static String describe(String date,List<Shift> s){if(s.isEmpty())return "Brak tytułu zmiany (np. 10-22)";StringBuilder b=new StringBuilder("Grafik: ");for(Shift x:s){if(b.length()>8)b.append(" • ");b.append(clock(x.begin)).append("–").append(clock(x.end));if(!Instant.ofEpochMilli(x.begin).atZone(ZoneId.systemDefault()).toLocalDate().equals(Instant.ofEpochMilli(x.end).atZone(ZoneId.systemDefault()).toLocalDate()))b.append(" (+1 dzień)");}return b.toString();}
 String mealTime(String date,String meal){if(!enabled()||!permission()||past(date)||!date.equals(loadedDay)||times==null)return null;int i=Arrays.asList(MEALS).indexOf(meal);if(i<0||a.mealAlreadyEaten(meal))return null;return fmt(times[i]);}
 void panel(LinearLayout body,boolean training){
 summary=a.compact("",13,0xffa3e86b,true);summary.setPadding(a.dpSport(8),a.dpSport(6),a.dpSport(8),a.dpSport(6));body.addView(summary);summary.setOnClickListener(v->settings());
 trainingHint=null;if(training){trainingHint=a.compact("",13,0xffc7d7d9,false);body.addView(trainingHint);}
 updatePanel();
 }
 void updatePanel(){
 if(summary==null)return;
 String label=!enabled()||!permission()?"📅 Połącz kalendarz pracy":status.isEmpty()?"📅 Odczyt grafiku…":"📅 "+status;
 summary.setText(label+"  ⚙");
 if(trainingHint!=null)trainingHint.setText(!enabled()||times==null?"":shifts.isEmpty()?"Propozycja: trening 20–30 min, jeśli jesteś wypoczęty.":"Propozycja: odpoczynek lub lekka mobilizacja; trening po wyspaniu.");
 }
}
