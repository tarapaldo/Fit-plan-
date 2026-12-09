"""Targeted previews of 20 candidate clips, not a bulk library mirror.
No key, signed URL or original clip is retained in the output.
"""
import json, os, pathlib, subprocess, tempfile, time
import urllib.request, urllib.parse, urllib.error
KEY=os.environ.get("CROSSFITOS_API_KEY","").strip()
if not KEY: raise SystemExit("Missing CROSSFITOS_API_KEY")
BASE="https://crossfitos.com/api/v1/exercises"
OUT=pathlib.Path("app/src/main/assets/anatomical_exercises")
OUT.mkdir(exist_ok=True)
def api(path):
    req=urllib.request.Request(BASE+path,headers={"Authorization":"Bearer "+KEY,"Accept":"application/json"})
    for n in range(3):
        try:
            with urllib.request.urlopen(req,timeout=30) as f:return json.load(f)
        except urllib.error.HTTPError as e:
            if e.code==429 and n<2: time.sleep(min(60,int(e.headers.get("Retry-After","5"))))
            else: raise RuntimeError("API HTTP "+str(e.code)) from None
def media(url, target):
    if urllib.parse.urlsplit(url).scheme!="https":raise ValueError("Invalid media URL")
    with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"FitPlan/0.78"}),timeout=45) as f:
        content=f.read(25*1024*1024+1)
    if len(content)>25*1024*1024:raise ValueError("Media too large")
    target.write_bytes(content)

from PIL import Image, ImageChops, ImageStat
import unicodedata, re, math
SELECTED=json.loads("[[\"Przysiad do krzesła\",\"Bez sprzętu\",\"box-squat\"],[\"Przysiad\",\"Bez sprzętu\",\"bodyweight-squat\"],[\"Pompki przy ścianie\",\"Bez sprzętu\",\"wall-push-ups\"],[\"Unoszenie bioder\",\"Bez sprzętu\",\"glute-bridge\"],[\"Wspięcia na palce\",\"Bez sprzętu\",\"bodyweight-calf-raise\"],[\"Skłon biodrowy\",\"Bez sprzętu\",\"bodyweight-good-morning\"],[\"Spięcia brzucha\",\"Bez sprzętu\",\"crunches\"],[\"Deska na przedramionach\",\"Bez sprzętu\",\"plank\"],[\"Goblet squat\",\"Hantle\",\"goblet-squat\"],[\"Uginanie ramion\",\"Hantle\",\"bicep-curl\"],[\"Wiosłowanie hantlem z podparciem\",\"Hantle\",\"single-arm-db-row\"],[\"Wyciskanie nad głowę\",\"Hantle\",\"seated-db-press\"],[\"Wyciskanie siedząc\",\"Maszyny\",\"chest-press-machine\"],[\"Arnoldki\",\"Hantle\",\"arnold-press\"],[\"Unoszenie hantli w przód\",\"Hantle\",\"dumbbell-front-raise\"],[\"Wyciskanie francuskie hantlem siedząc\",\"Hantle\",\"seated-dumbbell-tricep-extension\"],[\"Face pull\",\"Wyciąg\",\"face-pull\"],[\"Uginanie nadgarstków podchwytem\",\"Hantle\",\"wrist-curl\"],[\"Prostowanie nadgarstków nachwytem\",\"Hantle\",\"db-reverse-wrist-curl\"]]")
def slug(s):
    s=unicodedata.normalize("NFD",s.lower().replace("ł","l"))
    return re.sub(r"[^a-z0-9]+","-", "".join(c for c in s if not unicodedata.combining(c))).strip("-")
report=[]
with tempfile.TemporaryDirectory() as tmp:
    work=pathlib.Path(tmp)
    for name,gear,eid in SELECTED:
        dest=OUT/(slug(name)+"__"+slug(gear)+".webp")
        d=api("/"+urllib.parse.quote(eid,safe=""))["data"]
        a=d["attribution"]
        if a["license"]!="CC-BY-SA-4.0":raise ValueError("Unexpected license "+eid)
        if dest.exists():raise ValueError("Refusing to overwrite "+dest.name)
        clip=d.get("clip")
        f=work/"clip.mp4"
        frames=[]
        if clip and clip.get("url"):
            media(clip["url"],f)
            duration=float(subprocess.check_output(["ffprobe","-v","error","-show_entries","format=duration","-of","default=nw=1:nk=1",str(f)],text=True).strip())
            if not math.isfinite(duration) or duration<0.25 or duration>60:raise ValueError("Invalid duration "+eid)
            for i in range(16):
                frame=work/"frame.png"
                subprocess.run(["ffmpeg","-v","error","-y","-ss",str(duration*i/16),"-i",str(f),"-frames:v","1","-vf","scale=320:320:force_original_aspect_ratio=decrease,pad=320:320:(ow-iw)/2:(oh-ih)/2:0x171f24",str(frame)],check=True)
                with Image.open(frame) as im:frames.append(im.convert("RGB").copy())
        elif eid=="plank":
            f=work/"frame.webp";media(d["frames"][0]["url"],f)
            with Image.open(f) as im:
                im=im.convert("RGB");im.thumbnail((320,320));tile=Image.new("RGB",(320,320),(23,31,36));tile.paste(im,((320-im.width)//2,(320-im.height)//2));frames=[tile]*16
        else:raise ValueError("No motion clip "+eid)
        if len(frames)!=16 or any(ImageStat.Stat(im.convert("L")).stddev[0]<5 for im in frames):raise ValueError("Blank frame "+eid)
        if eid!="plank" and max(ImageStat.Stat(ImageChops.difference(frames[0],im).convert("L")).mean[0] for im in frames)<0.4:raise ValueError("No motion "+eid)
        atlas=Image.new("RGB",(1280,1280))
        for i,im in enumerate(frames):atlas.paste(im,((i%4)*320,(i//4)*320))
        atlas.save(dest,"WEBP",quality=88,method=4)
        report.append({"fitplan_name":name,"id":eid,"file":dest.name,"source":d["page_url"],"attribution":a["text"],"license":a["license"],"license_url":a["license_url"],"modifications":"Resized and sampled to 16 frames; padded and encoded as WebP sprite sheet."})
        print("Imported",name,dest.name,flush=True)
        time.sleep(1.1)
if len(report)!=len(SELECTED):raise SystemExit("Incomplete import")
(OUT/"CrossFitOS-source.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
(OUT/"CrossFitOS-LICENSE.txt").write_text("CrossFitOS exercise animations: "+report[0]["attribution"]+"\n"+report[0]["license_url"]+"\nFitPlan modifications: sampling, resizing, padding and WebP encoding. Adapted image assets remain CC BY-SA 4.0.\n",encoding="utf-8")
print("Imported",len(report),"new animations")
