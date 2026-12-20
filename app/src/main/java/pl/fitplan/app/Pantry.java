package pl.fitplan.app;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

final class Pantry {
    final MainActivity a;
    boolean syncing=false;
    static final String STOCK="pantryStock", OFFERS="pantryOffers";
    Pantry(MainActivity a){this.a=a;}
    SmartShopping ui(){return a.smartShopping;}
    JSONObject data(String key){try{return new JSONObject(a.prefs.getString(key,"{}"));}catch(Exception e){return new JSONObject();}}
    JSONObject stock(){return data(STOCK);}
    void save(String key,JSONObject value){a.prefs.edit().putString(key,value.toString()).apply();}
    static String key(JSONObject f){return SmartShopping.key(f);}
    JSONObject item(JSONObject f){return stock().optJSONObject(key(f));}
    double available(JSONObject f){JSONObject row=item(f);return row==null?Math.max(0,f.optDouble("have",0)):Math.max(0,row.optDouble("g",0));}
    void set(JSONObject f,double amount,String barcode,String store,String expiry)throws JSONException{
        JSONObject all=stock(), old=all.optJSONObject(key(f));
        JSONObject n=new JSONObject().put("name",f.optString("name")).put("unit",SmartShopping.unit(f)).put("g",amount);
        n.put("barcode",barcode==null?(old==null?f.optString("barcode"):old.optString("barcode")):barcode);
        n.put("shop",store==null?(old==null?f.optString("shop","Do wyboru"):old.optString("shop")):store);
        n.put("expiry",expiry==null?(old==null?"":old.optString("expiry")):expiry);
        all.put(key(f),n);save(STOCK,all);
    }
    void receive(JSONObject f,JSONArray rows){
        if(!SmartShopping.measured(f)){Toast.makeText(a,"Najpierw wpisz ilość i jednostkę.",Toast.LENGTH_SHORT).show();return;}
        double weight=SmartShopping.pieceWeight(f),need=Math.max(0,SmartShopping.amount(f)-available(f));
        EditText quantity=ui().input("Faktycznie kupiona ilość",SmartShopping.num(weight>0?Math.ceil(need/weight-1e-9):need),true);
        new AlertDialog.Builder(a).setTitle("Przyjmij zakup do magazynu").setMessage(f.optString("name")+" • "+(weight>0?"szt.":SmartShopping.unit(f))+"\nWpisz ilość, którą rzeczywiście kupiłeś.").setView(quantity).setNegativeButton("Anuluj",null).setPositiveButton("Przyjmij",(d,w)->{
            try{double q=ui().parse(quantity,0);if(weight>0)q*=weight;if(q<=0)throw new IllegalArgumentException();set(f,available(f)+q,null,f.optString("shop","Do wyboru"),null);f.put("done",true);ui().save(rows);Toast.makeText(a,"Dodano do magazynu",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(a,"Niepoprawna ilość",Toast.LENGTH_SHORT).show();}
        }).show();
    }
    void open(){a.tab="Magazyn";a.render();}
    void edit(JSONObject f,boolean fresh){
        SmartShopping u=ui();LinearLayout l=u.column();l.setPadding(u.dp(16),u.dp(8),u.dp(16),u.dp(8));
        EditText name=u.input("Nazwa produktu",f.optString("name"),false);name.setEnabled(fresh);l.addView(name);
        Spinner units=new Spinner(a);String[] us={"g","ml","szt."};units.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,us));units.setSelection(f.optString("unit","g").equals("ml")?1:f.optString("unit","g").equals("szt.")?2:0);units.setEnabled(fresh);l.addView(units);
        EditText qty=u.input("Ilość w magazynie",SmartShopping.num(f.optDouble("g",0)),true);l.addView(u.text("Aktualny stan",14,SmartShopping.TEXT,true));l.addView(qty);
        EditText code=u.input("EAN (opcjonalny)",f.optString("barcode"),false);code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);l.addView(code);
        EditText expiry=u.input("Termin ważności: RRRR-MM-DD",f.optString("expiry"),false);l.addView(expiry);
        Spinner stores=new Spinner(a);stores.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,SmartShopping.STORES));stores.setSelection(Math.max(0,Arrays.asList(SmartShopping.STORES).indexOf(f.optString("shop","Do wyboru"))));l.addView(stores);
        ScrollView scroll=new ScrollView(a);scroll.addView(l);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle(fresh?"Dodaj do magazynu":"Stan produktu").setView(scroll).setNegativeButton("Anuluj",null).setPositiveButton("Zapisz",null).create();dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{try{
            String n=name.getText().toString().trim(),ean=code.getText().toString().trim(),ex=expiry.getText().toString().trim();
            if(n.isEmpty()||(!ean.isEmpty()&&!ean.matches("[0-9]{8,14}")))throw new IllegalArgumentException();
            if(!ex.isEmpty())java.time.LocalDate.parse(ex);
            JSONObject row=new JSONObject().put("name",n).put("unit",units.getSelectedItem().toString());
            double quantity=u.parse(qty,0);
            if(fresh&&item(row)!=null){qty.setError("Produkt już istnieje. Edytuj jego stan.");return;}
            set(row,quantity,ean,stores.getSelectedItem().toString(),ex);dialog.dismiss();open();
        }catch(Exception e){qty.setError("Sprawdź nazwę, ilość, EAN i termin");}});
    }
    void scan(){
        try{com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(a).startScan()
            .addOnSuccessListener(b->{String code=b.getRawValue();if(code!=null)lookup(code);})
            .addOnFailureListener(e->manualCode());}catch(Exception e){manualCode();}
    }
    void manualCode(){EditText input=ui().input("Kod EAN","",false);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(a).setTitle("Wpisz kod kreskowy").setView(input).setNegativeButton("Anuluj",null).setPositiveButton("Szukaj",(d,w)->lookup(input.getText().toString().trim())).show();}
    static JSONObject fetch(String address)throws Exception{
        java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(address).openConnection();
        c.setConnectTimeout(12000);c.setReadTimeout(12000);c.setRequestProperty("User-Agent","FitPlan Android/0.89 (https://github.com/tarapaldo/Fit-plan-)");
        try(java.io.InputStream in=c.getInputStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>3000000)throw new java.io.IOException("response too large");}return new JSONObject(out.toString("UTF-8"));
        }finally{c.disconnect();}
    }
    void lookup(String code){
        if(!code.matches("[0-9]{8,14}")){Toast.makeText(a,"Nieprawidłowy EAN",Toast.LENGTH_SHORT).show();return;}
        JSONObject all=stock();Iterator<String> it=all.keys();while(it.hasNext()){JSONObject f=all.optJSONObject(it.next());if(f!=null&&code.equals(f.optString("barcode"))){edit(f,false);return;}}
        Toast.makeText(a,"Szukam produktu w Open Food Facts",Toast.LENGTH_SHORT).show();
        new Thread(()->{
            JSONObject row=new JSONObject();
            try{
                JSONObject p=fetch("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=product_name,brands,quantity").optJSONObject("product");
                if(p!=null){
                    String name=p.optString("product_name").trim(),brand=p.optString("brands").trim();
                    String quantity=p.optString("quantity").toLowerCase(Locale.ROOT);
                    String unit=quantity.matches(".*[0-9] *([mc]l|l).*")?"ml":"g";
                    row.put("name",(name+" "+brand).trim()).put("unit",unit).put("g",0);
                }
            }catch(Exception ignored){}
            try{row.put("barcode",code);}catch(Exception ignored){}
            a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())edit(row,true);});
        }).start();
    }
    static String chain(JSONObject loc){
        String n=(loc.optString("osm_name")+" "+loc.optString("osm_brand")).toLowerCase(Locale.ROOT);
        if(n.contains("biedronka"))return "Biedronka";
        if(n.contains("kaufland"))return "Kaufland";
        return "";
    }
    static String enc(String s)throws Exception{return java.net.URLEncoder.encode(s,"UTF-8");}
    JSONArray observed(String code)throws Exception{return observedBy("product_code",code);}
    JSONArray observedBy(String field,String value)throws Exception{
        JSONArray result=new JSONArray();String since=java.time.LocalDate.now().minusDays(90).toString();
        int successful=0;
        for(String store:new String[]{"Biedronka","Kaufland"}){
            String url="https://prices.openfoodfacts.org/api/v1/prices?"+field+"="+enc(value)+"&currency=PLN&location__osm_address_country_code=pl&date__gte="+since+"&location__osm_name__like="+store+"&ordering=-date";
            JSONArray records;
            try{records=fetch(url).optJSONArray("results");if(records==null)continue;successful++;}catch(Exception e){continue;}
            int count=0;boolean regular=false;
            for(int i=0;i<records.length()&&count<10;i++){
                JSONObject p=records.optJSONObject(i);if(p==null||!value.equals(p.optString(field))||!"PLN".equals(p.optString("currency")))continue;
                JSONObject loc=p.optJSONObject("location");if(loc==null||!store.equals(chain(loc))||!"pl".equalsIgnoreCase(loc.optString("osm_address_country_code")))continue;
                double price=p.optDouble("price",-1);if(!Double.isFinite(price)||price<=0)continue;
                String date=p.optString("date");try{java.time.LocalDate parsed=java.time.LocalDate.parse(date);if(parsed.isBefore(java.time.LocalDate.parse(since))||parsed.isAfter(java.time.LocalDate.now()))continue;}catch(Exception e){continue;}
                boolean discount=p.optBoolean("price_is_discounted");if(!discount&&regular)continue;
                JSONObject row=new JSONObject().put("store",store).put("city",loc.optString("osm_address_city")).put("address",loc.optString("osm_display_name")).put("date",date).put("price",price).put("per",p.optString("price_per")).put("discount",discount).put("id",p.optLong("id",0));
                double before=p.optDouble("price_without_discount",-1);
                if(discount&&Double.isFinite(before)&&before>=price)row.put("regular",before);
                JSONObject product=p.optJSONObject("product");
                if(product!=null){row.put("variant",(product.optString("product_name")+" "+product.optString("brands")+" "+product.optString("quantity")).trim());}
                if(field.equals("product_code")&&(row.optString("per").isEmpty()||row.optString("per").equalsIgnoreCase("null")))row.put("per","UNIT");
                result.put(row);count++;if(!discount)regular=true;
                if(count>=3&&regular)break;
            }
        }
        if(successful==0)throw new java.io.IOException("no price response");
        return result;
    }
    void sync(JSONObject f){
        String code=f.optString("barcode");if(!code.matches("[0-9]{8,14}")){Toast.makeText(a,"Uzupełnij kod EAN produktu.",Toast.LENGTH_SHORT).show();return;}
        if(syncing){Toast.makeText(a,"Trwa synchronizacja",Toast.LENGTH_SHORT).show();return;}
        syncing=true;Toast.makeText(a,"Pobieram obserwacje cen z Open Prices",Toast.LENGTH_SHORT).show();
        new Thread(()->{try{
            JSONArray results=observed(code);
            a.runOnUiThread(()->{syncing=false;try{JSONObject all=data(OFFERS);all.put(code,new JSONObject().put("checked",java.time.LocalDate.now().toString()).put("records",results));save(OFFERS,all);}catch(Exception ignored){}if(!a.isDestroyed()&&!a.isFinishing())showOffers(f);});
        }catch(Exception e){a.runOnUiThread(()->{syncing=false;Toast.makeText(a,"Nie udało się odświeżyć cen. Zachowano poprzednie dane.",Toast.LENGTH_LONG).show();});}}).start();
    }
    void showOffers(JSONObject f){
        JSONObject cached=data(OFFERS).optJSONObject(f.optString("barcode"));JSONArray records=cached==null?null:cached.optJSONArray("records");
        StringBuilder text=new StringBuilder("Open Prices / Open Food Facts — ceny zgłaszane przez użytkowników. Nie potwierdzają aktualnej dostępności ani ceny przy kasie.\n");
        if(cached!=null)text.append("\nSprawdzono: ").append(cached.optString("checked")).append("\n");
        if(records==null||records.length()==0)text.append("\nBrak zapisanych obserwacji z ostatnich 90 dni dla tego EAN.");
        else for(int i=0;i<records.length();i++){JSONObject p=records.optJSONObject(i);if(p==null)continue;text.append("\n").append(p.optString("store")).append(" • ").append(p.optString("city")).append("\n").append(SmartShopping.money(p.optDouble("price"))).append(p.optBoolean("discount")?" (promocja)":"").append(" • ").append(p.optString("date")).append("\n").append(p.optString("address")).append("\n");}
        new AlertDialog.Builder(a).setTitle(f.optString("name")).setMessage(text.toString()).setNegativeButton("Zamknij",null).setNeutralButton("Źródło",(d,w)->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://prices.openfoodfacts.org/")));}catch(Exception ignored){}}).setPositiveButton("Odśwież",(d,w)->sync(f)).show();
    }
    void consume(JSONObject f){
        double q=f.optDouble("g",0);EditText e=ui().input("Zużyta ilość",SmartShopping.num(q),true);
        new AlertDialog.Builder(a).setTitle("Odejmij zużytą ilość").setMessage(f.optString("name")+" • "+SmartShopping.unit(f)).setView(e).setNegativeButton("Anuluj",null).setPositiveButton("Odejmij",(d,w)->{try{double amount=ui().parse(e,0);if(amount<=0||amount>q)throw new IllegalArgumentException();set(f,q-amount,null,null,null);open();}catch(Exception ex){Toast.makeText(a,"Ilość musi być większa od zera i nie większa niż zapas",Toast.LENGTH_SHORT).show();}}).show();
    }
    void render(LinearLayout host){
        SmartShopping u=ui();host.setPadding(u.dp(6),u.dp(8),u.dp(6),u.dp(12));host.addView(u.text("Magazyn produktów",25,SmartShopping.TEXT,true));
        host.addView(u.text("Twój zapas domowy • ceny sklepowe z Open Prices",13,SmartShopping.MUTED,false));
        u.action(host,"← Lista zakupów",()->{a.tab="Zakupy";a.render();});
        u.action(host,"JoyFood • 11 smaków i liczba opakowań",()->new WeekPlan(a).inventory());
        u.action(host,"+ Dodaj produkt",()->edit(new JSONObject(),true));
        u.action(host,"Skanuj kod kreskowy",()->scan());u.action(host,"Wpisz EAN",()->manualCode());
        JSONObject all=stock();ArrayList<JSONObject> rows=new ArrayList<>();Iterator<String> it=all.keys();while(it.hasNext()){JSONObject f=all.optJSONObject(it.next());if(f!=null)rows.add(f);}
        rows.sort((x,y)->x.optString("name").compareToIgnoreCase(y.optString("name")));
        for(JSONObject f:rows){
            LinearLayout card=u.column();card.setPadding(u.dp(12),u.dp(8),u.dp(12),u.dp(8));card.setBackground(u.bg(SmartShopping.PAPER,16));u.gap(host,8);host.addView(card);
            card.addView(u.text(f.optString("name"),17,SmartShopping.TEXT,true));
            card.addView(u.text("W domu: "+SmartShopping.num(f.optDouble("g",0))+" "+SmartShopping.unit(f)+"  •  "+f.optString("shop","Do wyboru"),15,SmartShopping.GREEN,true));
            String expiry=f.optString("expiry");if(!expiry.isEmpty()){String label="Termin: "+expiry;try{long days=java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(),java.time.LocalDate.parse(expiry));if(days<0)label+=" — po terminie";else if(days<=3)label+=" — zostało "+days+" dni";}catch(Exception ignored){}card.addView(u.text(label,13,SmartShopping.MUTED,false));}
            u.action(card,"Edytuj stan / EAN",()->edit(f,false));
            if(f.optDouble("g",0)>0)u.action(card,"Odejmij zużyty produkt",()->consume(f));
            if(f.optString("barcode").matches("[0-9]{8,14}"))u.action(card,"Ceny Biedronka / Kaufland",()->showOffers(f));
        }
        if(rows.isEmpty())host.addView(u.text("Dodaj produkty, które rzeczywiście masz w domu. Możesz również przyjąć kupione pozycje z listy zakupów.",15,SmartShopping.MUTED,false));
        host.addView(u.text("Zapas zmienia się po przyjęciu zakupu lub ręcznym odjęciu zużycia. Dopasowanie do zakupów: identyczna nazwa i jednostka. Brak danych nie oznacza braku produktu w sklepie.",12,SmartShopping.MUTED,false));
    }
}
