package pl.fitplan.app;

import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

final class FlyerDeals {
    final MainActivity a;
    boolean loading=false;
    long lastAttempt=0;
    static final String CACHE="flyerDealsCache";
    FlyerDeals(MainActivity a){this.a=a;}
    JSONObject data(){
        JSONObject live=FlyerReader.cache(a);
        if(live.optJSONArray("offers")!=null&&live.optJSONArray("offers").length()>0)return live;
        try{
            JSONObject cached=new JSONObject(a.prefs.getString(CACHE,"{}"));
            if(cached.optJSONArray("offers")!=null)return cached;
        }catch(Exception ignored){}
        return new JSONObject();
    }
    void refresh(boolean manual){
        long now=System.currentTimeMillis();
        if(loading||(!manual&&now-lastAttempt<6*60*60*1000L))return;
        if(manual&&now-a.prefs.getLong(FlyerReader.LAST,0)<15*60*1000L){Toast.makeText(a,"Gazetki sprawdzono niedawno. Odświeżanie co najmniej co 15 min.",Toast.LENGTH_SHORT).show();return;}
        loading=true;lastAttempt=now;
        if(manual)Toast.makeText(a,"Sprawdzam aktualne gazetki obu sklepów",Toast.LENGTH_SHORT).show();
        new Thread(()->{
            String before=FlyerReader.prefs(a).getString(FlyerReader.CACHE,"");
            boolean ok=FlyerReader.sync(a.getApplicationContext(),manual);
            boolean changed=!before.equals(FlyerReader.prefs(a).getString(FlyerReader.CACHE,""));
            a.runOnUiThread(()->{
                loading=false;if(a.isDestroyed()||a.isFinishing())return;
                if(changed&&"Zakupy".equals(a.tab))a.render();
                if(manual)Toast.makeText(a,ok?"Odczyt gazetek zakończony":"Niepełny odczyt gazetek. Zachowano poprzednie dane.",Toast.LENGTH_LONG).show();
            });
        }).start();
    }
    static String normalize(String s){return " "+java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").replace('ł','l').replaceAll("[^a-z0-9]+"," ").trim()+" ";}
    static boolean plainAvocado(String title){
        String n=normalize(title).trim();
        return n.matches("(?:swieze )?(?:bio |eko |ekologiczne )?(?:awokado|avocado)(?: (?:hass|fuerte|ready to eat|dojrzale|dojrzewajace|luzem|bio|eko|ekologiczne|szt|sztuka|sztuki|opakowanie|opak|klasa i|duze|male|zielone|czarne|[0-9]+(?: [0-9]+)? (?:g|kg|szt|sztuki)))*");
    }
    static boolean singleAvocado(String title){
        if(!plainAvocado(title))return false;
        String n=normalize(title);
        // Package counts are not necessarily individual-fruit prices.
        return !n.matches(".* (?:opakowanie|opak) .*")&&!n.matches(".* (?:[2-9]|[1-9][0-9]+) (?:szt|sztuki) .*");
    }
    static boolean compositeTitle(String title){
        String n=normalize(title);
        return n.matches(".* (?:sushi|sakura|salatka|salatki|wrap|wrapy|kanapka|kanapki|burger|bowl|zestaw|pasta|guacamole|rolka|rolki|maki|nigiri|futomaki|danie|dania|pizza|tost|tosty|sandwich|smoothie|sos|nadzienie) .*");
    }
    static final class MatchKey {
        final String normalized;
        final boolean avocado, composite;
        MatchKey(String name){
            normalized=normalize(name);
            avocado=plainAvocado(name);
            composite=compositeTitle(normalized);
        }
    }
    static final class OfferInfo {
        final JSONObject offer;
        final String title;
        final boolean single, composite;
        final ArrayList<String> aliases=new ArrayList<>();
        OfferInfo(JSONObject offer){
            this.offer=offer;
            String name=offer.optString("name");
            title=normalize(name);
            single=singleAvocado(name);
            composite=compositeTitle(title);
            JSONArray raw=offer.optJSONArray("aliases");
            if(raw!=null)for(int i=0;i<raw.length();i++)aliases.add(normalize(raw.optString(i)));
        }
        boolean matches(MatchKey key){
            String n=key.normalized;
            if(n.equals(title))return true;
            if(key.avocado)return single;
            if(composite&&!key.composite)return false;
            for(String alias:aliases){
                if(alias.trim().isEmpty())continue;
                if(n.equals(alias)&&title.contains(alias))return true;
                if((alias.equals(" pomidory ")||alias.equals(" pomidor "))&&(n.equals(" pomidor ")||n.equals(" pomidory "))&&(title.contains(" pomidor ")||title.contains(" pomidory ")))return true;
                if((alias.equals(" ogorki konserwowe ")||alias.equals(" ogorek konserwowy "))&&(n.equals(" ogorki konserwowe ")||n.equals(" ogorek konserwowy ")))return true;
                if((alias.equals(" jablka ")||alias.equals(" jablko "))&&(n.equals(" jablka ")||n.equals(" jablko ")))return true;
            }
            return false;
        }
    }
    boolean matches(JSONObject offer,String name){
        return name.trim().isEmpty()||new OfferInfo(offer).matches(new MatchKey(name));
    }
    boolean valid(JSONObject o){
        try{
            java.time.LocalDate now=java.time.LocalDate.now(),from=java.time.LocalDate.parse(o.getString("from")),to=java.time.LocalDate.parse(o.getString("to"));
            String url=o.getString("source");
            return !from.isAfter(to)&&!to.isBefore(now)&&!from.isAfter(now.plusDays(14))&&url.startsWith("https://")&&!o.optString("priceText").isEmpty()&&!o.optString("condition").isEmpty()&&Arrays.asList("Biedronka","Kaufland").contains(o.optString("store"));
        }catch(Exception e){return false;}
    }
    ArrayList<JSONObject> offers(String name){
        ArrayList<JSONObject> out=new ArrayList<>();JSONArray ar=data().optJSONArray("offers");if(ar==null)return out;
        for(int i=0;i<ar.length();i++){JSONObject o=ar.optJSONObject(i);if(o!=null&&valid(o)&&matches(o,name))out.add(o);}
        out.sort((x,y)->x.optString("from").compareTo(y.optString("from")));return out;
    }
    void openUrl(String url){try{a.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}catch(Exception ignored){}}
    boolean attach(LinearLayout parent,JSONObject product){
        return attach(parent,product,offers(product.optString("name")));
    }
    boolean attach(LinearLayout parent,JSONObject product,ArrayList<JSONObject> matches){
        if(matches.isEmpty())return false;
        SmartShopping u=a.smartShopping;java.time.LocalDate today=java.time.LocalDate.now();
        // Prefer offers active today; never rank incomparable units by price.
        matches.sort((x,y)->{
            boolean xf=java.time.LocalDate.parse(x.optString("from")).isAfter(today),yf=java.time.LocalDate.parse(y.optString("from")).isAfter(today);
            if(xf!=yf)return xf?1:-1;
            return Boolean.compare(x.optBoolean("conditionsMissing",false),y.optBoolean("conditionsMissing",false));
        });
        String preferred=product.optString("shop","Do wyboru");
        if(preferred.equals("Biedronka")||preferred.equals("Kaufland")){
            matches.sort((x,y)->Boolean.compare(!preferred.equals(x.optString("store")),!preferred.equals(y.optString("store"))));
        }
        HashSet<String> stores=new HashSet<>();int shown=0;
        for(JSONObject offer:matches){
            String store=offer.optString("store");
            if(SmartShopping.avocado(product)){
                String label=normalize(offer.optString("priceText"));
                if(!(label.contains(" zl szt ")||label.contains(" zl za szt ")||label.contains(" zl za sztuke ")))continue;
            }
            if(!stores.add(store))continue;
            boolean future=java.time.LocalDate.parse(offer.optString("from")).isAfter(today);
            TextView price=u.text(offer.optString("priceText"),19,SmartShopping.GREEN,true);
            price.setPadding(0,u.dp(5),0,u.dp(2));parent.addView(price);
            TextView label=u.text(store+" • "+(future?"PROMOCJA OD "+offer.optString("from"):"GAZETKA / PROMOCJA")+" • do "+offer.optString("to"),11,SmartShopping.GREEN,true);parent.addView(label);
            TextView variant=u.text(offer.optString("name"),12,SmartShopping.TEXT,false);parent.addView(variant);
            TextView condition=u.text(offer.optString("condition"),12,SmartShopping.MUTED,false);parent.addView(condition);
            price.setOnClickListener(v->show(product.optString("name")));label.setOnClickListener(v->show(product.optString("name")));condition.setOnClickListener(v->openUrl(offer.optString("source")));
            if(++shown>=2)break;
        }
        if(matches.size()>shown){TextView more=u.text("Pozostałe pasujące oferty ("+(matches.size()-shown)+")",12,SmartShopping.GREEN,true);parent.addView(more);more.setOnClickListener(v->show(product.optString("name")));}
        return true;
    }
    void show(String name){
        SmartShopping u=a.smartShopping;
        LinearLayout l=u.column();l.setPadding(u.dp(12),u.dp(8),u.dp(12),u.dp(12));
        l.setBackgroundColor(0xff172220);
        l.addView(u.text("Oferty z gazetek • "+(data().has("updated")?"aktualizacja "+data().optString("updated"):"brak pobranej bazy"),13,SmartShopping.MUTED,false));
        l.addView(u.text("Promocje dotyczą określonych wariantów i sklepów. Nie są automatycznie doliczane do kosztu zakupów.",12,SmartShopping.MUTED,false));
        JSONObject status=FlyerReader.cache(a).optJSONObject("status");if(status!=null)for(String chain:new String[]{"Biedronka","Kaufland"})if(status.has(chain))l.addView(u.text(chain+": "+status.optString(chain),12,SmartShopping.MUTED,false));
        ArrayList<JSONObject> found=offers(name);
        if(found.isEmpty())l.addView(u.text("Brak potwierdzonych pasujących ofert w pobranej bazie. To nie oznacza braku promocji.",15,SmartShopping.TEXT,false));
        if(found.size()>80&&name.isEmpty())l.addView(u.text("Pokazano 80 ofert. Przy konkretnym produkcie na liście zakupów zobaczysz pasujące oferty.",12,SmartShopping.MUTED,false));
        int displayed=0;for(JSONObject o:found){if(displayed++>=80)break;
            u.gap(l,10);LinearLayout card=u.column();card.setPadding(u.dp(12),u.dp(10),u.dp(12),u.dp(10));card.setBackground(u.bg(SmartShopping.PAPER,16));l.addView(card);
            card.addView(u.text(o.optString("store")+"  •  "+o.optString("name"),16,SmartShopping.TEXT,true));
            card.addView(u.text(o.optString("priceText"),19,SmartShopping.GREEN,true));
            card.addView(u.text(o.optString("condition"),14,SmartShopping.TEXT,false));
            String date=o.optString("from")+" – "+o.optString("to");
            boolean future=java.time.LocalDate.parse(o.optString("from")).isAfter(java.time.LocalDate.now());
            card.addView(u.text((future?"Nadchodząca: ":"Ważna: ")+date,12,SmartShopping.MUTED,false));
            u.action(card,"Otwórz źródło / gazetkę",()->openUrl(o.optString("source")));
        }
        u.action(l,"Oficjalne gazetki Biedronki",()->openUrl("https://www.biedronka.pl/"));
        u.action(l,"Oficjalne gazetki Kauflandu",()->openUrl("https://sklep.kaufland.pl/gazeta-reklamowa.html"));
        ScrollView scroll=new ScrollView(a);scroll.addView(l);
        new AlertDialog.Builder(a).setTitle(name.isEmpty()?"Promocje z gazetek":"Oferty podobnych produktów").setView(scroll).setNegativeButton("Zamknij",null).setPositiveButton("Odśwież",(d,w)->refresh(true)).show();
    }
}
