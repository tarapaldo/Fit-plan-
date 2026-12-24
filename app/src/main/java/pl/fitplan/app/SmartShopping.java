package pl.fitplan.app;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

final class SmartShopping {
    final MainActivity a;
    static final int PAPER=0xff1d292b, TEXT=0xffedf5ef, MUTED=0xffb8c9c0, GREEN=0xffa4ef83;
    static final String[] STORES={"Do wyboru","Biedronka","Kaufland","Inny sklep"};
    String filter="Wszystkie";
    boolean hideDone=false;
    SmartShopping(MainActivity a){this.a=a;}
    int dp(int n){return a.dpSport(n);}
    TextView text(String s,int size,int color,boolean bold){return a.compact(s,size,color,bold);}
    GradientDrawable bg(int color,int radius){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(radius));return b;}
    LinearLayout column(){LinearLayout l=new LinearLayout(a);l.setOrientation(1);return l;}
    void gap(LinearLayout l,int n){l.addView(new View(a),new LinearLayout.LayoutParams(1,dp(n)));}
    void action(LinearLayout l,String title,Runnable run){TextView b=text(title,14,GREEN,true);b.setGravity(Gravity.CENTER);b.setBackground(bg(0xff30473a,12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.setMargins(0,dp(4),0,dp(4));l.addView(b,p);b.setOnClickListener(v->run.run());}
    JSONArray read(){try{return new JSONArray(a.prefs.getString("shopping","[]"));}catch(Exception e){return new JSONArray();}}
    JSONObject prices(){try{return new JSONObject(a.prefs.getString("shoppingPrices","{}"));}catch(Exception e){return new JSONObject();}}
    void persist(JSONArray rows){a.prefs.edit().putString("shopping",rows.toString()).apply();}
    void save(JSONArray rows){persist(rows);a.render();}
    static String key(JSONObject f){return f.optString("name").trim().toLowerCase(Locale.ROOT)+"|"+f.optString("unit","g").toLowerCase(Locale.ROOT);}
    static String num(double n){return java.math.BigDecimal.valueOf(Double.isFinite(n)?n:0).setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();}
    static String money(double n){return String.format(new Locale("pl","PL"),"%.2f zł",n);}
    static String unit(JSONObject f){return f.optString("unit","g");}
    static boolean graham(JSONObject f){return f.optString("name").toLowerCase(Locale.ROOT).contains("grahamk");}
    static boolean avocado(JSONObject f){return FlyerDeals.plainAvocado(f.optString("name"));}
    // Shopping uses whole fruit; meal grams are edible-portion estimates, not actual fruit weights.
    static double pieceWeight(JSONObject f){return !unit(f).equals("g")?0:graham(f)?73.0:avocado(f)?150.0:0;}
    static String buyLabel(JSONObject f,double q){double weight=pieceWeight(f);return weight>0?num(Math.ceil(Math.max(0,q)/weight-1e-9))+" szt.":num(q)+" "+unit(f);}
    static String stockLabel(JSONObject f,double q){double weight=pieceWeight(f);return weight>0?num(q/weight)+" szt.":num(q)+" "+unit(f);}
    static String entryQuantity(JSONObject f,double q){double weight=pieceWeight(f);return num(weight>0?q/weight:q);}
    static boolean measured(JSONObject f){return f.has("g")||f.has("sources");}
    static double amount(JSONObject f){
        double q=Math.max(0,f.optDouble("g",0));JSONObject days=f.optJSONObject("sources");
        if(days!=null){Iterator<String> it=days.keys();while(it.hasNext())q+=Math.max(0,days.optDouble(it.next(),0));}
        return q;
    }
    double needed(JSONObject f){return measured(f)?Math.max(0,amount(f)-a.pantry.available(f)):1;}
    double price(JSONObject f){return f.optDouble("price",prices().optDouble(key(f),-1));}
    // Budget-only defaults, not observations or store offers. Never persist as actual prices.
    static double budgetRate(JSONObject f){
        String n=FlyerDeals.normalize(f.optString("name")), u=unit(f);
        if(graham(f))return pieceWeight(f)>0?0.95*1000/73:u.equals("szt.")?0.95:-1;
        if(!measured(f))u="szt.";
        if(u.equals("ml")){
            if(n.contains(" mleko "))return 4.0;
            if(n.contains(" oliwa "))return 40.0;
            if(n.contains(" woda "))return 1.5;
            if(n.contains(" sok "))return 6.0;
            if(n.contains(" energy ")||n.contains(" napoj "))return 8.0;
            if(n.contains(" piwo "))return 7.0;
            if(n.contains(" kefir ")||n.contains(" maslank"))return 5.0;
            return -1;
        }
        if(u.equals("szt.")&&(n.contains(" jajko ")||n.contains(" jajka ")||n.contains(" jaja ")))return 1.0;
        if(avocado(f))return u.equals("g")?4.5*1000/150:u.equals("szt.")?4.5:-1;
        // Offline reference estimates only; pieces mean a typical unit or retail package.
        if(n.contains(" ser zolty"))return u.equals("g")?30.0:u.equals("szt.")?7.5: -1;
        if(n.contains(" sera zoltego"))return u.equals("g")?30.0:u.equals("szt.")?7.5: -1;
        if(n.contains(" ser w plastrach"))return u.equals("g")?30.0:u.equals("szt.")?7.5: -1;
        if(n.contains(" goud"))return u.equals("g")?30.0:u.equals("szt.")?7.5: -1;
        if(n.contains(" edam"))return u.equals("g")?30.0:u.equals("szt.")?7.5: -1;
        if(n.contains(" cheddar"))return u.equals("g")?45.0:u.equals("szt.")?9: -1;
        if(n.contains(" maasdamer"))return u.equals("g")?35.0:u.equals("szt.")?8: -1;
        if(n.contains(" ser feta"))return u.equals("g")?40.0:u.equals("szt.")?8: -1;
        if(n.contains(" ser topion"))return u.equals("g")?40.0:u.equals("szt.")?4: -1;
        if(n.contains(" maslo"))return u.equals("g")?40.0:u.equals("szt.")?8: -1;
        if(n.contains(" smietan"))return u.equals("g")?20.0:u.equals("szt.")?4: -1;
        if(n.contains(" kefir"))return u.equals("g")?7.0:u.equals("szt.")?4: -1;
        if(n.contains(" maslank"))return u.equals("g")?6.0:u.equals("szt.")?4: -1;
        if(n.contains(" serek wiejski"))return u.equals("g")?16.0:u.equals("szt.")?3.5: -1;
        if(n.contains(" mozzarell"))return u.equals("g")?30.0:u.equals("szt.")?4.5: -1;
        if(n.contains(" burrat"))return u.equals("g")?65.0:u.equals("szt.")?8: -1;
        if(n.contains(" skyr"))return u.equals("g")?20.0:u.equals("szt.")?3.5: -1;
        if(n.contains(" jogurt"))return u.equals("g")?16.0:u.equals("szt.")?3: -1;
        if(n.contains(" twarog"))return u.equals("g")?24.0:u.equals("szt.")?5: -1;
        if(n.contains(" mleko"))return u.equals("g")?4.0:u.equals("szt.")?4: -1;
        if(n.contains(" tortellini"))return u.equals("g")?40.0:u.equals("szt.")?12: -1;
        if(n.contains(" hummus"))return u.equals("g")?25.0:u.equals("szt.")?5: -1;
        if(n.contains(" pesto"))return u.equals("g")?65.0:u.equals("szt.")?7: -1;
        if(n.contains(" ogorek konserw"))return u.equals("g")?12.0:u.equals("szt.")?9: -1;
        if(n.contains(" pomidor"))return u.equals("g")?12.0:u.equals("szt.")?2: -1;
        if(n.contains(" papryk"))return u.equals("g")?15.0:u.equals("szt.")?3: -1;
        if(n.contains(" ogorek"))return u.equals("g")?10.0:u.equals("szt.")?3: -1;
        if(n.contains(" banan"))return u.equals("g")?7.0:u.equals("szt.")?1.5: -1;
        if(n.contains(" jabl"))return u.equals("g")?5.0:u.equals("szt.")?1.5: -1;
        if(n.contains(" ziemniak"))return u.equals("g")?3.0:u.equals("szt.")?1: -1;
        if(n.contains(" cebul"))return u.equals("g")?4.0:u.equals("szt.")?1: -1;
        if(n.contains(" brokul"))return u.equals("g")?12.0:u.equals("szt.")?6: -1;
        if(n.contains(" rukol"))return u.equals("g")?55.0:u.equals("szt.")?5: -1;
        if(n.contains(" salat"))return u.equals("g")?18.0:u.equals("szt.")?5: -1;
        if(n.contains(" szpinak"))return u.equals("g")?30.0:u.equals("szt.")?6: -1;
        if(n.contains(" piers z kurczaka"))return u.equals("g")?25.0:u.equals("szt.")?12: -1;
        if(n.contains(" filet z kurczaka"))return u.equals("g")?25.0:u.equals("szt.")?12: -1;
        if(n.contains(" szynk"))return u.equals("g")?40.0:u.equals("szt.")?6: -1;
        if(n.contains(" losos"))return u.equals("g")?65.0:u.equals("szt.")?14: -1;
        if(n.contains(" tunczyk"))return u.equals("g")?45.0:u.equals("szt.")?7: -1;
        if(n.contains(" makrel"))return u.equals("g")?30.0:u.equals("szt.")?8: -1;
        if(n.contains(" ryz"))return u.equals("g")?9.0:u.equals("szt.")?5: -1;
        if(n.contains(" makaron"))return u.equals("g")?10.0:u.equals("szt.")?5: -1;
        if(n.contains(" kasz"))return u.equals("g")?10.0:u.equals("szt.")?6: -1;
        if(n.contains(" platki"))return u.equals("g")?9.0:u.equals("szt.")?6: -1;
        if(n.contains(" oliwki"))return u.equals("g")?35.0:u.equals("szt.")?8: -1;
        if(n.contains(" orzech"))return u.equals("g")?55.0:u.equals("szt.")?7: -1;
        if(n.contains(" passat"))return u.equals("g")?8.0:u.equals("szt.")?5: -1;
        if(n.contains(" chleb"))return u.equals("g")?12.0:u.equals("szt.")?6: -1;
        if(n.contains(" bulka"))return u.equals("g")?13.0:u.equals("szt.")?1: -1;
        if(n.contains(" tortilla"))return u.equals("g")?20.0:u.equals("szt.")?6: -1;
        if(n.contains(" oliwa"))return u.equals("g")?45.0:u.equals("szt.")?25: -1;
        if(n.contains(" kawa"))return u.equals("g")?80.0:u.equals("szt.")?25: -1;
        if(n.contains(" herbat"))return u.equals("g")?100.0:u.equals("szt.")?8: -1;
        if(n.contains(" woda"))return u.equals("g")?-1.0:u.equals("szt.")?2: -1;
        if(n.contains(" sok"))return u.equals("g")?-1.0:u.equals("szt.")?6: -1;
        if(n.contains(" piwo"))return u.equals("g")?-1.0:u.equals("szt.")?4: -1;
        if(n.contains(" energy"))return u.equals("g")?-1.0:u.equals("szt.")?4: -1;
        if(n.contains(" black"))return u.equals("g")?-1.0:u.equals("szt.")?4: -1;
        if(n.contains(" joy"))return u.equals("g")?32.0:u.equals("szt.")?13: -1;
        if(n.contains(" lasagn"))return u.equals("g")?28.0:u.equals("szt.")?12: -1;
        if(n.contains(" czekolad"))return u.equals("g")?60.0:u.equals("szt.")?6: -1;
        if(n.contains(" fasol"))return u.equals("g")?12.0:u.equals("szt.")?5: -1;
        if(n.contains(" kukurydz"))return u.equals("g")?12.0:u.equals("szt.")?4: -1;
        if(n.contains(" cukier"))return u.equals("g")?4.0:u.equals("szt.")?4: -1;
        if(n.contains(" maka"))return u.equals("g")?4.0:u.equals("szt.")?4: -1;
        if(n.contains(" sol"))return u.equals("g")?3.0:u.equals("szt.")?3: -1;
        if(n.contains(" marchew"))return u.equals("g")?4.0:u.equals("szt.")?1: -1;
        if(n.contains(" gruszk"))return u.equals("g")?8.0:u.equals("szt.")?2: -1;
        if(n.contains(" cytryn"))return u.equals("g")?12.0:u.equals("szt.")?2: -1;
        if(n.contains(" pomarancz"))return u.equals("g")?9.0:u.equals("szt.")?2: -1;
        if(n.contains(" mandaryn"))return u.equals("g")?10.0:u.equals("szt.")?1.5: -1;
        if(n.contains(" winogron"))return u.equals("g")?15.0:u.equals("szt.")?9: -1;
        if(n.contains(" truskawk"))return u.equals("g")?20.0:u.equals("szt.")?10: -1;
        if(n.contains(" borowk"))return u.equals("g")?40.0:u.equals("szt.")?9: -1;
        if(n.contains(" miod"))return u.equals("g")?36.0:u.equals("szt.")?18: -1;
        if(n.contains(" dzem"))return u.equals("g")?22.0:u.equals("szt.")?8: -1;
        if(n.contains(" musztard"))return u.equals("g")?18.0:u.equals("szt.")?4: -1;
        if(n.contains(" ketchup"))return u.equals("g")?15.0:u.equals("szt.")?7: -1;
        if(n.contains(" majonez"))return u.equals("g")?28.0:u.equals("szt.")?9: -1;
        return -1;
    }
    String displayUnit(JSONObject f){return pieceWeight(f)>0||!measured(f)?"szt.":unit(f).equals("g")?"kg":unit(f).equals("ml")?"l":unit(f);}
    double displayRate(JSONObject f,double rate){return pieceWeight(f)>0?rate*pieceWeight(f)/1000:rate;}
    String barcode(JSONObject f){
        String code=f.optString("barcode");if(code.matches("[0-9]{8,14}"))return code;
        JSONObject stock=(snapshotStock==null?a.pantry.stock():snapshotStock).optJSONObject(key(f));return stock==null?"":stock.optString("barcode");
    }
    static String categoryTag(JSONObject f){
        String n=FlyerDeals.normalize(f.optString("name")).trim();
        switch(n){
            case "pomidor":case "pomidory":return "en:tomatoes";
            case "banan":case "banany":return "en:bananas";
            case "jablko":case "jablka":return "en:apples";
            case "ziemniak":case "ziemniaki":return "en:potatoes";
            case "cebula":return "en:onions";
            case "ogorek":case "ogorki":return "en:cucumbers";
            case "awokado":return "en:avocados";
            case "brokul":case "brokuly":return "en:broccoli";
            default:return "";
        }
    }
    static Set<String> priceTokens(String name){
        String n=FlyerDeals.normalize(name).trim();return new HashSet<>(Arrays.asList(n.split(" +")));
    }
    static boolean samePriceVariant(String query,String name,String brand,String quantity){
        if(query.trim().isEmpty()||name.trim().isEmpty())return false;
        Set<String> q=priceTokens(query);
        // Every variant token (including percentages, package size and brand) must match.
        // Never substitute a different flavour or strength. Only exact name or name + metadata.
        // Generic cheese is a category query; actual candidate identity is shown separately.
        String generic=FlyerDeals.normalize(query).trim(), candidate=FlyerDeals.normalize(name);
        if(generic.equals("ser zolty")&&(candidate.contains(" ser zolty ")||candidate.contains(" gouda ")||candidate.contains(" edam ")||candidate.contains(" cheddar ")||candidate.contains(" maasdamer ")))return true;
        return q.equals(priceTokens(name))||q.equals(priceTokens(name+" "+brand))||
            q.equals(priceTokens(name+" "+quantity))||q.equals(priceTokens(name+" "+brand+" "+quantity));
    }
    String observationKey(JSONObject f){
        String code=barcode(f);if(code.matches("[0-9]{8,14}"))return code;
        String cat=categoryTag(f);if(!cat.isEmpty())return "category:"+cat;
        return "name:"+FlyerDeals.normalize(f.optString("name")).trim();
    }
    JSONArray lookupByName(String name)throws Exception{
        JSONArray result=new JSONArray();
        String url="https://pl.openfoodfacts.org/cgi/search.pl?search_terms="+Pantry.enc(name)+"&search_simple=1&action=process&json=1&page_size=30&fields=code,product_name,product_name_pl,brands,quantity";
        JSONArray products=Pantry.fetch(url).optJSONArray("products");
        if(products==null)throw new java.io.IOException("no product search response");
        LinkedHashMap<String,String> variants=new LinkedHashMap<>();
        for(int i=0;i<products.length();i++){
            JSONObject p=products.optJSONObject(i);if(p==null)continue;
            String code=p.optString("code"),title=p.optString("product_name_pl",p.optString("product_name")),brand=p.optString("brands"),qty=p.optString("quantity");
            if(title.trim().isEmpty())title=p.optString("product_name");
            if(!code.matches("[0-9]{8,14}")||!samePriceVariant(name,title,brand,qty))continue;
            variants.put(code,(title+" "+brand+" "+qty).trim());
        }
        // Display candidates with their actual identity; never save an inferred EAN as the user's own product.
        int checked=0;boolean success=false;
        for(Map.Entry<String,String> entry:variants.entrySet()){
            if(checked++>=3)break;
            try{
                JSONArray records=a.pantry.observed(entry.getKey());success=true;
                for(int j=0;j<records.length();j++){JSONObject record=records.optJSONObject(j);if(record!=null){record.put("variant",entry.getValue());result.put(record);}}
            }catch(Exception ignored){}
        }
        if(!variants.isEmpty()&&!success)throw new java.io.IOException("no price response");
        return result;
    }
    static String observedSuffix(String per){
        if(per.equalsIgnoreCase("KILOGRAM")||per.equalsIgnoreCase("kg"))return "/kg";
        if(per.equalsIgnoreCase("LITER")||per.equalsIgnoreCase("l"))return "/l";
        if(per.equalsIgnoreCase("UNIT")||per.equalsIgnoreCase("PIECE"))return "/szt.";
        return " (jednostka niepotwierdzona)";
    }
    ArrayList<JSONObject> validObserved(JSONObject f){
        String k=observationKey(f);
        JSONObject cached=(snapshotOffers==null?a.pantry.data(Pantry.OFFERS):snapshotOffers).optJSONObject(k);JSONArray ar=cached==null?null:cached.optJSONArray("records");
        ArrayList<JSONObject> valid=new ArrayList<>();
        if(ar==null)return valid;
        for(int i=0;i<ar.length();i++){
            JSONObject p=ar.optJSONObject(i);if(p==null)continue;
            String store=p.optString("store"),date=p.optString("date");
            String variant=p.optString("variant");
            if(avocado(f)){
                if(!variant.trim().isEmpty()&&!FlyerDeals.plainAvocado(variant))continue;
                if(!observedSuffix(p.optString("per")).equals("/szt."))continue;
                if(!variant.trim().isEmpty()&&!FlyerDeals.singleAvocado(variant))continue;
            }
            if(!variant.trim().isEmpty()&&FlyerDeals.compositeTitle(variant)&&!FlyerDeals.compositeTitle(f.optString("name")))continue;
            double rate=p.optDouble("price",-1);if(!Double.isFinite(rate)||rate<=0||(!store.equals("Biedronka")&&!store.equals("Kaufland")))continue;
            try{java.time.LocalDate d=java.time.LocalDate.parse(date);if(d.isBefore(java.time.LocalDate.now().minusDays(90))||d.isAfter(java.time.LocalDate.now()))continue;}catch(Exception ex){continue;}
            valid.add(p);
        }
        String preferred=f.optString("shop","Do wyboru");
        valid.sort((x,y)->{
            int cmp=Boolean.compare(x.optBoolean("discount")&&!x.has("regular"),y.optBoolean("discount")&&!y.has("regular"));
            if(cmp!=0)return cmp;
            String first=preferred.equals("Do wyboru")?"Biedronka":preferred;
            cmp=Boolean.compare(!first.equals(x.optString("store")),!first.equals(y.optString("store")));
            return cmp!=0?cmp:y.optString("date").compareTo(x.optString("date"));
        });
        return valid;
    }
    double observedRegularRate(JSONObject f){return observedRegularRate(f,validObserved(f));}
    double observedRegularRate(JSONObject f,ArrayList<JSONObject> valid){
        String wanted=measured(f)?unit(f):"szt.", preferred=f.optString("shop","Do wyboru");
        if(preferred.equals("Inny sklep"))return -1;
        for(JSONObject p:valid){
            if(!preferred.equals("Do wyboru")&&!preferred.equals(p.optString("store")))continue;
            String suffix=observedSuffix(p.optString("per"));
            if(!suffix.equals(avocado(f)?"/szt.":wanted.equals("g")?"/kg":wanted.equals("ml")?"/l":"/szt."))continue;
            double r=p.optBoolean("discount")?p.optDouble("regular",-1):p.optDouble("price",-1);
            if(Double.isFinite(r)&&r>0&&(!p.optBoolean("discount")||r>=p.optDouble("price")))return avocado(f)&&pieceWeight(f)>0?r*1000/pieceWeight(f):r;
        }
        return -1;
    }
    boolean attachObserved(LinearLayout col,JSONObject f){
        return attachObserved(col,validObserved(f));
    }
    boolean attachObserved(LinearLayout col,ArrayList<JSONObject> valid){
        HashSet<String> seen=new HashSet<>();int shown=0;
        for(JSONObject p:valid){
            String store=p.optString("store"),variant=p.optString("variant"),date=p.optString("date"),per=p.optString("per");
            boolean discount=p.optBoolean("discount");
            if(!seen.add(store+"|"+variant+"|"+per+"|"+discount))continue;
            String suffix=observedSuffix(per);
            col.addView(text(money(p.optDouble("price"))+suffix,17,discount?GREEN:TEXT,true));
            col.addView(text(store+" • "+(discount?"odnotowana promocja":"odnotowana cena regularna")+" • "+date,11,MUTED,false));
            if(!variant.isEmpty())col.addView(text(variant,12,MUTED,false));
            double regular=p.optDouble("regular",-1);
            if(discount&&Double.isFinite(regular)&&regular>=p.optDouble("price")){
                col.addView(text(money(regular)+suffix+" • cena bez rabatu wg źródła",13,TEXT,false));
            }
            if(++shown>=4)break;
        }
        return shown>0;
    }
    boolean pricesLoading=false;
    final HashSet<String> attemptedPrices=new HashSet<>();
    long lastNameSearch=0;
    String attemptedDay="";
    void refreshObserved(JSONArray rows,boolean manual){
        refreshObserved(rows,manual,null);
    }
    void refreshObserved(JSONArray rows,boolean manual,Prepared prepared){
        if(pricesLoading)return;
        JSONObject cache=prepared==null?a.pantry.data(Pantry.OFFERS):prepared.offers;
        LinkedHashMap<String,String> requests=new LinkedHashMap<>();
        String today=java.time.LocalDate.now().toString();
        if(manual||!today.equals(attemptedDay)){attemptedPrices.clear();attemptedDay=today;}
        for(int i=0;i<rows.length()&&requests.size()<8;i++){
            JSONObject f=rows.optJSONObject(i);if(f==null||f.optBoolean("done")||(prepared==null?needed(f):prepared.items[i].need)<=0)continue;
            String k=prepared==null?observationKey(f):prepared.items[i].lookup,name=f.optString("name").trim();
            if(name.isEmpty()||attemptedPrices.contains(k))continue;
            JSONObject old=cache.optJSONObject(k);if(!manual&&old!=null&&today.equals(old.optString("checked")))continue;
            requests.put(k,name);
        }
        if(requests.isEmpty())return;
        pricesLoading=true;attemptedPrices.addAll(requests.keySet());
        new Thread(()->{
            JSONObject updates=new JSONObject();
            for(Map.Entry<String,String> entry:requests.entrySet())try{
                String k=entry.getKey();JSONArray records;
                if(k.startsWith("category:"))records=a.pantry.observedBy("category_tag",k.substring(9));
                else if(k.startsWith("name:")){
                    long wait=6500-(android.os.SystemClock.elapsedRealtime()-lastNameSearch);
                    if(wait>0)android.os.SystemClock.sleep(wait);
                    lastNameSearch=android.os.SystemClock.elapsedRealtime();
                    records=lookupByName(entry.getValue());
                }else records=a.pantry.observed(k);
                updates.put(k,new JSONObject().put("checked",java.time.LocalDate.now().toString()).put("records",records));
            }catch(Exception ignored){}
            a.runOnUiThread(()->{
                pricesLoading=false;
                JSONObject all=a.pantry.data(Pantry.OFFERS);Iterator<String> it=updates.keys();
                while(it.hasNext()){String k=it.next();try{all.put(k,updates.get(k));}catch(Exception ignored){}}
                a.pantry.save(Pantry.OFFERS,all);
                if(!a.isDestroyed()&&!a.isFinishing()&&"Zakupy".equals(a.tab))a.render();
            });
        }).start();
    }
    static double cost(double quantity,String u,double rate){return rate*quantity/(u.equals("g")||u.equals("ml")?1000:1);}
    double automaticRate(JSONObject f){double observed=observedRegularRate(f);return observed>0?observed:budgetRate(f);}
    double lineCost(JSONObject f){double rate=price(f);if(rate<0)rate=automaticRate(f);double q=needed(f),w=pieceWeight(f);if(w>0)q=Math.ceil(q/w-1e-9)*w;return rate>=0?cost(q,measured(f)?unit(f):"szt.",rate):-1;}
    double recipeCost(JSONArray foods,int portions){
        JSONObject prices=prices();double sum=0;
        for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null)continue;double rate=prices.optDouble(key(f),-1);if(rate<0)return -1;sum+=cost(f.optDouble("g",0)*portions,unit(f),rate);}
        return sum;
    }
    static String category(String name){
        String n=name.toLowerCase(Locale.ROOT);
        if(n.contains("joy")||n.contains("lasagne")||n.contains("spaghetti bolognese")||n.contains("gotowe danie")||n.contains("tortellini"))return "Dania gotowe";
        if(n.contains("ogórek konserw")||n.contains("oliwk")||n.contains("passat")||n.contains("pesto")||n.contains("odsączon")&&n.contains("fasol"))return "Spiżarnia";
        if(n.contains("tuńczyk")||n.contains("makrel")||n.contains("łoso")||n.contains("kurczak")||n.contains("szynk")||n.contains("indyk")||n.contains("mięso")||n.contains("wędl"))return "Mięso i ryby";
        if(n.contains("ser żółt")||n.contains("gouda")||n.contains("edam")||n.contains("cheddar")||n.contains("masło")||n.contains("skyr")||n.contains("jogurt")||n.contains("serek")||n.contains("twaróg")||n.contains("mozzarell")||n.contains("mlek")||n.contains("jaj")||n.contains("pudding")||n.contains("burrat"))return "Nabiał i jajka";
        if(n.contains("graham")||n.contains("bułk")||n.contains("chleb")||n.contains("tortilla"))return "Pieczywo";
        if(n.contains("pomidor")||n.contains("papryk")||n.contains("banan")||n.contains("jabł")||n.contains("awokado")||n.contains("sałat")||n.contains("rukol")||n.contains("broku")||n.contains("ziemniak")||n.contains("warzyw")||n.contains("cebul")||n.contains("szpinak")||n.contains("ogórek")||n.contains("owoc"))return "Warzywa i owoce";
        if(n.contains("ryż")||n.contains("makaron")||n.contains("kasz")||n.contains("płatk")||n.contains("oliw")||n.contains("orzech")||n.contains("fasol"))return "Spiżarnia";
        if(n.contains("kawa")||n.contains("piwo")||n.contains("woda")||n.contains("energy"))return "Napoje";
        return "Pozostałe";
    }
    JSONObject find(JSONArray rows,JSONObject f){
        String k=key(f);
        for(int i=0;i<rows.length();i++){JSONObject row=rows.optJSONObject(i);if(row!=null&&measured(row)&&key(row).equals(k))return row;}
        return null;
    }
    JSONObject ensure(JSONArray rows,JSONObject f)throws JSONException{
        JSONObject row=find(rows,f);if(row!=null)return row;
        String shop=f.optString("store","").trim();
        if(!shop.equalsIgnoreCase("Biedronka")&&!shop.equalsIgnoreCase("Kaufland"))shop="Do wyboru";
        row=new JSONObject().put("name",f.optString("name")).put("unit",unit(f)).put("g",0).put("have",0).put("done",false).put("shop",shop);
        double rate=prices().optDouble(key(row),-1);if(rate>=0)row.put("price",rate);
        if(f.has("barcode"))row.put("barcode",f.optString("barcode"));rows.put(row);return row;
    }
    JSONArray plan(String day){try{return new JSONArray(a.prefs.getString("food"+day,"[]"));}catch(Exception ex){return new JSONArray();}}
    void importPlan(int count){
        JSONArray rows=read();int found=0;
        final String destination=filter.equals("Wszystkie")?null:filter;
        final Set<String> imported=new HashSet<>();
        try{
            java.time.LocalDate start=java.time.LocalDate.parse(a.day);
            for(int offset=0;offset<count;offset++){
                String date=start.plusDays(offset).toString();JSONArray foods=plan(date);
                if(foods.length()==0)continue;found++;
                Map<String,Double> before=new HashMap<>();
                for(int i=0;i<rows.length();i++){JSONObject row=rows.optJSONObject(i);if(row==null)continue;JSONObject days=row.optJSONObject("sources");if(days!=null&&days.has(date)){before.put(key(row),days.optDouble(date,0));days.remove(date);}}
                Map<String,Double> added=new HashMap<>();
                for(int i=0;i<foods.length();i++){
                    JSONObject f=foods.optJSONObject(i);if(f==null||f.optBoolean("done")||f.optString("meal").startsWith("Rezerwa")||f.optDouble("g",0)<=0)continue;
                    JSONObject row=ensure(rows,f);JSONObject days=row.optJSONObject("sources");if(days==null){days=new JSONObject();row.put("sources",days);}
                    double q=days.optDouble(date,0)+f.optDouble("g",0);days.put(date,q);added.put(key(row),q);imported.add(key(row));
                }
                for(int i=0;i<rows.length();i++){JSONObject row=rows.optJSONObject(i);if(row==null||!measured(row))continue;String k=key(row);if(before.containsKey(k)||added.containsKey(k)){double old=before.getOrDefault(k,0.0),now=added.getOrDefault(k,0.0);if(now>old+0.001)row.put("done",false);}}
            }
            for(int i=rows.length()-1;i>=0;i--){JSONObject row=rows.optJSONObject(i);if(row!=null&&measured(row)&&amount(row)<=0&&!row.optBoolean("done")&&row.optDouble("have",0)<=0)rows.remove(i);}
            if(found==0){Toast.makeText(a,"Brak zapisanych jadłospisów w wybranym okresie",Toast.LENGTH_LONG).show();return;}
            int visible=0,neededCount=0;
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.optJSONObject(i);
                if(row==null||!imported.contains(key(row))||row.optBoolean("done"))continue;
                if(destination!=null)row.put("shop",destination);
                if(needed(row)>0)neededCount++;
                if(!hideDone||needed(row)>0)visible++;
            }
            save(rows);
            String message="Uwzględniono "+found+" z "+count+" dni • "+neededCount+" produktów do kupienia";
            if(destination!=null)message+=" • "+destination;
            if(visible==0)message+=". Brak nowych widocznych pozycji (kupione, w magazynie lub brak niezjedzonych składników).";
            Toast.makeText(a,message,Toast.LENGTH_LONG).show();
        }catch(Exception e){Toast.makeText(a,"Nie udało się odczytać jadłospisów",Toast.LENGTH_SHORT).show();}
    }
    void addRecipe(JSONArray foods,int portions){
        JSONArray rows=read();
        try{for(int i=0;i<foods.length();i++){JSONObject f=foods.optJSONObject(i);if(f==null||f.optDouble("g",0)<=0)continue;JSONObject row=ensure(rows,f);row.put("g",row.optDouble("g",0)+f.optDouble("g",0)*portions).put("done",false);}persist(rows);Toast.makeText(a,"Dodano składniki: "+portions+" porcji",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(a,"Nie udało się dodać składników",Toast.LENGTH_SHORT).show();}
    }
    EditText input(String hint,String value,boolean numeric){EditText e=new EditText(a);e.setHint(hint);e.setText(value);e.setSingleLine(true);if(numeric)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);return e;}
    double parse(EditText e,double fallback){String s=e.getText().toString().trim();if(s.isEmpty())return fallback;double n=Double.parseDouble(s.replace(',','.'));if(!Double.isFinite(n)||n<0)throw new IllegalArgumentException();return n;}
    void edit(JSONArray rows,JSONObject item,boolean fresh){
        LinearLayout l=column();l.setPadding(dp(18),dp(8),dp(18),dp(8));
        EditText name=input("Nazwa produktu",item.optString("name"),false);l.addView(name);
        if(!fresh)name.setEnabled(false);
        boolean has=measured(item)||fresh;boolean planned=item.optJSONObject("sources")!=null&&item.optJSONObject("sources").length()>0;
        final double piece=pieceWeight(item),oldQuantity=item.optDouble("g",fresh?1:0),oldStock=a.pantry.available(item);
        final String quantityText=entryQuantity(item,oldQuantity),stockText=entryQuantity(item,oldStock);
        EditText quantity=input("Ilość dodatkowa",has?quantityText:"",true);
        Spinner units=new Spinner(a);String[] unitList={"g","ml","szt."};units.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,unitList));units.setSelection(unit(item).equals("ml")?1:unit(item).equals("szt.")||fresh||piece>0?2:0);units.setEnabled(fresh);
        if(has){l.addView(text(planned?"Dodatkowa ilość (poza jadłospisem)":"Potrzebna ilość",13,TEXT,false));l.addView(quantity);l.addView(units);}
        EditText have=input("Mam już",stockText,true);
        if(has){l.addView(text("Mam w domu (w tej samej jednostce)",13,TEXT,false));l.addView(have);}
        Spinner shops=new Spinner(a);shops.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,STORES));int si=Arrays.asList(STORES).indexOf(item.optString("shop","Do wyboru"));shops.setSelection(Math.max(0,si));l.addView(shops);
        double old=price(item);final String rateText=old>=0?num(piece>0?old*piece/1000:old):"";EditText rate=input("Cena (opcjonalna)",rateText,true);l.addView(text(piece>0?"Cena za 1 szt. (zł)":"Cena za 1 kg / 1 l / 1 szt. (zł)",13,TEXT,false));l.addView(rate);
        ScrollView scroll=new ScrollView(a);scroll.addView(l);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle(fresh?"Dodaj produkt":"Edytuj zakup").setView(scroll).setNegativeButton("Anuluj",null).setPositiveButton("Zapisz",null).create();dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{
            String n=name.getText().toString().trim();if(n.isEmpty())throw new IllegalArgumentException();
            double q=has?parse(quantity,0):0,stock=has?parse(have,0):0,p=parse(rate,-1);
            if(piece>0){q=quantity.getText().toString().trim().equals(quantityText)?oldQuantity:q*piece;stock=have.getText().toString().trim().equals(stockText)?oldStock:stock*piece;if(p>=0)p=rate.getText().toString().trim().equals(rateText)?old:p*1000/piece;}
            if(fresh){item.put("name",n).put("unit",units.getSelectedItem().toString()).put("done",false);
                if((graham(item)||avocado(item))&&unit(item).equals("szt.")){item.put("unit","g");double w=pieceWeight(item);q*=w;stock*=w;if(p>=0)p=p*1000/w;}
                JSONObject existing=find(rows,item);if(existing!=null){quantity.setError("Produkt już istnieje na liście");return;}}
            if(has){item.put("g",q).put("have",stock);a.pantry.set(item,stock,null,shops.getSelectedItem().toString(),null);}
            item.put("shop",shops.getSelectedItem().toString());
            if(p>=0)item.put("price",p);else item.remove("price");
            JSONObject prices=prices();if(p>=0)prices.put(key(item),p);else prices.remove(key(item));a.prefs.edit().putString("shoppingPrices",prices.toString()).apply();
            if(fresh)rows.put(item);dialog.dismiss();save(rows);
        }catch(Exception ex){quantity.setError("Sprawdź ilość i cenę");Toast.makeText(a,"Wpisz poprawną nazwę i liczby",Toast.LENGTH_SHORT).show();}});
    }
    void share(JSONArray rows){
        StringBuilder s=new StringBuilder("Lista zakupów FitPlan\n");
        for(String store:STORES){boolean heading=false;for(int i=0;i<rows.length();i++){JSONObject f=rows.optJSONObject(i);if(f==null||f.optBoolean("done")||needed(f)<=0||!store.equals(f.optString("shop","Do wyboru")))continue;if(!heading){s.append("\n").append(store).append("\n");heading=true;}s.append("• ").append(f.optString("name"));if(measured(f))s.append(" — ").append(buyLabel(f,needed(f)));s.append("\n");}}
        Intent intent=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,s.toString());a.startActivity(Intent.createChooser(intent,"Udostępnij listę zakupów"));
    }
    void markPurchased(View view,boolean done){
        if(view instanceof TextView){
            TextView t=(TextView)view;
            if(done){t.setPaintFlags(t.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);t.setTextColor(MUTED);}
            else t.setPaintFlags(t.getPaintFlags()&~Paint.STRIKE_THRU_TEXT_FLAG);
        }
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)markPurchased(group.getChildAt(i),done);}
    }
    // Only the worker's private SmartShopping instance holds parsed snapshots.
    private JSONObject snapshotStock,snapshotOffers;
    private static final class Item {
        int index;
        double need,have,rate,observed,estimate,cost;
        String lookup,category,description;
        ArrayList<JSONObject> observations;
        final ArrayList<JSONObject> deals=new ArrayList<>();
    }
    private static final class Prepared {
        JSONObject offers;
        Item[] items;
        int left,done,unknown;
        double known;
        final ArrayList<Item> visible=new ArrayList<>();
    }
    private Prepared prepare(JSONArray rows,String selected,boolean hide){
        Prepared out=new Prepared();
        out.items=new Item[rows.length()];
        if(rows.length()==0){out.offers=new JSONObject();return out;}
        snapshotStock=a.pantry.stock();
        out.offers=snapshotOffers=a.pantry.data(Pantry.OFFERS);
        JSONObject saved=prices();
        for(int i=0;i<rows.length();i++){
            if(Thread.currentThread().isInterrupted())return null;
            JSONObject f=rows.optJSONObject(i);if(f==null)continue;
            Item p=out.items[i]=new Item();p.index=i;
            JSONObject stock=snapshotStock.optJSONObject(key(f));
            p.have=Math.max(0,stock==null?f.optDouble("have",0):stock.optDouble("g",0));
            p.need=measured(f)?Math.max(0,amount(f)-p.have):1;
            p.lookup=observationKey(f);
            p.rate=f.optDouble("price",saved.optDouble(key(f),-1));
            p.observations=validObserved(f);
            p.observed=p.rate<0?observedRegularRate(f,p.observations):-1;
            p.estimate=p.rate<0&&p.observed<=0?budgetRate(f):-1;
            double r=p.rate>=0?p.rate:p.observed>0?p.observed:p.estimate;
            double w=pieceWeight(f),q=w>0?Math.ceil(p.need/w-1e-9)*w:p.need;
            p.cost=r>=0?cost(q,measured(f)?unit(f):"szt.",r):-1;
            boolean done=f.optBoolean("done")||p.need<=0;
            if(done)out.done++;
            else{out.left++;if(p.cost<0)out.unknown++;else out.known+=p.cost;}
            if((hide&&done)||(!selected.equals("Wszystkie")&&!selected.equals(f.optString("shop","Do wyboru"))))continue;
            p.category=category(f.optString("name"));
            p.description=measured(f)?"Kup "+buyLabel(f,p.need)+"  •  mam "+stockLabel(f,p.have):"Pozycja ręczna";
        }
        for(String cat:new String[]{"Warzywa i owoce","Pieczywo","Nabiał i jajka","Mięso i ryby","Spiżarnia","Dania gotowe","Napoje","Pozostałe"})
            for(Item p:out.items)if(p!=null&&cat.equals(p.category))out.visible.add(p);
        return out;
    }
    private Thread worker;
    boolean current(LinearLayout host){
        return a.body==host&&"Zakupy".equals(a.tab)&&!a.isDestroyed()&&!a.isFinishing();
    }
    void render(LinearLayout host){render(host,0);}
    void render(LinearLayout host,int scroll){
        if(worker!=null)worker.interrupt();
        host.setPadding(dp(6),dp(8),dp(6),dp(10));
        host.addView(text("Lista zakupów",25,TEXT,true));
        LinearLayout summary=column();summary.setPadding(dp(14),dp(12),dp(14),dp(12));summary.setBackground(bg(0xff294536,18));host.addView(summary);
        summary.addView(text("Obliczam koszt zakupów…",17,TEXT,true));
        gap(host,8);
        action(host,"Gazetki i promocje Biedronka / Kaufland",()->a.flyerDeals.show(""));
        action(host,"Odśwież ceny sklepowe",()->{a.flyerDeals.refresh(true);refreshObserved(read(),true);});
        host.addView(text("Ceny sklepowe z datą obserwacji, nie gwarancja ceny przy kasie. Szacunki są wyłącznie budżetowe.",12,MUTED,false));
        if(pricesLoading)host.addView(text("Pobieranie cen według nazw, kategorii i kodów EAN…",12,MUTED,false));
        action(host,"Magazyn produktów i ceny sklepowe",()->a.pantry.open());
        action(host,"+ Dodaj produkt",()->edit(read(),new JSONObject(),true));
        String importDestination=filter.equals("Wszystkie")?"":" → "+filter;
        action(host,"Z jadłospisu • "+a.day+importDestination,()->importPlan(1));
        action(host,"Z jadłospisu • następne 7 dni"+importDestination,()->importPlan(7));
        action(host,"Udostępnij listę",()->share(read()));
        gap(host,6);
        HorizontalScrollView hs=new HorizontalScrollView(a);hs.setHorizontalScrollBarEnabled(false);LinearLayout tabs=new LinearLayout(a);hs.addView(tabs);host.addView(hs);
        for(String shop:new String[]{"Wszystkie","Biedronka","Kaufland","Do wyboru","Inny sklep"}){TextView chip=text(shop,13,shop.equals(filter)?Color.BLACK:TEXT,true);chip.setPadding(dp(12),dp(12),dp(12),dp(12));chip.setBackground(bg(shop.equals(filter)?GREEN:PAPER,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.rightMargin=dp(4);tabs.addView(chip,p);chip.setOnClickListener(v->{filter=shop;a.render();});}
        CheckBox hide=new CheckBox(a);hide.setText("Ukryj kupione i posiadane");hide.setTextColor(TEXT);hide.setChecked(hideDone);host.addView(hide);hide.setOnCheckedChangeListener((v,on)->{hideDone=on;a.render();});
        String selected=filter;
        boolean hidden=hideDone;
        worker=new Thread(()->{
            JSONArray rows=read();
            Prepared data=new SmartShopping(a).prepare(rows,selected,hidden);
            if(data==null||Thread.currentThread().isInterrupted())return;
            a.runOnUiThread(()->{
                if(!current(host))return;
                summary.removeAllViews();
                int left=data.left,done=data.done,unknown=data.unknown;
                double known=data.known;
        summary.addView(text(left+" do kupienia  •  "+done+" kupione / mam",17,TEXT,true));
        summary.addView(text(unknown==left&&left>0?"Brak danych do oszacowania kosztu":(unknown>0?"Szacowany koszt części listy: ":"Szacowany koszt: ")+money(known),21,GREEN,true));
        if(unknown>0)summary.addView(text(unknown+" pozycji bez ceny",12,MUTED,false));
        summary.addView(text("Ceny zapisane, obserwacje bez rabatu lub szacunki. Koszt potrzebnej ilości; grahamki i awokado w pełnych sztukach.",12,MUTED,false));
                refreshObserved(rows,false,data);
                a.flyerDeals.refresh(false);
            });
            if(!data.visible.isEmpty()){
                ArrayList<JSONObject> active=a.flyerDeals.offers("");
                for(Item p:data.visible){
                    String name=rows.optJSONObject(p.index).optString("name");
                    for(JSONObject offer:active){
                        if(Thread.currentThread().isInterrupted())return;
                        if(a.flyerDeals.matches(offer,name))p.deals.add(offer);
                    }
                }
            }
            a.runOnUiThread(()->append(host,rows,data,scroll));
        },"FitPlan-shopping");
        worker.start();
    }
    void append(LinearLayout host,JSONArray rows,Prepared data,int scroll){
        if(!current(host))return;
        ScrollView sc=a.sportScroll;
        new Runnable(){
            int next=0;
            String category="";
            LinearLayout section;
            public void run(){
                if(!current(host))return;
                long deadline=System.nanoTime()+4000000L;
                while(next<data.visible.size()){
                    Item p=data.visible.get(next++);
                    if(!category.equals(p.category)){
                        category=p.category;gap(host,10);host.addView(text(category,17,GREEN,true));
                        section=column();section.setBackground(bg(PAPER,14));host.addView(section);
                    }
                    addRow(section,rows,p);
                    if(next<data.visible.size()&&System.nanoTime()>=deadline){host.postOnAnimation(this);return;}
                }
                if(next==0)host.addView(text("Nie ma pozycji w tym widoku.",15,MUTED,false));
        action(host,"Usuń kupione",()->new AlertDialog.Builder(a).setMessage("Usunąć oznaczone jako kupione produkty?").setNegativeButton("Anuluj",null).setPositiveButton("Usuń",(d,w)->{for(int i=rows.length()-1;i>=0;i--){JSONObject f=rows.optJSONObject(i);if(f!=null&&f.optBoolean("done"))rows.remove(i);}save(rows);}).show());
                if(scroll>0)host.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){
                    public void onLayoutChange(View view,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                        host.removeOnLayoutChangeListener(this);
                        if(current(host)&&sc.getScrollY()==0)sc.scrollTo(0,scroll);
                    }
                });
            }
        }.run();
    }
    void addRow(LinearLayout section,JSONArray rows,Item p){
        int index=p.index;
        JSONObject f=rows.optJSONObject(index);
        String shop=f.optString("shop","Do wyboru");
        LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(5),dp(7),dp(8),dp(7));section.addView(row,new LinearLayout.LayoutParams(-1,-2));
        CheckBox cb=new CheckBox(a);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));cb.setChecked(f.optBoolean("done"));cb.setContentDescription("Kupione: "+f.optString("name"));row.addView(cb,new LinearLayout.LayoutParams(dp(42),dp(48)));
        LinearLayout col=column();row.addView(col,new LinearLayout.LayoutParams(0,-2,1));TextView n=text(f.optString("name"),15,TEXT,true);if(f.optBoolean("done"))n.setPaintFlags(n.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);col.addView(n);
        String desc=p.description;
        double c=p.cost,rate=p.rate,observedRate=p.observed;
        if(rate>=0){
            double piece=pieceWeight(f);String unitPrice=piece>0||!measured(f)?"szt.":unit(f).equals("g")?"kg":unit(f).equals("ml")?"l":unit(f);
            TextView regular=text(money(piece>0?rate*piece/1000:rate)+"/"+unitPrice,17,TEXT,true);col.addView(regular);
            col.addView(text("Cena zapisana • "+shop+(c>=0?" • koszt ilości: "+money(c):""),11,MUTED,false));
        }else if(observedRate>0){
            col.addView(text(money(displayRate(f,observedRate))+"/"+displayUnit(f),17,TEXT,true));
            col.addView(text("Odnotowana cena bez rabatu"+(c>=0?" • koszt ilości: "+money(c):""),11,MUTED,false));
        }else{
            double estimate=p.estimate;
            if(estimate>=0){
                col.addView(text(avocado(f)?"ok. 3,00–6,00 zł/szt.":"ok. "+money(displayRate(f,estimate))+"/"+displayUnit(f),17,TEXT,true));
                String basis=displayUnit(f).equals("szt.")&&pieceWeight(f)==0?" • typowa sztuka / opakowanie":"";
                col.addView(text("Szacunek ceny regularnej"+(avocado(f)?" • do budżetu przyjęto 4,50 zł/szt.":basis)+(c>=0?" • koszt ilości: "+money(c):""),11,MUTED,false));
            }else {TextView missing=text("Brak wiarygodnej ceny regularnej",13,MUTED,false);col.addView(missing);missing.setOnClickListener(v->edit(rows,f,false));}
        }
        attachObserved(col,p.observations);
        a.flyerDeals.attach(col,f,p.deals);
        col.addView(text(desc,12,MUTED,false));
        if(avocado(f)&&pieceWeight(f)>0)col.addView(text("Przeliczenie jadłospisu: ok. 150 g miąższu / szt.",11,MUTED,false));
        if(rate<0&&!shop.equals("Do wyboru"))col.addView(text("Wybrany sklep: "+shop,11,MUTED,false));
        if(f.optBoolean("done")){markPurchased(col,true);col.setAlpha(0.65f);}
        TextView edit=text("⋮",22,TEXT,true);edit.setGravity(Gravity.CENTER);edit.setContentDescription("Opcje produktu");row.addView(edit,new LinearLayout.LayoutParams(dp(42),dp(48)));
        cb.setOnCheckedChangeListener((v,on)->{try{f.put("done",on);save(rows);}catch(Exception ignored){}});
        col.setOnClickListener(v->edit(rows,f,false));edit.setOnClickListener(v->new AlertDialog.Builder(a).setItems(new String[]{"Edytuj ilość / zapas / cenę","Przyjmij zakup do magazynu","Usuń z listy"},(dialog,which)->{if(which==0)edit(rows,f,false);else if(which==1)a.pantry.receive(f,rows);else new AlertDialog.Builder(a).setMessage("Usunąć "+f.optString("name")+"?").setNegativeButton("Anuluj",null).setPositiveButton("Usuń",(dd,ww)->{rows.remove(index);save(rows);}).show();}).show());
    }
}
