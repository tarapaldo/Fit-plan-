package pl.fitplan.app;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.util.Base64;
import org.json.*;
import java.util.*;

final class MealGallery {
    static final int PAPER=0xfff3f4ec, INK=0xff203224, GREEN=0xff376e35, MUTED=0xff536457;
    static final String ATLAS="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";
    final MainActivity a;
    Bitmap[] tiles=new Bitmap[31];
    String filter="Wszystkie", query="";
    boolean favorites=false;
    MealGallery(MainActivity activity){a=activity;}
    int dp(int n){return a.dpSport(n);}
    TextView txt(String value,int size,int color,boolean bold){return a.compact(value,size,color,bold);}
    Bitmap photo(int i){
        if(i<0||i>=tiles.length)return null;
        if(tiles[i]!=null)return tiles[i];
        if(i>=6){
            int row=(i-6)/5, first=6+row*5;
            try(java.io.InputStream in=a.getAssets().open("meal_photos/row"+row+".b64");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
                byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
                byte[] raw=Base64.decode(out.toByteArray(),Base64.DEFAULT);
                Bitmap sheet=BitmapFactory.decodeByteArray(raw,0,raw.length);
                if(sheet==null||sheet.getWidth()%5!=0)return null;
                int w=sheet.getWidth()/5;
                for(int j=0;j<5;j++)tiles[first+j]=Bitmap.createBitmap(sheet,j*w,0,w,sheet.getHeight());
            }catch(Exception ignored){}
            return tiles[i];
        }
        try{
            byte[] data=Base64.decode(ATLAS,Base64.DEFAULT);
            Bitmap sheet=BitmapFactory.decodeByteArray(data,0,data.length);
            if(sheet==null)return null;
            int w=sheet.getWidth()/3,h=sheet.getHeight()/2;
            for(int j=0;j<6;j++)tiles[j]=Bitmap.createBitmap(sheet,(j%3)*w,(j/3)*h,w,h);
        }catch(Exception ignored){}
        return tiles[i];
    }
    GradientDrawable rounded(int fill,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));return d;
    }
    final android.util.LruCache<Integer,Bitmap> smallPhotos=new android.util.LruCache<Integer,Bitmap>(32);
    final Set<Integer> missingPhotos=new HashSet<>();
    JSONObject photoCredits;
    Bitmap sharpPhoto(int id,int min){
        if(id<0)return null;
        boolean small=min<=320;
        if(small){Bitmap cached=smallPhotos.get(id);if(cached!=null)return cached;if(missingPhotos.contains(id))return null;}
        try(java.io.InputStream in=a.getAssets().open("meal_photos/"+(small?"thumb":"photo")+id+".webp")){
            Bitmap b=BitmapFactory.decodeStream(in);
            if(b!=null && Math.min(b.getWidth(),b.getHeight())>=min){if(small)smallPhotos.put(id,b);return b;}
            if(b!=null)b.recycle();
        }catch(Exception ignored){}
        if(small)missingPhotos.add(id);
        return null;
    }
    JSONObject credit(int id){
        if(photoCredits==null){
            try(java.io.InputStream in=a.getAssets().open("meal_photos/credits.json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
                byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
                photoCredits=new JSONObject(out.toString("UTF-8"));
            }catch(Exception ignored){photoCredits=new JSONObject();}
        }
        return photoCredits.optJSONObject(String.valueOf(id));
    }
    String mealSymbol(JSONObject t){
        String n=t.optString("name").toLowerCase(Locale.ROOT);
        if(n.contains("wrap")||n.contains("tortill"))return "🌯";
        if(n.contains("sałat"))return "🥗";
        if(n.contains("makaron")||n.contains("tortellini")||n.contains("lasagne")||n.contains("spaghetti"))return "🍝";
        if(n.contains("graham")||n.contains("kanapk"))return "🥪";
        if(n.contains("skyr")||n.contains("owsian")||n.contains("pudding"))return "🥣";
        if(n.contains("ryż"))return "🍚";
        return "🍽";
    }
    View thumb(JSONObject t,int width,int height){
        Bitmap b=sharpPhoto(photoId(t),256);
        if(b==null){
            TextView empty=txt(t.optBoolean("grill")?"🔥":mealSymbol(t),27,GREEN,false);
            empty.setGravity(Gravity.CENTER);
            empty.setBackground(rounded(0xffe6eee0,14));
            empty.setLayoutParams(new LinearLayout.LayoutParams(dp(width),dp(height)));
            empty.setContentDescription("Rodzaj posiłku");
            return empty;
        }
        ImageView image=new ImageView(a);
        image.setImageBitmap(b);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(rounded(PAPER,14));image.setClipToOutline(true);
        image.setLayoutParams(new LinearLayout.LayoutParams(dp(width),dp(height)));
        image.setContentDescription("Zdjęcie ilustracyjne potrawy");
        return image;
    }
    View header(){
        LinearLayout header=new LinearLayout(a);header.setOrientation(1);
        header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(18),dp(10),dp(18),dp(10));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff244d35,0xff427b4d});
        bg.setCornerRadius(dp(20));header.setBackground(bg);
        header.addView(txt("FitPlan",14,0xffd9f5c2,true));
        header.addView(txt("Cześć Łukasz",25,Color.WHITE,true));
        header.addView(txt("Książka kucharska",18,Color.WHITE,true));
        header.addView(txt("Wysokobiałkowe • Redukcja",12,0xffe7f2db,false));
        return header;
    }
    int photoId(JSONObject t){
        if(t.optBoolean("grill"))return -1;
        int explicit=t.optInt("photo",-1);if(explicit>=0)return explicit;
        String n=t.optString("name").toLowerCase(Locale.ROOT);
        if(n.contains("go active")||n.contains("joyfood"))return -1;
        if(n.contains("pudding"))return 27;
        if(n.contains("skyr")&&n.contains("banan")&&!n.contains("tortellini"))return 10;
        if(n.contains("tortellini")){
            if(n.contains("szynk"))return 21;
            if(n.contains("mozzarella")||n.contains("mozzarell"))return 17;
            if(n.contains("skyr")||n.contains("rukol"))return 14;
            return 22;
        }
        if(n.contains("lasagne"))return 20;
        if(n.contains("spaghetti")&&n.contains("bolognese"))return 23;
        if(n.contains("pudding"))return 27;
        if(!n.startsWith("sałatk")&&(n.contains("graham")||n.contains("kanapk"))){
            if(n.contains("makrel"))return 0;
            if(n.contains("łoso"))return 6;
            if(n.contains("tuńczyk"))return 9;
            if(n.contains("kurczak"))return 24;
            if(n.contains("serek")||n.contains("serkiem"))return n.contains("szynk")?25:8;
            if(n.contains("jaj"))return 11;
            if(n.contains("mozzarell"))return n.contains("szynk")?7:26;
        }
        if(n.contains("wrap")||n.contains("tortill"))return n.contains("sałatk")?5:12;
        if(n.contains("sałatk")){
            if(n.contains("tuńczyk")&&n.contains("fasol"))return n.contains("awokado")?18:13;
            if(n.contains("tuńczyk")&&n.contains("jaj"))return 4;
            if(n.contains("mozzarell")&&n.contains("szynk"))return 28;
        }
        if(n.contains("makaron")){
            if(n.contains("pesto")&&n.contains("kurczak"))return 3;
            if(n.contains("tuńczyk")&&n.contains("passat"))return 19;
            if(n.contains("kurczak")&&(n.contains("passat")||n.contains("pomidor")))return 16;
        }
        if(n.contains("kurczak")&&n.contains("ryż")&&n.contains("warzyw"))return 15;
        if(n.contains("skyr")&&n.contains("banan"))return 10;
        return -1;
    }
    String key(JSONObject t){return t.optString("name");}
    boolean favorite(JSONObject t){return a.prefs.getBoolean("mealFavorite:"+key(t),false);}
    TextView chip(String s,boolean selected){
        TextView t=txt(s,13,selected?Color.WHITE:INK,true);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(12),dp(9),dp(12),dp(9));
        t.setBackground(a.sportCard(selected?GREEN:0xffe4e9dc));return t;
    }
    void render(LinearLayout host){
        host.setPadding(dp(3),dp(8),dp(3),dp(6));
        EditText search=new EditText(a);search.setSingleLine(true);search.setTextColor(INK);search.setHintTextColor(MUTED);search.setTextSize(15);search.setHint("Szukaj posiłku lub składnika…");search.setPadding(dp(14),dp(10),dp(12),dp(10));search.setBackground(a.sportCard(Color.WHITE));search.setText(query);host.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        HorizontalScrollView horizontal=new HorizontalScrollView(a);horizontal.setHorizontalScrollBarEnabled(false);
        LinearLayout chips=new LinearLayout(a);chips.setPadding(0,dp(8),0,dp(8));horizontal.addView(chips);host.addView(horizontal);
        LinearLayout results=new LinearLayout(a);results.setOrientation(1);host.addView(results);
        JSONArray all=a.mealTemplates();
        Runnable refresh=()->{
            chips.removeAllViews();
            for(String s:new String[]{"Wszystkie","Grill","Tanie • 30 g+ białka","Proste i tanie","Śniadanie","II śniadanie","Obiad","Kolacja","Do pracy","Ulubione"}){
                TextView c=chip(s,s.equals(filter));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.rightMargin=dp(5);chips.addView(c,p);c.setOnClickListener(v->{filter=s;renderResults(results,all);for(int j=0;j<chips.getChildCount();j++){TextView x=(TextView)chips.getChildAt(j);boolean on=x.getText().toString().equals(filter);x.setTextColor(on?Color.WHITE:INK);x.setBackground(a.sportCard(on?GREEN:0xffe4e9dc));}});
            }renderResults(results,all);
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){query=s.toString();renderResults(results,all);}public void afterTextChanged(Editable e){}});
        refresh.run();
    }
    void renderResults(LinearLayout host,JSONArray all){
        host.removeAllViews();Set<String> seen=new HashSet<>();
        ArrayList<JSONObject> ordered=new ArrayList<>();
        for(int i=0;i<all.length();i++){JSONObject t=all.optJSONObject(i);if(t!=null)ordered.add(t);}
        Collections.sort(ordered,(x,y)->Integer.compare(photoId(x)<0?1:0,photoId(y)<0?1:0));
        for(JSONObject t:ordered){
            boolean work=t.optBoolean("work");
            if(filter.equals("Grill")){if(!t.optBoolean("grill"))continue;}
            else if(filter.equals("Tanie • 30 g+ białka")){
                if(work||!t.optBoolean("budget")||t.optJSONArray("foods")==null||a.templateTotals(t.optJSONArray("foods"))[1]<30)continue;
            }
            else if(filter.equals("Proste i tanie")){if(work||!t.optBoolean("budget"))continue;}
            else if(filter.equals("Do pracy")){if(!work)continue;}
            else if(filter.equals("Ulubione")){if(!favorite(t)||work)continue;}
            else if(work||(!filter.equals("Wszystkie")&&!filter.equals(t.optString("category"))))continue;
            String name=t.optString("name");JSONArray foods=t.optJSONArray("foods");if(foods==null||foods.length()==0)continue;
            StringBuilder desc=new StringBuilder();for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null)continue;if(desc.length()>0)desc.append(", ");desc.append(f.optString("name"));}
            if(!((t.optBoolean("grill")?"grill ":"")+name+" "+desc).toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT)))continue;
            if(!seen.add(name))continue;
            double[] totals=a.templateTotals(foods);
            LinearLayout card=new LinearLayout(a);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(12),dp(12),dp(12),dp(12));card.setBackground(rounded(Color.WHITE,18));card.setElevation(0);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);host.addView(card,lp);
            View image=thumb(t,92,82);card.addView(image);
            LinearLayout col=new LinearLayout(a);col.setOrientation(1);col.setPadding(dp(12),0,0,0);card.addView(col,new LinearLayout.LayoutParams(0,-2,1));
            col.addView(txt(name,15,INK,true));
            if(t.optBoolean("budget"))col.addView(txt(t.optInt("minutes")+" min • "+t.optString("equipment"),12,GREEN,true));
            TextView d=txt(desc.toString(),12,MUTED,false);d.setMaxLines(2);d.setEllipsize(android.text.TextUtils.TruncateAt.END);col.addView(d);
            col.addView(txt(String.format(Locale.US,"%.0f kcal • %.0f g białka",totals[0],totals[1]),12,GREEN,true));
            if(t.optDouble("estimate",0)>0)col.addView(txt("Szacunek • "+SmartShopping.money(t.optDouble("estimate"))+" / porcję",12,MUTED,false));
            LinearLayout controls=new LinearLayout(a);controls.setGravity(Gravity.CENTER_VERTICAL);col.addView(controls);
            TextView heart=chip(favorite(t)?"♥":"♡",false);heart.setContentDescription("Ulubione: "+name);controls.addView(heart);heart.setOnClickListener(v->{a.prefs.edit().putBoolean("mealFavorite:"+key(t),!favorite(t)).apply();renderResults(host,all);});
            TextView swap=chip("⇄ Zamień",true);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,-2);sp.leftMargin=dp(5);controls.addView(swap,sp);swap.setOnClickListener(v->choose(t));
            image.setOnClickListener(v->details(t));col.setOnClickListener(v->details(t));
        }
        if(host.getChildCount()==0)host.addView(txt("Brak pasujących posiłków.",15,MUTED,false));
    }
    void choose(JSONObject t){
        String[] meals={"Śniadanie","II śniadanie","Obiad","Kolacja"};
        String date=a.day;
        new AlertDialog.Builder(a).setTitle("Który posiłek wymienić?").setItems(meals,(dialog,i)->{
            String meal=meals[i];a.load();
            if(t.optBoolean("work")){
                new AlertDialog.Builder(a).setTitle("Posiłek do pracy").setMessage("Sprawdź, czy masz dokładnie ten wariant w zapasie.").setNegativeButton("Anuluj",null).setPositiveButton("Mam ten wariant",(d,w)->confirm(t,date,meal)).show();
            }else confirm(t,date,meal);
        }).setNegativeButton("Anuluj",null).show();
    }
    void confirm(JSONObject t,String date,String meal){
        JSONArray foods=t.optJSONArray("foods");if(foods==null||!date.equals(a.day))return;
        if(a.mealAlreadyEaten(meal)){Toast.makeText(a,"Posiłek zawiera zjedzone produkty. Nie zmieniono danych.",Toast.LENGTH_LONG).show();return;}
        double projected=a.otherPlannedKcal(meal)+a.templateTotals(foods)[0];
        new AlertDialog.Builder(a).setTitle("Wymienić "+meal+"?").setMessage(t.optString("name")+"\nData: "+date+"\nPlan dnia: "+Math.round(projected)+" / "+a.goal+" kcal"+(projected>a.goal?" — ponad cel":"")+"\nGodzina posiłku pozostanie bez zmian.").setNegativeButton("Anuluj",null).setPositiveButton("Wymień",(d,w)->{if(a.replaceWholeMeal(date,meal,foods)){a.tab="Dieta";a.render();}}).show();
    }
    void space(LinearLayout parent,int height){
        parent.addView(new View(a),new LinearLayout.LayoutParams(1,dp(height)));
    }
    void rule(LinearLayout parent){
        View line=new View(a);line.setBackgroundColor(0xffe6ebe3);
        parent.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
    }
    void macro(LinearLayout row,String name,String value){
        LinearLayout tile=new LinearLayout(a);tile.setOrientation(1);
        tile.setGravity(Gravity.CENTER);tile.setPadding(dp(3),dp(11),dp(3),dp(11));
        tile.setBackground(rounded(0xffeaf1e5,12));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),0,dp(2),0);
        row.addView(tile,p);
        TextView amount=txt(value,16,INK,true);amount.setGravity(Gravity.CENTER);tile.addView(amount);
        TextView label=txt(name,11,MUTED,false);label.setGravity(Gravity.CENTER);tile.addView(label);
    }
    void details(JSONObject t){details(t,1);}
    void details(JSONObject t,int portions){
        JSONArray foods=t.optJSONArray("foods");if(foods==null||foods.length()==0)return;
        double[] v=a.templateTotals(foods);for(int i=0;i<v.length;i++)v[i]*=portions;
        Dialog dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout shell=new LinearLayout(a);shell.setOrientation(1);shell.setBackground(rounded(Color.WHITE,24));shell.setClipToOutline(true);
        LinearLayout top=new LinearLayout(a);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(18),dp(12),dp(12),dp(8));
        TextView label=txt("SZCZEGÓŁY POSIŁKU",12,GREEN,true);top.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        TextView close=txt("×",26,INK,false);close.setGravity(Gravity.CENTER);close.setContentDescription("Zamknij");
        top.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));close.setOnClickListener(w->dialog.dismiss());shell.addView(top);
        ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content=new LinearLayout(a);content.setOrientation(1);content.setPadding(dp(18),0,dp(18),dp(16));
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView title=txt(t.optString("name"),24,INK,true);title.setLineSpacing(dp(2),1f);content.addView(title);
        space(content,8);
        String category=t.optString("category");if(t.optBoolean("work"))category="Do pracy";
        if(!category.isEmpty()){TextView subtitle=txt(category,13,MUTED,false);content.addView(subtitle);space(content,12);}
        if(t.optBoolean("budget")){
            content.addView(txt("Bez piekarnika • "+t.optString("equipment"),14,GREEN,true));
        }
        if(t.optString("inspiration").startsWith("https://centrumrespo.pl/przepisy/")){
            TextView source=txt("Inspiracja z Centrum Respo ↗",13,MUTED,false);
            source.setPadding(0,dp(8),0,dp(8));
            source.setOnClickListener(view->{
                String url=t.optString("inspiration");
                if(!url.startsWith("https://centrumrespo.pl/przepisy/"))return;
                try{a.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)));}
                catch(android.content.ActivityNotFoundException ex){Toast.makeText(a,"Brak przeglądarki",Toast.LENGTH_SHORT).show();}
            });
            content.addView(source);
        }
        int minutes=t.optInt("minutes",0);String difficulty=t.optString("difficulty");
        if(minutes>0){content.addView(txt("◷  około "+minutes+" min  •  "+difficulty,14,GREEN,true));space(content,12);}
        Bitmap b=sharpPhoto(photoId(t),640);
        if(b!=null){
            ImageView image=new ImageView(a);image.setImageBitmap(b);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackground(rounded(PAPER,16));image.setClipToOutline(true);image.setContentDescription("Zdjęcie ilustracyjne potrawy");
            content.addView(image,new LinearLayout.LayoutParams(-1,dp(220)));space(content,12);
        }
        LinearLayout calories=new LinearLayout(a);calories.setGravity(Gravity.CENTER_VERTICAL);calories.setPadding(dp(14),dp(12),dp(14),dp(12));calories.setBackground(rounded(0xffe3eedb,16));
        calories.addView(txt(String.format(Locale.US,"%.0f kcal",v[0]),26,GREEN,true),new LinearLayout.LayoutParams(0,-2,1));
        calories.addView(txt(portions==1?"1 porcja":portions+" porcje",13,MUTED,false));content.addView(calories);
        space(content,8);
        LinearLayout macros=new LinearLayout(a);content.addView(macros,new LinearLayout.LayoutParams(-1,-2));
        macro(macros,"Białko",String.format(Locale.US,"%.1f g",v[1]));macro(macros,"Węglowodany",String.format(Locale.US,"%.1f g",v[2]));macro(macros,"Tłuszcze",String.format(Locale.US,"%.1f g",v[3]));
        space(content,16);
        LinearLayout portionRow=new LinearLayout(a);portionRow.setGravity(Gravity.CENTER_VERTICAL);
        portionRow.addView(txt("Liczba porcji",16,INK,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView minus=chip("−",false),plus=chip("+",true);minus.setContentDescription("Mniej porcji");plus.setContentDescription("Więcej porcji");
        portionRow.addView(minus,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView count=txt(String.valueOf(portions),19,INK,true);count.setGravity(Gravity.CENTER);portionRow.addView(count,new LinearLayout.LayoutParams(dp(48),dp(48)));
        portionRow.addView(plus,new LinearLayout.LayoutParams(dp(48),dp(48)));
        minus.setEnabled(portions>1);minus.setAlpha(portions>1?1f:.4f);plus.setEnabled(portions<8);plus.setAlpha(portions<8?1f:.4f);
        minus.setOnClickListener(w->{if(portions>1){dialog.dismiss();details(t,portions-1);}});plus.setOnClickListener(w->{if(portions<8){dialog.dismiss();details(t,portions+1);}});content.addView(portionRow);
        double cost=a.smartShopping.recipeCost(foods,portions);
        if(cost<0 && t.optDouble("estimate",0)>0){
            content.addView(txt("Orientacyjny koszt składników: "+SmartShopping.money(t.optDouble("estimate")*portions)+" (przykładowe ceny za zużyte ilości)",13,MUTED,false));
        }else content.addView(txt(cost>=0?"Szacunkowy koszt składników: "+SmartShopping.money(cost):"Koszt: uzupełnij ceny składników w zakupach",13,MUTED,false));
        space(content,8);content.addView(txt("Składniki",19,INK,true));space(content,6);
        for(int i=0;i<foods.length();i++){
            JSONObject f=foods.optJSONObject(i);if(f==null)continue;
            LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(11),0,dp(11));
            TextView name=txt(f.optString("name"),15,INK,false);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            TextView amount=txt(SmartShopping.num(f.optDouble("g",0)*portions)+" "+f.optString("unit","g"),14,GREEN,true);amount.setPadding(dp(10),0,0,0);row.addView(amount,new LinearLayout.LayoutParams(-2,-2));
            content.addView(row);rule(content);
        }
        String prep=t.optString("prep").trim();
        JSONArray steps=t.optJSONArray("steps");
        if(steps!=null&&steps.length()>0){
            space(content,22);content.addView(txt("Przygotowanie krok po kroku",19,INK,true));space(content,8);
            for(int i=0;i<steps.length();i++){LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.TOP);TextView number=txt(String.valueOf(i+1),15,Color.WHITE,true);number.setGravity(Gravity.CENTER);number.setBackground(rounded(GREEN,12));row.addView(number,new LinearLayout.LayoutParams(dp(32),dp(32)));TextView instructions=txt(steps.optString(i),15,INK,false);instructions.setPadding(dp(10),0,0,dp(12));instructions.setLineSpacing(dp(3),1f);row.addView(instructions,new LinearLayout.LayoutParams(0,-2,1));content.addView(row);}
        }else if(!prep.isEmpty()){space(content,22);content.addView(txt("Przygotowanie",19,INK,true));space(content,8);TextView instructions=txt(prep,15,INK,false);instructions.setLineSpacing(dp(4),1f);content.addView(instructions);}
        space(content,18);content.addView(txt(b!=null?"Zdjęcie ilustracyjne. Wartości odżywcze orientacyjne.":"Wartości odżywcze orientacyjne.",12,MUTED,false));
        if(b!=null){
            if(t.optInt("photo",-1)>=1000)content.addView(txt("Ilustracja wygenerowana przez AI",11,MUTED,false));
            JSONObject c=credit(photoId(t));
            if(c!=null){
                TextView attribution=txt(c.optString("title")+" • "+c.optString("artist")+" • "+c.optString("license")+" • kadrowanie i zmiana rozmiaru",11,MUTED,false);
                attribution.setPadding(0,dp(8),0,dp(4));content.addView(attribution);
                TextView source=txt("Źródło zdjęcia i licencja",12,GREEN,true);content.addView(source);
                source.setOnClickListener(w->{try{a.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(c.optString("source"))));}catch(Exception ignored){}});
                String licenseUrl=c.optString("licenseUrl");
                if(!licenseUrl.isEmpty()){TextView license=txt(licenseUrl,11,MUTED,false);content.addView(license);}
            }
        }
        LinearLayout footer=new LinearLayout(a);footer.setOrientation(1);footer.setPadding(dp(18),dp(10),dp(18),dp(16));rule(shell);
        TextView swap=txt("⇄  Zamień posiłek",16,Color.WHITE,true);swap.setGravity(Gravity.CENTER);swap.setBackground(rounded(GREEN,16));
        TextView shop=txt("+  Dodaj składniki do zakupów",15,GREEN,true);shop.setGravity(Gravity.CENTER);shop.setBackground(rounded(0xffe6eee0,14));footer.addView(shop,new LinearLayout.LayoutParams(-1,dp(48)));shop.setOnClickListener(w->a.smartShopping.addRecipe(foods,portions));space(footer,6);
        footer.addView(swap,new LinearLayout.LayoutParams(-1,dp(52)));swap.setText("⇄  Zamień posiłek (1 porcja)");swap.setOnClickListener(w->{dialog.dismiss();choose(t);});shell.addView(footer);
        dialog.setContentView(shell);dialog.show();
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.5f);
            android.util.DisplayMetrics metrics=a.getResources().getDisplayMetrics();
            android.graphics.Rect visible=new android.graphics.Rect();a.getWindow().getDecorView().getWindowVisibleDisplayFrame(visible);
            int available=visible.height()>0?visible.height():metrics.heightPixels;
            int width=Math.min(metrics.widthPixels-dp(24),dp(520));
            window.setLayout(Math.max(dp(240),width),Math.min((int)(available*.90f),dp(760)));
        }
    }
}
