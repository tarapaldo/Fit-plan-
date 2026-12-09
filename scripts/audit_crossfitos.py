"""Search only the 27 missing FitPlan exercises using the documented CrossFitOS API.
No media mirroring, no asset writes, no signed URLs or secrets in the report.
Candidate IDs must be reviewed for equipment, posture and actual motion before import.
"""
import json, os, pathlib, time, urllib.parse, urllib.request, urllib.error
KEY=os.environ.get("CROSSFITOS_API_KEY","").strip()
if not KEY:
    raise SystemExit("Missing CROSSFITOS_API_KEY repository Actions secret.")
TARGETS=json.loads("[[\"Przysiad do krzesła\",\"chair squat\",\"sit to stand\",\"box squat bodyweight\"],[\"Przysiad\",\"bodyweight squat\",\"air squat\",\"squat without weights\"],[\"Pompki przy ścianie\",\"wall push up\",\"wall pushup\",\"wall push ups\"],[\"Unoszenie bioder\",\"glute bridge\",\"bodyweight glute bridge\",\"floor hip bridge\"],[\"Wspięcia na palce\",\"standing bodyweight calf raise\",\"bodyweight calf raises\",\"standing calf raise without weights\"],[\"Skłon biodrowy\",\"bodyweight hip hinge\",\"hip hinge\",\"bodyweight good morning\"],[\"Spięcia brzucha\",\"crunch\",\"crunches\",\"floor crunch\",\"abdominal crunch\"],[\"Deska przy ścianie\",\"wall plank\",\"standing wall plank\",\"wall forearm plank\"],[\"Deska na przedramionach\",\"forearm plank\",\"elbow plank\",\"plank on elbows\",\"plank\"],[\"Goblet squat\",\"goblet squat\",\"dumbbell goblet squat\"],[\"Uginanie ramion\",\"standing dumbbell curl\",\"dumbbell biceps curl\",\"dumbbell curl\",\"biceps curl with dumbbells\"],[\"Wiosłowanie hantlem z podparciem\",\"one arm dumbbell row on bench\",\"single arm dumbbell row\",\"one arm dumbbell row\",\"dumbbell row one arm\"],[\"Wyciskanie nad głowę\",\"seated dumbbell shoulder press\",\"dumbbell shoulder press\",\"dumbbell overhead press\"],[\"Wyciskanie siedząc\",\"machine chest press\",\"seated chest press\",\"chest press machine\"],[\"Marsz na bieżni\",\"walking on treadmill\",\"treadmill walking\",\"treadmill walk\"],[\"Orbitrek\",\"elliptical trainer\",\"elliptical\",\"cross trainer\"],[\"Arnoldki\",\"arnold press\",\"seated arnold press\",\"dumbbell arnold press\"],[\"Unoszenie nóg w zwisie\",\"hanging leg raise\",\"hanging leg raises\",\"hanging knee raise\"],[\"Przyciąganie kolan na ławce\",\"seated bench knee tuck\",\"bench knee tuck\",\"seated knee tuck\"],[\"Spięcia brzucha na maszynie\",\"machine abdominal crunch\",\"abdominal crunch machine\",\"machine crunch\",\"seated machine crunch\"],[\"Ściąganie wyciągu górnego uchwytem neutralnym\",\"neutral grip lat pulldown\",\"close grip neutral lat pulldown\",\"neutral grip pulldown\"],[\"Unoszenie hantli w przód\",\"dumbbell front raise\",\"front raise with dumbbells\",\"dumbbell front raises\"],[\"Wyciskanie francuskie hantlem siedząc\",\"seated dumbbell overhead triceps extension\",\"seated overhead dumbbell triceps extension\",\"seated dumbbell triceps extension\"],[\"Face pull\",\"face pull\",\"cable face pull\",\"face pulls\"],[\"Uginanie nadgarstków podchwytem\",\"dumbbell wrist curl\",\"seated dumbbell wrist curl\",\"palms up dumbbell wrist curl\"],[\"Prostowanie nadgarstków nachwytem\",\"dumbbell reverse wrist curl\",\"reverse dumbbell wrist curl\",\"palms down dumbbell wrist curl\"],[\"Rower stacjonarny\",\"stationary bike\",\"stationary cycling\",\"exercise bike\",\"stationary bicycle\"]]")
def search(query):
    url="https://crossfitos.com/api/v1/exercises?"+urllib.parse.urlencode({"q":query,"limit":20})
    req=urllib.request.Request(url,headers={"Authorization":"Bearer "+KEY,"Accept":"application/json"})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req,timeout=30) as f:
                obj=json.load(f)
            items=obj.get("data")
            if not isinstance(items,list):
                raise ValueError("Unexpected list response")
            return [{"id":x["id"],"name":x["name"],"motion":x.get("motion"),"page_url":x.get("page_url")} for x in items]
        except urllib.error.HTTPError as e:
            if e.code==429 and attempt<2:
                time.sleep(min(60,int(e.headers.get("Retry-After","5"))))
            else:
                raise RuntimeError("CrossFitOS HTTP "+str(e.code)) from None
    raise RuntimeError("CrossFitOS rate limit")
report=[]
for name,*variants in TARGETS:
    hits={}
    for query in variants[:3]:
        for row in search(query):
            hits[row["id"]]=row
        time.sleep(1.1)
    report.append({"fitplan_name":name,"candidates":list(hits.values()),"status":"visual review required"})
    print(name, len(hits), "candidates")
out=pathlib.Path("crossfitos-review")
out.mkdir(exist_ok=True)
(out/"candidates.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
print("Targets:",len(report),"with candidates:",sum(bool(x["candidates"]) for x in report))
