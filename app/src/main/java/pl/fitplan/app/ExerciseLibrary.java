package pl.fitplan.app;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.widget.*;
final class ExerciseLibrary {
 final MainActivity a;
 ExerciseLibrary(MainActivity a){this.a=a;}
 static class E {
 final String n,g,m,c,k; final float[] s,t;
 E(String n,String g,String m,String c,String k,float[] s,float[] t){this.n=n;this.g=g;this.m=m;this.c=c;this.k=k;this.s=s;this.t=t;}
 }
 static final E[] ALL={
 new E("Przysiad do krzesła","Bez sprzętu","Nogi • Pośladki","Cofnij biodra do stabilnego krzesła; kolana prowadź zgodnie ze stopami.","chair",new float[]{110,25,110,48,110,95,124,70,126,91,110,132,110,169},new float[]{124,48,117,69,87,117,143,80,164,85,131,129,110,169}),
new E("Przysiad","Bez sprzętu","Nogi • Pośladki","Utrzymuj całe stopy na podłodze, schodź do wygodnej głębokości.","floor",new float[]{110,25,110,48,110,95,124,70,126,91,110,132,110,169},new float[]{124,48,117,69,87,117,143,80,164,85,131,129,110,169}),
new E("Pompki przy ścianie","Bez sprzętu","Klatka • Triceps • Barki","Dłonie na wysokości klatki; utrzymuj ciało prosto i zginaj łokcie.","wall",new float[]{121,31,114,52,94,105,154,58,192,60,78,139,65,169},new float[]{163,41,151,61,111,111,158,92,192,60,85,142,65,169}),
new E("Unoszenie bioder","Bez sprzętu","Pośladki • Nogi","Ugnij kolana, napnij pośladki i unieś biodra bez przeprostu pleców.","floor",new float[]{38,155,62,161,111,164,84,169,102,169,139,121,174,169},new float[]{38,155,62,161,109,130,84,169,102,169,139,111,174,169}),
new E("Wspięcia na palce","Bez sprzętu","Łydki • Nogi","Przytrzymaj stabilną podporę; unieś pięty i powoli opuść.","calf",new float[]{110,25,110,48,110,95,124,70,126,91,110,132,110,169},new float[]{110,17,110,40,110,87,124,62,126,83,110,124,110,159}),
new E("Skłon biodrowy","Bez sprzętu","Pośladki • Nogi • Plecy","Lekko ugnij kolana i cofnij biodra z neutralnym kręgosłupem.","floor",new float[]{110,25,110,48,110,95,124,70,126,91,110,132,110,169},new float[]{147,66,129,76,83,95,142,105,144,133,109,133,110,169}),
new E("Spięcia brzucha","Bez sprzętu","Brzuch","Unieś głowę i łopatki, zbliż żebra do miednicy; nie ciągnij szyi.","floor",new float[]{39,155,63,161,110,164,77,142,48,143,142,119,173,169},new float[]{53,131,75,142,110,164,83,124,58,119,142,119,173,169}),
new E("Deska przy ścianie","Bez sprzętu","Brzuch • Stabilizacja","Oprzyj przedramiona o ścianę, napnij brzuch, oddychaj.","wall",new float[]{158,39,148,60,107,110,192,93,192,60,84,140,65,169},new float[]{158,39,148,60,107,110,192,93,192,60,84,140,65,169}),
new E("Deska na przedramionach","Bez sprzętu","Brzuch • Stabilizacja • Barki","Łokcie pod barkami, tułów w linii; zacznij w razie potrzeby na kolanach.","floor",new float[]{166,114,146,128,100,143,146,169,176,169,65,150,30,169},new float[]{166,114,146,128,100,143,146,169,176,169,65,150,30,169}),
new E("Goblet squat","Hantle","Nogi • Pośladki","Trzymaj hantel przy klatce, cofnij biodra i wróć do stania.","dumbbell",new float[]{110,25,110,48,110,95,132,79,136,55,110,132,110,169},new float[]{124,48,117,69,87,117,139,100,143,76,131,129,110,169}),
new E("Martwy ciąg rumuński","Hantle","Pośladki • Nogi • Plecy","Cofaj biodra, prowadź ciężar blisko nóg, nie zaokrąglaj pleców.","dumbbell",new float[]{110,25,110,48,110,95,124,70,126,91,110,132,110,169},new float[]{147,66,129,76,83,95,142,105,144,133,109,133,110,169}),
new E("Uginanie ramion","Hantle","Biceps","Łokcie przy tułowiu; unoś hantle bez bujania ciałem.","dumbbell",new float[]{110,25,110,48,110,95,119,78,120,107,110,132,110,169},new float[]{110,25,110,48,110,95,119,78,140,53,110,132,110,169}),
new E("Wyciskanie hantli leżąc","Hantle","Klatka • Triceps","Oprzyj stopy, prowadź ciężar nad klatką w kontrolowanym zakresie.","bench",new float[]{43,97,69,105,124,105,86,121,87,85,155,133,160,169},new float[]{43,97,69,105,124,105,76,74,78,43,155,133,160,169}),
new E("Wiosłowanie hantlem z podparciem","Hantle","Plecy • Biceps","Oprzyj wolną rękę, prowadź łokieć ku biodru bez skręcania.","rowbench",new float[]{163,52,145,67,92,91,143,98,143,126,103,130,110,169},new float[]{163,52,145,67,92,91,112,62,125,91,103,130,110,169}),
new E("Wyciskanie nad głowę","Hantle","Barki • Triceps","Wyciskaj lekki ciężar bez odchylania tułowia.","dumbbell",new float[]{110,25,110,48,110,95,137,67,137,38,110,132,110,169},new float[]{110,25,110,48,110,95,117,21,119,3,110,132,110,169}),
new E("Przysiad ze sztangą","Sztanga","Nogi • Pośladki","Ustaw zabezpieczenia; sztanga na górnej części pleców, nie na szyi. Najpierw technika bez ciężaru.","barbell",new float[]{110,25,110,48,110,95,130,69,112,43,110,132,110,169},new float[]{124,48,117,69,87,117,142,91,117,65,131,129,110,169}),
new E("Wyciskanie sztangi leżąc","Sztanga","Klatka • Triceps","Użyj asekuracji; opuszczaj sztangę ku klatce bez odbijania.","barbench",new float[]{43,97,69,105,124,105,86,121,87,85,155,133,160,169},new float[]{43,97,69,105,124,105,76,74,78,43,155,133,160,169}),
new E("Prostowanie nóg","Maszyny","Nogi","Dopasuj oś maszyny do kolana. Prostuj bez gwałtownego blokowania stawów.","legext",new float[]{82,30,83,53,83,108,109,82,125,100,141,112,144,165},new float[]{82,30,83,53,83,108,109,82,125,100,141,112,195,112}),
new E("Wyciskanie siedząc","Maszyny","Klatka • Triceps","Ustaw uchwyty na wysokości klatki, oprzyj plecy.","press",new float[]{79,30,80,53,80,108,103,79,128,65,138,117,145,169},new float[]{79,30,80,53,80,108,126,65,166,65,138,117,145,169}),
new E("Wiosłowanie siedząc","Wyciąg","Plecy • Biceps","Przyciągnij uchwyt do dolnych żeber, prowadząc łokcie w tył.","cable",new float[]{83,31,83,53,83,109,113,68,155,81,127,125,169,149},new float[]{83,31,83,53,83,109,59,80,96,81,127,125,169,149}),
new E("Ściąganie drążka górnego","Wyciąg","Plecy • Biceps","Ściągaj drążek przed głowę ku górnej klatce, nie za kark.","pulldown",new float[]{110,54,110,76,110,122,128,44,142,15,155,124,155,169},new float[]{110,54,110,76,110,122,136,100,143,72,155,124,155,169}),
new E("Prostowanie ramion","Wyciąg","Triceps","Utrzymuj łokcie przy tułowiu; prostuj ręce bez pochylania.","pushdown",new float[]{110,25,110,48,110,95,125,79,156,62,110,132,110,169},new float[]{110,25,110,48,110,95,125,79,133,109,110,132,110,169}),
new E("Marsz na bieżni","Cardio","Kondycja • Nogi","Zacznij powoli, bez dużego nachylenia, w tempie pozwalającym mówić.","treadmill",new float[]{110,25,110,48,110,95,126,68,138,66,138,132,156,169},new float[]{110,25,110,48,110,95,92,67,78,69,83,132,64,169}),
new E("Orbitrek","Cardio","Kondycja • Nogi • Całe ciało","Ustaw mały opór; trzymaj stopy na pedałach i poruszaj się płynnie.","elliptical",new float[]{110,25,110,48,110,95,137,73,155,62,139,130,153,153},new float[]{110,25,110,48,110,95,120,76,137,58,82,131,71,160}),
new E("Arnoldki","Hantle","Barki • Triceps","Wydech w górę, wdech w dół.","dumbbell",new float[]{110,25,110,48,110,95,135,76,136,49,110,132,110,169},new float[]{110,25,110,48,110,95,118,22,121,1,110,132,110,169}),
new E("Unoszenie nóg w zwisie","Drążek","Brzuch • Stabilizacja","Wydech w górę, wdech w dół.","hang",new float[]{110,44,110,68,110,119,124,36,142,8,110,145,110,172},new float[]{110,44,110,68,110,119,124,36,142,8,146,101,168,104}),
new E("Przyciąganie kolan na ławce","Bez sprzętu","Brzuch","Wydech przy przyciąganiu.","seatedbench",new float[]{74,64,84,86,116,124,63,107,49,124,152,138,181,160},new float[]{74,64,84,86,116,124,63,107,49,124,141,91,164,115}),
new E("Spięcia brzucha na maszynie","Maszyny","Brzuch","Wydech przy spięciu.","crunchmachine",new float[]{82,30,83,53,83,108,103,79,128,65,141,112,144,169},new float[]{118,69,111,85,83,108,129,94,145,84,141,112,144,169}),
new E("Ściąganie wyciągu górnego uchwytem neutralnym","Wyciąg","Plecy • Biceps","Wydech przy ściąganiu.","pulldown",new float[]{110,54,110,76,110,122,128,44,142,15,155,124,155,169},new float[]{110,54,110,76,110,122,136,100,143,72,155,124,155,169}),
new E("Podciąganie na drążku nachwytem","Drążek","Plecy • Biceps","Wydech przy podciąganiu.","hang",new float[]{110,52,110,76,110,120,128,38,143,8,110,148,110,176},new float[]{110,1,110,25,110,70,139,47,143,8,110,106,110,142}),
new E("Uginanie ramion młotkowe","Hantle","Biceps • Przedramiona","Wydech przy unoszeniu.","dumbbell",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{110,25,110,48,110,95,115,78,137,45,110,132,110,169}),
new E("Uginanie ramion ze sztangą","Sztanga","Biceps • Przedramiona","Wydech w górę.","barbell",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{110,25,110,48,110,95,115,78,137,45,110,132,110,169}),
new E("Unoszenie hantli bokiem","Hantle","Barki","Wydech podczas unoszenia.","lateral",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{110,25,110,48,110,95,150,49,189,49,110,132,110,169}),
new E("Unoszenie hantli w przód","Hantle","Barki","Wydech w górę.","dumbbell",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{110,25,110,48,110,95,148,50,184,50,110,132,110,169}),
new E("Szrugsy z hantlami","Hantle","Plecy • Barki","Wydech przy unoszeniu.","dumbbell",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{110,25,110,42,110,95,115,71,115,101,110,132,110,169}),
new E("Wyciskanie żołnierskie","Sztanga","Barki • Triceps","Wydech w górę.","barbell",new float[]{110,25,110,48,110,95,137,68,137,38,110,132,110,169},new float[]{110,25,110,48,110,95,117,21,119,3,110,132,110,169}),
new E("Rozpiętki na maszynie","Maszyny","Klatka • Barki","Wydech przy zbliżaniu.","pecdeck",new float[]{82,30,83,53,83,108,103,79,128,65,141,112,144,169},new float[]{82,30,83,53,83,108,119,64,160,64,141,112,144,169}),
new E("Wyciskanie hantli na ławce skośnej","Hantle","Klatka • Triceps • Barki","Wdech w dół, wydech w górę.","incline",new float[]{63,57,79,75,119,119,98,97,106,68,151,134,160,169},new float[]{63,57,79,75,119,119,90,45,105,13,151,134,160,169}),
new E("Wyciskanie francuskie hantlem siedząc","Hantle","Triceps","Wdech przy opuszczaniu, wydech przy prostowaniu.","dumbbell",new float[]{110,25,110,48,110,95,112,18,88,49,110,132,110,169},new float[]{110,25,110,48,110,95,112,18,113,0,110,132,110,169}),
new E("Wiosłowanie sztangą w opadzie","Sztanga","Plecy • Biceps","Wydech przy przyciąganiu.","barbell",new float[]{150,60,130,73,83,95,130,105,132,137,110,132,110,169},new float[]{150,60,130,73,83,95,99,69,115,103,110,132,110,169}),
new E("Face pull","Wyciąg","Barki • Plecy","Wydech przy przyciąganiu.","facepull",new float[]{100,25,100,48,100,95,135,49,174,49,100,132,100,169},new float[]{100,25,100,48,100,95,129,62,132,30,100,132,100,169}),
new E("Wykroki w tył","Bez sprzętu","Nogi • Pośladki","Wdech w dół, wydech w górę.","lunge",new float[]{110,25,110,48,110,95,115,78,115,108,110,132,110,169},new float[]{116,47,116,70,116,112,126,91,129,115,150,133,150,169}),
new E("Wypychanie nóg na suwnicy","Maszyny","Nogi • Pośladki","Wdech przy opuszczaniu, wydech przy wypychaniu.","legpress",new float[]{52,100,72,115,116,145,89,145,108,153,147,105,180,126},new float[]{52,100,72,115,116,145,89,145,108,153,157,120,199,95}),
new E("Uginanie nóg siedząc na maszynie","Maszyny","Nogi","Wydech przy uginaniu.","legcurl",new float[]{82,30,83,53,83,108,103,79,125,100,141,112,195,112},new float[]{82,30,83,53,83,108,103,79,125,100,141,112,144,165}),
new E("Wspięcia na palce siedząc","Maszyny","Łydki • Nogi","Wydech w górę.","seatedcalf",new float[]{82,30,83,53,83,108,103,79,125,100,141,112,144,169},new float[]{82,25,83,48,83,103,103,74,125,95,141,107,144,159}),
new E("Uginanie nadgarstków podchwytem","Hantle","Przedramiona","Wydech przy zginaniu.","wrist",new float[]{82,30,83,53,83,108,130,100,169,112,141,112,144,169},new float[]{82,30,83,53,83,108,130,100,166,95,141,112,144,169}),
new E("Prostowanie nadgarstków nachwytem","Hantle","Przedramiona","Wydech przy unoszeniu.","wrist",new float[]{82,30,83,53,83,108,130,100,169,112,141,112,144,169},new float[]{82,30,83,53,83,108,130,100,166,95,141,112,144,169}),
new E("Rower stacjonarny","Cardio","Kondycja • Nogi","Naturalny, równy oddech.","bike",new float[]{112,31,112,55,96,109,137,77,164,77,144,119,133,157},new float[]{112,31,112,55,96,109,137,77,164,77,114,142,91,119})
 };
 static final String[] PART={"Wszystkie partie","Brzuch","Pośladki","Plecy","Biceps","Triceps","Przedramiona","Klatka","Barki","Nogi","Łydki","Stabilizacja","Kondycja","Całe ciało"};
 static final String[] GEAR={"Każdy sprzęt","Bez sprzętu","Hantle","Sztanga","Maszyny","Wyciąg","Drążek","Cardio"};
 Spinner pick(LinearLayout l,String[] v){Spinner s=new Spinner(a);s.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,v));s.setMinimumHeight(a.dpSport(44));l.addView(s);return s;}
 void render(LinearLayout body){
 body.addView(a.compact("🏋 Biblioteka ćwiczeń",22,0xfff0f5f6,true));
 body.addView(a.compact("Dom i siłownia • "+ALL.length+" ćwiczeń • animacje offline",12,0xffc7d7d9,false));
 body.addView(a.label("Partia ciała",14));Spinner part=pick(body,PART);
 a.fitness.muscleMap(body,part,PART);
 body.addView(a.label("Sprzęt",14));Spinner gear=pick(body,GEAR);
 EditText search=a.field(body,"Szukaj ćwiczenia",false);
 TextView count=a.compact("",12,0xffc7d7d9,false);body.addView(count);
 LinearLayout list=new LinearLayout(a);list.setOrientation(1);body.addView(list);
 Runnable refresh=()->{list.removeAllViews();String p=PART[Math.max(0,part.getSelectedItemPosition())],g=GEAR[Math.max(0,gear.getSelectedItemPosition())],q=a.catalogNormalize(search.getText().toString());
 for(E e:ALL){if(!p.equals(PART[0])&&!e.m.contains(p))continue;if(!g.equals(GEAR[0])&&!e.g.equals(g))continue;if(!a.catalogMatches(a.catalogNormalize(e.n+" "+e.m+" "+e.g),q))continue;
 LinearLayout card=new LinearLayout(a);card.setOrientation(0);card.setGravity(android.view.Gravity.CENTER_VERTICAL);card.setPadding(a.dpSport(12),a.dpSport(9),a.dpSport(12),a.dpSport(9));card.setBackground(a.sportCard(0xff24343a));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=a.dpSport(6);list.addView(card,cp);
 LinearLayout info=new LinearLayout(a);info.setOrientation(1);card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
 info.addView(a.compact(e.n,16,0xfff1f5f5,true));info.addView(a.compact(e.g+" • "+e.m,12,0xffbed2d3,false));info.addView(a.compact("▶ Pokaż ruch i instrukcję",13,0xffa3e86b,true));
 Motion mini=new Motion(a,e,true);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(a.dpSport(112),a.dpSport(92));mp.leftMargin=a.dpSport(6);card.addView(mini,mp);mini.setBackground(a.sportCard(0xff111c21));mini.setClipToOutline(true);mini.setOnClickListener(v->detail(e));card.setOnClickListener(v->detail(e));}
 count.setText("Liczba ćwiczeń: "+list.getChildCount());if(list.getChildCount()==0)list.addView(a.label("Brak ćwiczeń dla tych filtrów",14));};
 AdapterView.OnItemSelectedListener listen=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> v,View w,int i,long id){refresh.run();}public void onNothingSelected(AdapterView<?> v){}};
 part.setOnItemSelectedListener(listen);gear.setOnItemSelectedListener(listen);
 search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int x,int c,int f){}public void onTextChanged(CharSequence s,int x,int b,int c){refresh.run();}public void afterTextChanged(android.text.Editable e){}});refresh.run();
 }
 void detail(E e){LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(a.dpSport(12),a.dpSport(8),a.dpSport(12),a.dpSport(8));ScrollView sc=new ScrollView(a);sc.addView(l);
 Motion m=new Motion(a,e);l.addView(m,new LinearLayout.LayoutParams(-1,a.dpSport(230)));Button toggle=new Button(a);toggle.setText("Pauza");l.addView(toggle);toggle.setOnClickListener(v->{m.play=!m.play;toggle.setText(m.play?"Pauza":"Odtwórz");m.invalidate();});
 String[] d=ExerciseGuide.get(e.n);
 section(l,"Partie mięśni",e.m);section(l,"Sprzęt",e.g);section(l,"Poziom trudności",d[0]);section(l,"Pozycja startowa",d[1]);
 StringBuilder steps=new StringBuilder();int n=1;for(String s:d[2].split("\\|")){if(steps.length()>0)steps.append("\n");steps.append(n++).append(". ").append(s);}section(l,"Wykonanie krok po kroku",steps.toString());
 section(l,"Oddychanie",d[3]);section(l,"Najczęstsze błędy",d[4]);section(l,"Wskazówka techniczna",e.c);
 a.button(l,"+ Zapisz serię tego ćwiczenia",()->a.fitness.logExercise(e));
 section(l,"Propozycja na początek",d[5]);section(l,"Łatwiejszy wariant",d[6]);section(l,"Trudniejszy wariant",d[7]);
 l.addView(a.label("Animacja poglądowa, nie pełny model anatomiczny. Czerwone obszary wskazują ogólne zaangażowanie mięśni. Zacznij lekko; przerwij przy bólu, zawrotach głowy lub nietypowej duszności. Na siłowni ustaw sprzęt z instruktorem.",12));
 new AlertDialog.Builder(a).setTitle(e.n).setView(sc).setNegativeButton("Zamknij",null).show();}
 void section(LinearLayout l,String title,String content){TextView h=a.compact(title,15,0xffa3e86b,true);h.setPadding(0,a.dpSport(10),0,0);l.addView(h);l.addView(a.label(content,15));}
 static class Motion extends View{
 final E e;final Paint p=new Paint(3);boolean play=true;long last=0;float phase=0;
 final boolean mini;final android.graphics.Rect visible=new android.graphics.Rect();
 Motion(Context c,E e){this(c,e,false);}
 Motion(Context c,E e,boolean mini){super(c);this.e=e;this.mini=mini;setContentDescription("Animacja poglądowa: "+e.n);}
 boolean onScreen(){return isShown()&&getLocalVisibleRect(visible)&&!visible.isEmpty();}
 @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);if(visibility==VISIBLE)invalidate();}
 void muscle(Canvas c,float x,float y,float X,float Y,float w,boolean hot){
 float dx=X-x,dy=Y-y,len=(float)Math.hypot(dx,dy);if(len<0.1f)return;
 c.save();c.translate(x,y);c.rotate((float)Math.toDegrees(Math.atan2(dy,dx)));
 int dark=hot?0xff822b22:0xff566268,light=hot?0xffffa06c:0xffdfe3e4,mid=hot?0xffdd4937:0xffaab4b8;
 p.setShader(new LinearGradient(0,-w/2,0,w/2,new int[]{dark,light,mid,dark},new float[]{0f,0.28f,0.65f,1f},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);
 c.drawOval(-w*0.18f,-w/2,len+w*0.18f,w/2,p);p.setShader(null);
 p.setColor(hot?0x60ffe1c1:0x50ffffff);p.setStrokeWidth(0.7f);c.drawLine(len*0.13f,-w*0.14f,len*0.83f,-w*0.14f,p);c.restore();
 }
 void limb(Canvas c,float[] v,int i,int j,float w,boolean hot){muscle(c,v[2*i],v[2*i+1],v[2*j],v[2*j+1],w,hot);}
 boolean has(String name){return e.m.contains(name);}
 void line(Canvas c,float x,float y,float X,float Y,int color,float w){p.setColor(color);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,X,Y,p);}
 void circle(Canvas c,float x,float y,float r,int color){p.setColor(color);c.drawCircle(x,y,r,p);}
 void rect(Canvas c,float x,float y,float X,float Y,int color){p.setColor(color);c.drawRect(x,y,X,Y,p);}
 void seg(Canvas c,float[] v,int i,int j,int color,float w){line(c,v[i*2],v[i*2+1],v[j*2],v[j*2+1],color,w);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);long now=SystemClock.uptimeMillis();if(last!=0&&play)phase=(phase+Math.min(now-last,80)/3000f)%1f;last=now;float t=(float)((1-Math.cos(phase*2*Math.PI))/2);float[] v=new float[14];for(int i=0;i<14;i++)v[i]=e.s[i]+(e.t[i]-e.s[i])*t;
 c.drawColor(0xff111c21);float scale=Math.min(getWidth()/232f,getHeight()/202f);c.save();c.translate((getWidth()-232*scale)/2,(getHeight()-202*scale)/2);c.scale(scale,scale);c.translate(0,10);
 int metal=0xff667c86,skin=0xffb9c3c6,shirt=0xffaab4b8,shorts=0xff9aa6ab;
 line(c,17,176,215,176,metal,2);
 String k=e.k;
 if(k.equals("hang")){line(c,30,7,200,7,metal,4);line(c,30,7,30,175,metal,4);}
 if(k.equals("seatedbench")||k.equals("crunchmachine")||k.equals("pecdeck")||k.equals("legcurl")||k.equals("seatedcalf")||k.equals("wrist")){int y=k.equals("seatedbench")?130:115;rect(c,60,y,146,y+7,metal);line(c,80,y,80,175,metal,4);}
 if(k.equals("incline")){line(c,42,53,122,125,metal,9);line(c,85,94,85,175,metal,4);line(c,122,125,145,125,metal,8);}
 if(k.equals("facepull")){line(c,202,15,202,175,metal,4);line(c,202,42,v[8],v[9],metal,2);}
 if(k.equals("legpress")){line(c,30,95,116,157,metal,9);line(c,145,160,218,58,metal,4);line(c,v[12]-10,v[13]-18,v[12]+10,v[13]+18,metal,7);}
 if(k.equals("bike")){circle(c,117,145,23,metal);line(c,96,109,117,145,metal,4);line(c,117,145,164,77,metal,4);line(c,148,77,177,77,metal,4);line(c,83,109,106,109,metal,5);}
 if(k.equals("pecdeck")||k.equals("crunchmachine")){line(c,65,48,65,175,metal,4);line(c,65,48,v[8],v[9],metal,2);}
 if(k.equals("legcurl")||k.equals("seatedcalf")){line(c,141,112,v[12],v[13],metal,3);circle(c,v[12],v[13]-7,6,metal);}
 if(k.equals("wall"))rect(c,195,15,201,176,metal);
 if(k.equals("chair")){rect(c,52,123,100,128,metal);line(c,55,128,55,174,metal,4);line(c,96,128,96,174,metal,4);line(c,54,85,54,125,metal,4);}
 if(k.equals("bench")||k.equals("barbench")){rect(c,27,112,137,120,metal);line(c,43,120,43,174,metal,4);line(c,122,120,122,174,metal,4);}
 if(k.equals("rowbench")){rect(c,135,129,203,136,metal);line(c,145,136,145,174,metal,4);line(c,192,136,192,174,metal,4);line(c,145,67,171,91,skin,7);line(c,171,91,171,129,skin,7);}
 if(k.equals("legext")||k.equals("press")||k.equals("cable")||k.equals("pulldown")){int y=k.equals("pulldown")?130:115;rect(c,65,y,133,y+7,metal);line(c,81,y,81,175,metal,5);if(!k.equals("cable"))line(c,67,52,67,y,metal,4);}
 if(k.equals("legext")){line(c,141,112,v[12],v[13],metal,3);circle(c,v[12],v[13]-7,6,metal);}
 if(k.equals("press")||k.equals("cable")||k.equals("pulldown")||k.equals("pushdown")){line(c,203,8,203,175,metal,5);float y=k.equals("cable")?83:k.equals("press")?55:8;line(c,203,y,v[8],v[9],metal,2);}
 if(k.equals("treadmill")){rect(c,30,174,200,181,metal);line(c,193,174,193,83,metal,4);}
 if(k.equals("elliptical")){rect(c,38,174,197,181,metal);circle(c,188,153,16,metal);line(c,188,153,v[12],v[13],metal,3);line(c,188,153,v[8],v[9],metal,3);}
 limb(c,v,1,2,24,has("Plecy")||has("Klatka")||has("Brzuch")||has("Stabilizacja"));
 circle(c,v[4],v[5],9,has("Pośladki")?0xffd44b38:0xff8c9a9e);
 limb(c,v,2,5,17,has("Nogi")||has("Pośladki"));limb(c,v,5,6,12,has("Łydki"));
 if(k.equals("lunge")){line(c,v[4],v[5],83,145,shorts,9);line(c,83,145,56,169,skin,7);line(c,56,169,68,172,skin,5);}
 if(k.equals("treadmill")||k.equals("elliptical")){float x=220-v[10],z=220-v[12];line(c,v[4],v[5],x,v[11],shorts,8);line(c,x,v[11],z,v[13],skin,6);line(c,z,v[13],z+10,v[13],skin,5);}
 limb(c,v,1,3,13,has("Biceps")||has("Triceps")||has("Barki"));limb(c,v,3,4,9,has("Przedramiona"));
 p.setShader(new RadialGradient(v[0]-3,v[1]-4,15,new int[]{0xffedf0f0,0xffabb6b9,0xff556269},null,Shader.TileMode.CLAMP));c.drawOval(v[0]-9,v[1]-12,v[0]+9,v[1]+11,p);p.setShader(null);
 line(c,v[12],v[13],v[12]+11,Math.min(174,v[13]+3),skin,6);
 if(e.g.equals("Hantle")||e.g.equals("Sztanga")){float x=v[8],y=v[9];line(c,x-12,y,x+12,y,metal,4);rect(c,x-15,y-7,x-10,y+7,metal);rect(c,x+10,y-7,x+15,y+7,metal);}
 if(!mini){p.setColor(0xffa6e86a);p.setTextSize(8);c.drawText(java.util.Arrays.equals(e.s,e.t)?"UTRZYMAJ POZYCJĘ":(t<0.5?"POZYCJA WYJŚCIOWA":"FAZA RUCHU"),18,190,p);}c.restore();if(play&&isAttachedToWindow()&&getWindowVisibility()==VISIBLE)postInvalidateDelayed(mini?(onScreen()?66:750):33);}
 }
}
