"""Targeted previews of 20 candidate clips, not a bulk library mirror.
No key, signed URL or original clip is retained in the output.
"""
import json, os, pathlib, subprocess, tempfile, time
import urllib.request, urllib.parse, urllib.error
KEY=os.environ.get("CROSSFITOS_API_KEY","").strip()
if not KEY: raise SystemExit("Missing CROSSFITOS_API_KEY")
SELECTED=json.loads("[[\"Przysiad do krzesła\",\"box-squat\"],[\"Przysiad\",\"bodyweight-squat\"],[\"Pompki przy ścianie\",\"wall-push-ups\"],[\"Unoszenie bioder\",\"glute-bridge\"],[\"Wspięcia na palce\",\"bodyweight-calf-raise\"],[\"Skłon biodrowy\",\"bodyweight-good-morning\"],[\"Spięcia brzucha\",\"crunches\"],[\"Deska na przedramionach\",\"plank\"],[\"Goblet squat\",\"goblet-squat\"],[\"Uginanie ramion\",\"bicep-curl\"],[\"Wiosłowanie hantlem z podparciem\",\"single-arm-db-row\"],[\"Wyciskanie nad głowę\",\"seated-db-press\"],[\"Wyciskanie siedząc\",\"chest-press-machine\"],[\"Arnoldki\",\"arnold-press\"],[\"Unoszenie nóg w zwisie\",\"hanging-knee-raise\"],[\"Unoszenie hantli w przód\",\"dumbbell-front-raise\"],[\"Wyciskanie francuskie hantlem siedząc\",\"seated-dumbbell-tricep-extension\"],[\"Face pull\",\"face-pull\"],[\"Uginanie nadgarstków podchwytem\",\"wrist-curl\"],[\"Prostowanie nadgarstków nachwytem\",\"db-reverse-wrist-curl\"]]")
MISSING=json.loads("[[\"Deska przy ścianie\",\"wall plank\",\"wall forearm\",\"standing plank\"],[\"Marsz na bieżni\",\"treadmill\"],[\"Orbitrek\",\"elliptical\",\"cross trainer\"],[\"Przyciąganie kolan na ławce\",\"knee tuck\",\"seated knee\",\"bench knee\"],[\"Spięcia brzucha na maszynie\",\"machine crunch\",\"abdominal machine\",\"ab crunch\"],[\"Ściąganie wyciągu górnego uchwytem neutralnym\",\"pulldown\",\"pull down\"],[\"Rower stacjonarny\",\"stationary bike\",\"cycling\",\"exercise bike\"]]")
BASE="https://crossfitos.com/api/v1/exercises"
OUT=pathlib.Path("crossfitos-selected-review")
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
report=[]
with tempfile.TemporaryDirectory() as tmp:
    for name,eid in SELECTED:
        item={"fitplan_name":name,"id":eid,"status":"pending"}
        try:
            d=api("/"+urllib.parse.quote(eid,safe=""))["data"]
            item.update(name=d["name"],motion=d["motion"],page_url=d["page_url"],attribution=d["attribution"]["text"],license=d["attribution"]["license"],license_url=d["attribution"]["license_url"])
            if item["license"]!="CC-BY-SA-4.0":raise ValueError("Unexpected license")
            clip=d.get("clip")
            if clip and clip.get("url"):
                f=pathlib.Path(tmp)/"clip.mp4"
                media(clip["url"],f)
                subprocess.run(["ffmpeg","-v","error","-y","-i",str(f),"-vf","fps=3,scale=256:256:force_original_aspect_ratio=decrease,pad=256:256:(ow-iw)/2:(oh-ih)/2:white,tile=4x2","-frames:v","1",str(OUT/(eid+".jpg"))],check=True)
            else:
                f=pathlib.Path(tmp)/"frame.webp"
                media(d["frames"][0]["url"],f)
                subprocess.run(["ffmpeg","-v","error","-y","-i",str(f),"-vf","scale=384:384:force_original_aspect_ratio=decrease,pad=384:384:(ow-iw)/2:(oh-ih)/2:white","-frames:v","1",str(OUT/(eid+".jpg"))],check=True)
            item["status"]="preview ready; visual approval required"
        except Exception as e:
            item["status"]="preview failed: "+type(e).__name__
        report.append(item)
        print(name,item["status"])
        time.sleep(1.1)
(OUT/"review.json").write_text(json.dumps(report,ensure_ascii=False,indent=2))
remaining=[]
for name,*qs in MISSING:
    hits={}
    for q in qs:
        for x in api("?"+urllib.parse.urlencode({"q":q,"limit":50}))["data"]:
            hits[x["id"]]={k:x.get(k) for k in ("id","name","motion","page_url")}
        time.sleep(1.1)
    remaining.append({"fitplan_name":name,"candidates":list(hits.values())})
    print(name,len(hits),"additional candidates")
(OUT/"remaining.json").write_text(json.dumps(remaining,ensure_ascii=False,indent=2))
