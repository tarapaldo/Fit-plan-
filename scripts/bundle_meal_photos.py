"""Bundle curated, openly licensed illustrative food photographs and credits."""
import html, io, json, re, time, urllib.parse, urllib.request
from pathlib import Path
from PIL import Image, ImageOps

PHOTOS = json.loads("{\"0\":[\"Liat Portal for Foodie Disorder - Smoked mackerel bagel with avocado and egg.jpg\"],\"1\":[\"Smoked chicken and avocado wrap.jpg\"],\"2\":[\"Grilled salmon, potato, and salad - Auckland, New Zealand.jpg\",\"Oak-Roasted Salmon With Potato Salad (3119136452).jpg\"],\"3\":[\"Chicken Pesto Pasta.jpg\"],\"4\":[\"Tuna & Boiled Egg Caesar Salad.jpg\"],\"5\":[\"Pesto chicken wrap.jpg\"],\"6\":[\"Liat Portal for Foodie Disorder - Open sandwich with smoked salmon, avocado, and coleslaw.jpg\"],\"7\":[\"20220822 Broodje gezond (cropped).jpg\",\"Ham and cheese sandwich.jpg\"],\"8\":[\"Liat Portal for Foodie Disorder - Cottage cheese and vegetables on rice cakes.jpg\",\"Wholegrain toast with cottage cheese and avocado.jpeg\"],\"9\":[\"Tuna olive and avocado sandwich.jpg\"],\"10\":[\"Yogurt fruit bowl.jpg\",\"Banana Oatmeal Breakfast Bowl (44302857265).jpg\"],\"11\":[\"Liat Portal for Foodie Disorder - Egg sandwich with fresh vegetables.jpg\",\"Egg Sandwich with Vegetables, Mar 2026.jpg\"],\"12\":[\"Пилешки врап.jpg\",\"Chicken roll with vegetables & goat cheese (5742199145).jpg\",\"Chicken and mixed vegetables on tortillas - Massachusetts.jpg\"],\"13\":[\"Salad with beans and tuna.jpg\"],\"14\":[\"Tofu Ricotta Spinach Tortellini with Garlic and Olive Tomato Sauce (3978559923).jpg\",\"Tortelloni.jpg\"],\"15\":[\"Parboiled rice with chicken, peppers, cucurbita, peas and tomato.jpg\",\"Rice, with Chicken Veggies.jpg\"],\"16\":[\"Fresh Chicken in Tomato Sauce Pasta.jpg\"],\"17\":[\"Tortelloni tomatosauce2.JPG\"],\"18\":[\"Salad with beans and tuna.jpg\"],\"19\":[\"Pasta with tuna and tomatoes (21166418558).jpg\",\"Pasta with tomato sauce, capers and tuna (50540741211).jpg\"],\"20\":[\"Lasagna bolognese.jpg\"],\"21\":[\"Tortellini met ham, Winschoten (2022) 01.jpg\"],\"22\":[\"Torteliny.jpg\",\"Tortelloni.jpg\"],\"23\":[\"Spaghetti bolognese pasta.jpg\",\"Bolognese spaghetti.jpg\"],\"24\":[\"Grilled Chicken Sandwich.jpg\"],\"25\":[\"Cottage cheese and kabanos breakfast.jpg\"],\"26\":[\"Sandwich. Tomato and mozarella.JPG\"],\"27\":[\"Banana chocolate pudding (13416365053).jpg\"],\"28\":[\"-2013-07-03 Ham mozzarella and tomato salad, Cromer.JPG\"]}")
DEST = Path("app/src/main/assets/meal_photos")
DEST.mkdir(parents=True, exist_ok=True)
UA = "FitPlanAndroid/0.87 (https://github.com/tarapaldo/Fit-plan-; bundled Wikimedia Commons credits)"
API = "https://commons.wikimedia.org/w/api.php"
def get(url, limit):
    for attempt in range(3):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(request, timeout=16) as response:
                data = response.read(limit+1)
            if len(data)>limit: raise ValueError("file too large")
            return data
        except Exception:
            if attempt==2: raise
            time.sleep(2**attempt)
