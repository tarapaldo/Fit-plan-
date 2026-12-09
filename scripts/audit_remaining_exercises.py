import json, pathlib, re, time, urllib.request, unicodedata, concurrent.futures
from urllib.parse import urljoin, urlsplit
BASE='https://wger.de/api/v2/'
TARGETS=json.loads("[[\"Przysiad do krzesła\",\"chair squat\",\"sit to stand\",\"box squat bodyweight\"],[\"Przysiad\",\"bodyweight squat\",\"air squat\",\"squat without weights\"],[\"Pompki przy ścianie\",\"wall push up\",\"wall pushup\",\"wall push ups\"],[\"Unoszenie bioder\",\"glute bridge\",\"bodyweight glute bridge\",\"floor hip bridge\"],[\"Wspięcia na palce\",\"standing bodyweight calf raise\",\"bodyweight calf raises\",\"standing calf raise without weights\"],[\"Skłon biodrowy\",\"bodyweight hip hinge\",\"hip hinge\",\"bodyweight good morning\"],[\"Spięcia brzucha\",\"crunch\",\"crunches\",\"floor crunch\",\"abdominal crunch\"],[\"Deska przy ścianie\",\"wall plank\",\"standing wall plank\",\"wall forearm plank\"],[\"Deska na przedramionach\",\"forearm plank\",\"elbow plank\",\"plank on elbows\",\"plank\"],[\"Goblet squat\",\"goblet squat\",\"dumbbell goblet squat\"],[\"Martwy ciąg rumuński\",\"dumbbell romanian deadlift\",\"romanian deadlift with dumbbells\"],[\"Uginanie ramion\",\"standing dumbbell curl\",\"dumbbell biceps curl\",\"dumbbell curl\",\"biceps curl with dumbbells\"],[\"Wiosłowanie hantlem z podparciem\",\"one arm dumbbell row on bench\",\"single arm dumbbell row\",\"one arm dumbbell row\",\"dumbbell row one arm\"],[\"Wyciskanie nad głowę\",\"seated dumbbell shoulder press\",\"dumbbell shoulder press\",\"dumbbell overhead press\"],[\"Wyciskanie sztangi leżąc\",\"barbell bench press\",\"flat barbell bench press\",\"bench press with barbell\",\"bench press\"],[\"Prostowanie nóg\",\"leg extension\",\"seated leg extension\",\"leg extensions\"],[\"Wyciskanie siedząc\",\"machine chest press\",\"seated chest press\",\"chest press machine\"],[\"Prostowanie ramion\",\"cable triceps pushdown\",\"triceps pushdown\",\"triceps pushdowns\",\"cable tricep pushdown\",\"triceps pushdown with rope\"],[\"Marsz na bieżni\",\"walking on treadmill\",\"treadmill walking\",\"treadmill walk\"],[\"Orbitrek\",\"elliptical trainer\",\"elliptical\",\"cross trainer\"],[\"Arnoldki\",\"arnold press\",\"seated arnold press\",\"dumbbell arnold press\"],[\"Unoszenie nóg w zwisie\",\"hanging leg raise\",\"hanging leg raises\",\"hanging knee raise\"],[\"Przyciąganie kolan na ławce\",\"seated bench knee tuck\",\"bench knee tuck\",\"seated knee tuck\"],[\"Spięcia brzucha na maszynie\",\"machine abdominal crunch\",\"abdominal crunch machine\",\"machine crunch\",\"seated machine crunch\"],[\"Ściąganie wyciągu górnego uchwytem neutralnym\",\"neutral grip lat pulldown\",\"close grip neutral lat pulldown\",\"neutral grip pulldown\"],[\"Uginanie ramion młotkowe\",\"dumbbell hammer curl\",\"standing hammer curl\",\"hammer curl\",\"hammer curls\"],[\"Unoszenie hantli w przód\",\"dumbbell front raise\",\"front raise with dumbbells\",\"dumbbell front raises\"],[\"Rozpiętki na maszynie\",\"pec deck fly\",\"machine chest fly\",\"butterfly machine\",\"pec deck\"],[\"Wyciskanie hantli na ławce skośnej\",\"incline dumbbell bench press\",\"incline dumbbell press\"],[\"Wyciskanie francuskie hantlem siedząc\",\"seated dumbbell overhead triceps extension\",\"seated overhead dumbbell triceps extension\",\"seated dumbbell triceps extension\"],[\"Face pull\",\"face pull\",\"cable face pull\",\"face pulls\"],[\"Wykroki w tył\",\"bodyweight reverse lunge\",\"reverse lunge\",\"reverse lunges\"],[\"Uginanie nadgarstków podchwytem\",\"dumbbell wrist curl\",\"seated dumbbell wrist curl\",\"palms up dumbbell wrist curl\"],[\"Prostowanie nadgarstków nachwytem\",\"dumbbell reverse wrist curl\",\"reverse dumbbell wrist curl\",\"palms down dumbbell wrist curl\"],[\"Rower stacjonarny\",\"stationary bike\",\"stationary cycling\",\"exercise bike\",\"stationary bicycle\"]]")
OUT=pathlib.Path('remaining-preview')
OUT.mkdir(exist_ok=True)
def get(url):
    if urlsplit(url).hostname!='wger.de': raise ValueError('Unexpected API host')
    req=urllib.request.Request(url,headers={'User-Agent':'FitPlan exercise atlas license audit/1.0','Accept':'application/json'})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req,timeout=35) as f:return json.load(f)
        except Exception:
            if attempt==2:raise
            time.sleep(2**attempt)
