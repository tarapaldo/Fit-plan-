package pl.fitplan.app;

import android.content.*;
import android.text.Html;
import org.json.*;
import java.util.*;
import java.util.regex.*;
import java.time.*;
import java.net.*;
import java.io.*;

/** Local reader of publicly displayed leaflet offers; no account or private API. */
final class FlyerReader {
    static final String CACHE="flyerLiveCache", LAST="flyerLiveLast", STATUS="flyerLiveStatus";
    static final Object LOCK=new Object();
    static final String HOST="https://blix.pl";
    static final String[] CHAINS={"biedronka","kaufland"};
    static final String[] LABELS={"Biedronka","Kaufland"};
    static final String[] TERMS={"mleko","skyr","serek wiejski","twaróg","twarog","mozzarella","burrata","jogurt","mascarpone","jajka","jaja","grahamka","bułka","bulka","chleb","tortilla","kurczak","pierś","piers","szynka","indyk","łosoś","losos","tuńczyk","tunczyk","makrela","ryż","ryz","makaron","tortellini","kasza","płatki","platki","pesto","hummus","passata","oliwa","oliwki","orzechy","awokado","banan","jabłko","jabłka","jablka","mandarynka","mandarynki","papryka","pomidor","pomidory","ogórek","ogórki","ogórek konserwowy","ogórki konserwowe","brokuły","brokul","rukola","sałata","salata","szpinak","ziemniaki","cebula","fasola","pudding","woda","kawa","masło","maslo","cytryna","cytryny","pomarańcza","pomarańcze","winogrona","kiwi","pieczarki"};
    static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("fitplan",0);}
    static JSONObject cache(Context c){try{return new JSONObject(prefs(c).getString(CACHE,"{}"));}catch(Exception e){return new JSONObject();}}
    static String html(String url)throws Exception{
        URL target=new URL(url);
        if(!"https".equals(target.getProtocol())||!"blix.pl".equals(target.getHost())||!target.getPath().startsWith("/sklep/"))throw new IOException("invalid source");
        HttpURLConnection conn=(HttpURLConnection)target.openConnection();
        conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(12000);conn.setReadTimeout(12000);
        conn.setRequestProperty("User-Agent","FitPlan/0.92 (personal leaflet price reader; https://github.com/tarapaldo/Fit-plan-)");
        conn.setRequestProperty("Accept","text/html");
        try{
            int status=conn.getResponseCode();
            if(status!=200)throw new IOException("HTTP "+status);
            try(InputStream in=conn.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] bytes=new byte[16384];int n;while((n=in.read(bytes))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();out.write(bytes,0,n);if(out.size()>12000000)throw new IOException("page limit");}
                return out.toString("UTF-8");
            }
        }finally{conn.disconnect();}
    }
    static JSONArray array(String html)throws JSONException{
        Matcher marker=Pattern.compile("window\\s*\\.\\s*offers\\s*=\\s*\\[").matcher(html);
        if(!marker.find())throw new JSONException("no public offers array");
        int begin=marker.end()-1,depth=0;boolean quoted=false,escaped=false;
        for(int i=begin;i<html.length();i++){
            char ch=html.charAt(i);
            if(quoted){if(escaped){escaped=false;}else if(ch=='\\'){escaped=true;}else if(ch=='"'){quoted=false;}continue;}
            if(ch=='"'){quoted=true;continue;}
            if(ch=='[')depth++;
            else if(ch==']'&&--depth==0)return new JSONArray(html.substring(begin,i+1));
        }
        throw new JSONException("incomplete offers array");
    }
    static String clean(String s){return Html.fromHtml(s,Html.FROM_HTML_MODE_LEGACY).toString().replaceAll("\\s+"," ").trim();}
    static String field(JSONObject obj,String key){
        Object o=obj.opt(key);return o instanceof String?clean((String)o):"";
    }
    static String date(JSONObject o,String key){
        JSONObject d=o.optJSONObject(key);String s=d!=null?d.optString("date"):o.optString(key);
        if(s.length()<10)return "";
        try{return LocalDate.parse(s.substring(0,10)).toString();}catch(Exception e){return "";}
    }
    static JSONArray aliases(String title){
        JSONArray a=new JSONArray();String t=FlyerDeals.normalize(title);
        HashSet<String> seen=new HashSet<>();
        for(String word:TERMS){String normalized=FlyerDeals.normalize(word);if(t.contains(normalized)&&seen.add(normalized))a.put(word);}
        return a;
    }
    static JSONObject convert(JSONObject o,String store,String source)throws JSONException{
        String name=field(o,"name"),brand=field(o,"brandName");
        if(name.isEmpty()||name.length()>250)return null;
        if(!brand.isEmpty()&&!FlyerDeals.normalize(name).contains(FlyerDeals.normalize(brand)))name+=" "+brand;
        JSONArray terms=aliases(name);if(terms.length()==0)return null;
        double price=o.optDouble("price",-1);
        if(!Double.isFinite(price)||price<=0||price>100000||price!=Math.rint(price))return null;
        String from=date(o,"dateStart"),to=date(o,"dateEnd");if(from.isEmpty()||to.isEmpty())return null;
        LocalDate today=LocalDate.now(),start=LocalDate.parse(from),end=LocalDate.parse(to);
        if(start.isAfter(end)||end.isBefore(today)||start.isAfter(today.plusDays(14)))return null;
        // Never infer a pack size, quantity threshold, or loyalty requirement from the price.
        StringBuilder conditions=new StringBuilder();
        for(String key:new String[]{"condition","conditions","promotionCondition","promotionDescription","description","additionalInfo","priceDescription"}){
            String c=field(o,key);if(!c.isEmpty()&&c.length()<=500&&!conditions.toString().contains(c)){if(conditions.length()>0)conditions.append(" • ");conditions.append(c);}
        }
        boolean missing=conditions.length()==0;
        String note=missing?"Warunki i jednostka ceny nie zostały odczytane. Sprawdź stronę gazetki (może obowiązywać zakup kilku sztuk lub karta).":conditions.toString()+" • Sprawdź pełne warunki, jednostkę, limit i wariant w gazetce.";
        int page=o.optInt("pageNumber",0);
        if(page>0&&page<300)source+="?pageNumber="+page;
        String explicit="";
        // Only accept an explicit price unit or a price-linked unit in the published description.
        for(String key:new String[]{"priceUnit","pricePer","price_unit","price_per"}){
            String value=field(o,key).toLowerCase(Locale.ROOT).replaceAll("\\s+","");
            if(value.matches("(?:/|za)?kg|kilogram")){explicit="kg";break;}
            if(value.matches("(?:/|za)?(?:l|litr)")){explicit="l";break;}
            if(value.matches("(?:/|za)?(?:szt\\.?|sztuka|sztukę|opak\\.?|opakowanie)")){explicit=value.contains("opak")?"opak.":"szt.";break;}
        }
        if(explicit.isEmpty()){
            Matcher unitMatch=Pattern.compile("(?iu)zł\\s*(?:/|za\\s+)\\s*(kg|litr|l|szt\\.?|sztukę|opakowanie|opak\\.)(?![\\p{L}])").matcher(conditions.toString());
            if(unitMatch.find()){String u=unitMatch.group(1).toLowerCase(Locale.ROOT);explicit=u.startsWith("szt")?"szt.":u.startsWith("opak")?"opak.":u.equals("litr")?"l":u;}
        }
        String label=String.format(new Locale("pl","PL"),"%.2f zł",price/100.0)+(explicit.isEmpty()?" • jednostka do sprawdzenia":"/"+explicit);
        return new JSONObject().put("name",name).put("store",store).put("aliases",terms).put("priceText",label).put("condition",note).put("from",from).put("to",to).put("source",source).put("live",true).put("conditionsMissing",missing);
    }
    static JSONArray readChain(String slug,String label)throws Exception{
        String listing=html(HOST+"/sklep/"+slug+"/");
        Matcher matches=Pattern.compile("/sklep/"+slug+"/gazetka/(\\d{1,12})(?:/|[?\"'])").matcher(listing);
        LinkedHashSet<String> ids=new LinkedHashSet<>();
        while(matches.find()&&ids.size()<8)ids.add(matches.group(1));
        if(ids.isEmpty())throw new IOException("no leaflet links");
        JSONArray output=new JSONArray();Set<String> dedup=new HashSet<>();int parsed=0;
        for(String id:ids){
            if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
            String url=HOST+"/sklep/"+slug+"/gazetka/"+id+"/";
            try{
                Thread.sleep(800);
                JSONArray raw=array(html(url));parsed++;
                for(int i=0;i<raw.length();i++){
                    JSONObject o=raw.optJSONObject(i);if(o==null)continue;
                    JSONObject item=convert(o,label,url);if(item==null)continue;
                    String key=item.optString("name")+"|"+item.optString("priceText")+"|"+item.optString("from")+"|"+item.optString("to")+"|"+item.optString("condition");
                    if(dedup.add(key)&&output.length()<1000)output.put(item);
                }
            }catch(InterruptedException e){Thread.currentThread().interrupt();throw new InterruptedIOException();}
            catch(Exception ignored){}
        }
        if(parsed==0||output.length()==0)throw new IOException("no usable food offers");
        return output;
    }
    static boolean sync(Context context,boolean manual){
        synchronized(LOCK){
            android.content.SharedPreferences p=prefs(context);
            long now=System.currentTimeMillis(),last=p.getLong(LAST,0);
            if(now-last<(manual?15*60*1000L:6*60*60*1000L))return true;
            p.edit().putLong(LAST,now).apply();
            JSONObject old=cache(context),result=new JSONObject(),status=new JSONObject();
            JSONArray oldOffers=old.optJSONArray("offers"),merged=new JSONArray();int success=0;
            for(int i=0;i<CHAINS.length;i++){
                String label=LABELS[i];
                try{
                    JSONArray offers=readChain(CHAINS[i],label);
                    for(int j=0;j<offers.length();j++)merged.put(offers.get(j));
                    success++;status.put(label,"Odczytano "+offers.length()+" ofert");
                }catch(Exception e){
                    try{status.put(label,"Nie udało się odczytać — zachowano poprzednie dane");}catch(Exception ignored){}
                    if(oldOffers!=null)for(int j=0;j<oldOffers.length();j++){JSONObject o=oldOffers.optJSONObject(j);if(o!=null&&label.equals(o.optString("store")))merged.put(o);}
                }
            }
            try{
                result.put("offers",merged).put("updated",success>0?LocalDate.now().toString():old.optString("updated","")).put("status",status);
                p.edit().putString(CACHE,result.toString()).putString(STATUS,status.toString()).apply();
            }catch(Exception ignored){}
            return success==CHAINS.length;
        }
    }
}