def clean(s):
    return html.unescape(re.sub(r"<[^>]*>", "", s or "")).strip()
def metadata(names):
    params = {"action":"query","format":"json","formatversion":"2","prop":"imageinfo","iiprop":"url|size|extmetadata","iiurlwidth":"1280","titles":"|".join("File:"+n for n in names),"redirects":"1"}
    raw=json.loads(get(API+"?"+urllib.parse.urlencode(params), 8_000_000))
    query=raw["query"]
    aliases={x["from"]:x["to"] for x in query.get("normalized",[])+query.get("redirects",[])}
    pages={p["title"]:p["imageinfo"][0] for p in query["pages"] if p.get("imageinfo")}
    result={}
    for name in names:
        key="File:"+name
        for _ in range(4):
            if key not in aliases: break
            key=aliases[key]
        if key in pages: result[name]=pages[key]
    return result
names=list(dict.fromkeys(n for choices in PHOTOS.values() for n in choices))
info={}
for i in range(0,len(names),20):
    try: info.update(metadata(names[i:i+20]))
    except Exception as exc: print("Metadata batch failed:",exc,flush=True)
credits={}
for key, choices in PHOTOS.items():
    for name in choices:
        try:
            m=info[name]
            ext=m.get("extmetadata",{})
            field=lambda k:clean(ext.get(k,{}).get("value",""))
            license=field("LicenseShortName")
            license_url=field("LicenseUrl")
            artist=field("Artist") or field("Credit")
            if not (license.startswith(("CC BY","CC0")) or license in ("Public domain","PDM")): raise ValueError("license not allowed: "+license)
            if license.startswith("CC BY") and (not artist or not license_url): raise ValueError("missing attribution")
            source=m["descriptionurl"]
            picture=None
            for url in dict.fromkeys([m.get("thumburl"),m.get("url")]):
                if not url: continue
                try:
                    raw=get(url,32_000_000)
                    with Image.open(io.BytesIO(raw)) as opened:
                        image=ImageOps.exif_transpose(opened).convert("RGB")
                    if min(image.size)<768 or max(image.size)<1024: raise ValueError("resolution too small")
                    if image.width/image.height < 1024/768 and image.width < 1024: raise ValueError("crop would upscale")
                    picture=ImageOps.fit(image,(1024,768),Image.Resampling.LANCZOS)
                    break
                except Exception as exc: print("Image candidate failed:",name,exc,flush=True)
            if picture is None: raise ValueError("no sufficiently sharp image")
            picture.save(DEST/f"photo{key}.webp","WEBP",quality=88,method=4)
            thumb=ImageOps.fit(picture,(320,320),Image.Resampling.LANCZOS)
            thumb.save(DEST/f"thumb{key}.webp","WEBP",quality=83,method=4)
            credits[key]={"title":name,"artist":artist,"license":license,"licenseUrl":license_url,"source":source}
            print(f"OK {key}: {name}",flush=True)
            break
        except Exception as exc: print("Skipped",key,name,exc,flush=True)
    time.sleep(.25)
(DEST/"credits.json").write_text(json.dumps(credits,ensure_ascii=False,indent=2),encoding="utf-8")
missing=sorted(set(PHOTOS)-set(credits),key=int)
print(f"Meal photos: {len(credits)}/{len(PHOTOS)}; missing IDs: {missing}",flush=True)
import os
if os.getenv("GITHUB_STEP_SUMMARY"):
    with open(os.environ["GITHUB_STEP_SUMMARY"],"a") as summary:
        summary.write(f"### Meal photographs: {len(credits)}/{len(PHOTOS)}\\nMissing: {missing}\\n")
# Do not publish a cosmetic update that contains no new photographs.
if len(credits)<20 or "12" not in credits:
    raise SystemExit("Insufficient photo coverage; refusing to publish an incomplete image pack")