def pages(endpoint):
    url=urljoin(BASE,endpoint+'?limit=100')
    seen=set()
    while url:
        if url in seen: raise RuntimeError('pagination loop')
        seen.add(url)
        obj=get(url)
        yield from obj['results']
        url=urljoin(BASE,obj['next']) if obj.get('next') else None
def norm(s):
    s=unicodedata.normalize('NFKD',str(s).lower())
    return re.sub(r'[^a-z0-9]+',' ',s).strip()
def ident(x):
    return x.get('id') if isinstance(x,dict) else x
licenses={ident(x):x for x in pages('license')}
videos=list(pages('video'))
exercises=list(pages('exerciseinfo'))
equipment={ident(x):x.get('name','') for x in pages('equipment')}
by_ex={}
for v in videos:
    by_ex.setdefault(ident(v.get('exercise')),[]).append(v)
report=[]
for name,*variants in TARGETS:
    accepted={norm(x) for x in variants}
    matches=[]
    for e in exercises:
        names=[e.get('name','')]
        for tr in e.get('translations',[]):
            names.append(tr.get('name',''))
            names.extend(a.get('alias','') if isinstance(a,dict) else a for a in tr.get('aliases',[]))
        hit=[n for n in names if norm(n) in accepted]
        if not hit:continue
        for v in by_ex.get(ident(e),[]):
            lic=licenses.get(ident(v.get('license')), {})
            license_name=lic.get('full_name') or lic.get('short_name') or ''
            license_url=lic.get('url') or ''
            url=v.get('video')
            if not isinstance(url,str) or not url.startswith('https://'):continue
            # Only explicitly open licenses. No inferred license from the application code.
            lu=license_url.lower()
            if not ('creativecommons.org/licenses/by/' in lu or 'creativecommons.org/licenses/by-sa/' in lu or 'creativecommons.org/publicdomain/zero/' in lu):continue
            matches.append({'matched_name':hit[0],'exercise_id':ident(e),'video_id':ident(v),'video':url,'equipment':[equipment.get(ident(q),str(q)) for q in e.get('equipment',[])],'author':v.get('license_author'),'license':license_name,'license_url':license_url,'main':v.get('is_main',False),'duration':v.get('duration')})
    matches.sort(key=lambda x:(not x['main'],str(x['video_id'])))
    report.append({'fitplan_name':name,'search_names':variants,'candidates':matches,'status':'requires visual and equipment review' if matches else 'no exact-name openly licensed video found'})
(OUT/'candidates.json').write_text(json.dumps(report,indent=2,ensure_ascii=False))
lines=['# FitPlan — remaining animation candidates','', 'Exact-name search only; no files are approved for import by this report. Each candidate requires visual, equipment and license verification.','']
for x in report:
    lines.append('## '+x['fitplan_name'])
    if not x['candidates']:lines.append('No matching openly licensed video.')
    for c in x['candidates']:
        lines.append("- "+c['matched_name']+" | equipment: "+", ".join(c['equipment'])+" | "+str(c['author'])+" | "+c['license']+" | "+c['license_url']+" | "+c['video'])
    lines.append('')
(OUT/'review.md').write_text('\n'.join(lines))
print('Catalog:',len(exercises),'videos:',len(videos),'targets:',len(TARGETS),'with candidates:',sum(bool(r['candidates']) for r in report))
