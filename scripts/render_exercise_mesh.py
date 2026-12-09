"""Bake exercise illustrations using the CC0 MakeHuman base mesh and rig.
No Internet access is required by the Android app. Run in CI with Mesa/EGL.
Pose data is illustrative, not motion capture or a validated technique atlas.
"""
from pathlib import Path
import urllib.request, json, re, math, os
import numpy as np
from PIL import Image
import moderngl
from exercise_equipment import equipment

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'app/src/main/assets/exercise_mesh'
OUT.mkdir(parents=True,exist_ok=True)
URL='https://raw.githubusercontent.com/makehumancommunity/makehuman/a8bc2d54ff0ac92e78ff71431b1023eda42bf482/'
def load(path):
    cached=Path(os.environ.get('FITPLAN_MODEL_CACHE', OUT/'.sources'))/Path(path).name
    if cached.exists(): return cached.read_text()
    with urllib.request.urlopen(URL+path,timeout=60) as f:
        return f.read().decode('utf-8')
obj=load('makehuman/data/3dobjs/base.obj')
rig=json.loads(load('makehuman/data/rigs/default.mhskel'))
weights=json.loads(load('makehuman/data/rigs/default_weights.mhw'))['weights']
v=[]; faces=[]; group=''
for line in obj.splitlines():
    p=line.split()
    if not p: continue
    if p[0]=='v': v.append([float(x) for x in p[1:4]])
    elif p[0]=='g': group=p[1]
    elif p[0]=='f' and group=='body':
        f=[int(x.split('/')[0])-1 for x in p[1:]]
        faces.extend((f[0],f[i],f[i+1]) for i in range(1,len(f)-1))
v=np.array(v,dtype=np.float32); faces=np.array(faces,dtype=np.int32)
assert len(faces)>10000
# Shape the neutral topology before deriving joint centres and skinning it.
for shape in ('caucasian-male-young', 'universal-male-young-maxmuscle-averageweight'):
    for row in load('makehuman/data/targets/macrodetails/'+shape+'.target').splitlines():
        if row and row[0].isdigit():
            index, *delta = row.split()
            v[int(index)] += np.asarray(delta, dtype=np.float32)
# MakeHuman axes -> exercise illustration axes: forward, down, lateral.
def world(a):
    a=np.asarray(a)
    return np.stack((a[...,2],-a[...,1],a[...,0]),axis=-1)*9.0
V=world(v)
def joint(bone,edge='head'):
    return world(v[rig['joints'][rig['bones'][bone][edge]]].mean(axis=0))
def unit(a):
    return np.asarray(a)/max(float(np.linalg.norm(a)),1e-8)
# Coarsen the original skin weights to the illustrated joints, preserving smooth
# weighted transitions instead of cutting the body into disconnected pieces.
names=['torso','head']
for side in ('L','R'):
    names += [p+side for p in ('upperarm','lowerarm','hand','upperleg','lowerleg','foot')]
def part(n):
    if n.startswith(('neck','head','jaw','eye','special','oculi','orbicularis','oris','risorius','temporalis','tongue','levator')): return 'head'
    side=n[-1]
    if side in 'LR':
        for p in ('upperarm','lowerarm','upperleg','lowerleg','foot'):
            if n.startswith(p): return p+side
        if n.startswith(('wrist','finger','metacarpal')): return 'hand'+side
        if n.startswith('toe'): return 'foot'+side
    return 'torso'
W=np.zeros((len(v),len(names)),dtype=np.float32)
for bone,items in weights.items():
    i=names.index(part(bone))
    for idx,wt in items: W[idx,i]+=wt
s=W.sum(axis=1)
W[s<1e-7,0]=1
W/=W.sum(axis=1,keepdims=True)
used=np.unique(faces)
assert np.all(s[used]>0)
# Rest anchors from the licensed joint definitions.
hip=joint('spine05'); neck=joint('neck01'); head=joint('head','tail')*.52+joint('head')*.48
rest={'torso':(hip,neck),'head':(neck,head)}
for side in ('L','R'):
    shoulder=joint('upperarm01.'+side); elbow=joint('lowerarm01.'+side)
    wrist=joint('wrist.'+side); hand=joint('wrist.'+side,'tail')
    h=joint('upperleg01.'+side); k=joint('lowerleg01.'+side); foot=joint('foot.'+side)
    toe=joint('foot.'+side,'tail')
    rest.update({'upperarm'+side:(shoulder,elbow),'lowerarm'+side:(elbow,wrist),
        'hand'+side:(wrist,hand),'upperleg'+side:(h,k),'lowerleg'+side:(k,foot),'foot'+side:(foot,toe)})
def rotation(a,b):
    a=unit(a); b=unit(b); q=np.cross(a,b); d=float(np.clip(a@b,-1,1))
    if d < -0.99999:
        axis=unit(np.cross(a,[1,0,0] if abs(a[0])<.9 else [0,1,0]))
        return 2*np.outer(axis,axis)-np.eye(3)
    K=np.array([[0,-q[2],q[1]],[q[2],0,-q[0]],[-q[1],q[0],0]])
    return np.eye(3)+K+K@K/(1+d)
def deform(target, grip=False):
    result=np.zeros_like(V)
    for i,n in enumerate(names):
        a,b=rest[n]; c,d=target[n]; x=b-a; y=d-c
        u=unit(x); R=rotation(x,y)
        stretch=np.clip(np.linalg.norm(y)/max(np.linalg.norm(x),1e-8),.75,1.30)
        T=R@(np.eye(3)+(stretch-1)*np.outer(u,u))
        points=V
        if grip and n.startswith('hand') and (grip is True or n[-1] in grip):
            # Fold distal fingers back toward the palm around the knuckle line.
            forward=unit(b-a)
            along=(V-a)@forward
            bend=np.maximum(along-4,0)
            points=V-1.45*bend[:,None]*forward
        result+=((points-a)@T.T+c)*W[:,i:i+1]
    return result
def pose(p,k,t,name):
    p=np.asarray(p,dtype=float).reshape(7,2)
    def P(i,z=0): return np.array([*p[i],z])
    H,N,A=P(2),P(1),P(0)
    if k=='wrist':
        N=np.array([112,71,0])
        A=np.array([120,50,0])
    torso=unit(N-H)
    target={'torso':(H,N),'head':(N,A)}
    for side,sign in [('L',1),('R',-1)]:
        sh=N-torso*7+np.array([0,0,sign*17])
        el=P(3,sign*19); hand=P(4,sign*19)
        if name in ("Uginanie ramion","Uginanie ramion młotkowe","Uginanie ramion ze sztangą"):
            el=sh+np.array([3,27,sign*1.5])
            angle=.10+2.10*t
            hand=el+np.array([25*math.sin(angle),25*math.cos(angle),sign*2])
        if name=='Goblet squat':
            hand[2]=sign*4
        if k in ('bench','barbench'):
            # Both hands follow a fixed-width grip. Elbows travel outward at
            # the bottom and settle under the wrists near lockout.
            el=np.array([82+2*t,102-27*t,sign*(33-10*t)])
            hand=np.array([84-5*t,77-27*t,sign*23])
        if k=='pecdeck':
            el[2]=sign*(37-19*t); hand[2]=sign*(40-33*t)
        if k=='lateral':
            el=sh+np.array([0,28*(1-t),sign*26*t])
            hand=el+np.array([0,29*(1-t),sign*29*t])
        if side=='R' and k=='rowbench':
            el=np.array([171,91,-12]);hand=np.array([171,129,-12])
        hp=H+np.array([0,0,sign*10]); knee=P(5,sign*10); ft=P(6,sign*10)
        if side=='R' and k=='lunge':
            knee=(1-t)*knee+t*np.array([83,145,-10])
            ft=(1-t)*ft+t*np.array([56,169,-10])
        # Opposite pedals/strides are half a revolution apart.
        if k in ('bike','elliptical','treadmill'):
            theta=2*math.pi*t+(math.pi if side=='R' else 0)
            if k=='bike':
                ft[:2]=[117+19*math.cos(theta),141+19*math.sin(theta)]
            else:
                travel=26 if k=='treadmill' else 33
                ft[:2]=[110+travel*math.cos(theta),
                        169-(10 if k=='treadmill' else 14)*max(0,math.sin(theta))]
                el[0]=sh[0]+7-16*math.cos(theta)
                hand[0]=sh[0]+20-22*math.cos(theta)
            delta=ft[:2]-hp[:2]
            length=np.linalg.norm(delta)
            upper,lower=40,38
            along=(upper**2-lower**2+length**2)/(2*length)
            lift=math.sqrt(max(0,upper**2-along**2))
            knee[:2]=hp[:2]+(along*delta+lift*np.array([delta[1],-delta[0]]))/length
        # Hand coordinates in the original illustration are grip centres.
        wrist=hand-unit(hand-el)*6
        if k=='wrist':
            el=np.array([107,100,sign*10])
            wrist=np.array([143,105,sign*10])
            angle=math.radians(42-85*t)
            hand=wrist+7*np.array([math.cos(angle),math.sin(angle),0])
        ankle=ft-np.array([0,4,0])
        if k=='calf' or k=='seatedcalf':
            toe_direction=np.array([5-3*t,3+6*t,0])
        else:
            toe_direction=np.array([5,3,0])
        target.update({'upperarm'+side:(sh,el),'lowerarm'+side:(el,wrist),
          'hand'+side:(wrist,hand),'upperleg'+side:(hp,knee),
          'lowerleg'+side:(knee,ankle),'foot'+side:(ankle,ankle+toe_direction)})
    return target
# Experimental explicit 3D joint constraints for the two back exercises.
def joint_length(name):
    a,b=rest[name]
    return float(np.linalg.norm(b-a))

def two_link(root,end,l1,l2,pole):
    delta=np.asarray(end)-root
    d=float(np.linalg.norm(delta))
    axis=unit(delta)
    d=np.clip(d,abs(l1-l2)+.05,l1+l2-.05)
    end=root+axis*d
    side=unit(np.asarray(pole)-axis*np.dot(pole,axis))
    along=(l1*l1-l2*l2+d*d)/(2*d)
    elbow=root+axis*along+side*math.sqrt(max(0,l1*l1-along*along))
    return elbow,end

def constrained_back(target,k,t):
    result=target.copy()
    if k=='rowbench':
        side='R'
        ul,ll,fo='upperleg'+side,'lowerleg'+side,'foot'+side
        hip=result[ul][0]
        l1,l2=map(joint_length,(ul,ll))
        # The knee is on the pad and the shin lies along it.
        knee=hip+unit(np.array([20,34,0]))*l1
        ankle=knee+np.array([-l2,0,0])
        result.update({ul:(hip,knee),ll:(knee,ankle),fo:(ankle,ankle+np.array([0,5,0]))})
        # The other foot stays planted on the floor.
        ul,ll,fo='upperlegL','lowerlegL','footL'
        hip=result[ul][0]
        l1,l2=map(joint_length,(ul,ll))
        knee,ankle=two_link(hip,np.array([hip[0]+4,166,23]),l1,l2,[1,0,0])
        result.update({ul:(hip,knee),ll:(knee,ankle),fo:(ankle,ankle+np.array([6,3,0]))})
    for side,sign in [('L',1),('R',-1)]:
        ua,la,ha='upperarm'+side,'lowerarm'+side,'hand'+side
        sh=target[ua][0]
        l1,l2,lh=map(joint_length,(ua,la,ha))
        if k=='rowbench':
            if side=='L':
                angle=math.radians(5+100*t)
                el=sh+l1*np.array([-math.sin(angle),math.cos(angle),0])
                wrist=el+np.array([0,l2,0])
                hand=wrist+np.array([0,lh,0])
            else:
                knee=result['upperlegR'][1]
                # Plant the palm horizontally on the same pad as the knee.
                wrist_goal=np.array([sh[0]+2,knee[1]+7,knee[2]])
                el,wrist=two_link(sh,wrist_goal,l1,l2,[-1,0,0])
                hand=wrist+np.array([lh,0,0])
        else:
            # Symmetric grip, with the wrists below the same straight bar.
            desired=np.array([138,20+68*t,sign*32])
            wrist_goal=desired+np.array([0,lh,0])
            el,wrist=two_link(sh,wrist_goal,l1,l2,[0,1,sign])
            hand=wrist+np.array([0,-lh,0])
        result.update({ua:(sh,el),la:(el,wrist),ha:(wrist,hand)})
    return result

def colors(m,name,diagram=False):
    x,y,z=v.T
    pair=lambda key: W[:,names.index(key+'L')]+W[:,names.index(key+'R')]
    arm,fore,thigh,calf=[pair(n) for n in ('upperarm','lowerarm','upperleg','lowerleg')]
    torso=W[:,0]
    # Surface masks are defined in bind space and follow the same skin weights as the mesh.
    smooth=lambda a: np.clip(a,0,1)
    band=lambda y,lo,hi: smooth((y-lo)*5)*smooth((hi-y)*5)
    front=smooth((z-.05)*2.5)
    back=smooth((.15-z)*3)
    hot=np.zeros(len(v))
    def mark(mask):
        nonlocal hot
        hot=np.maximum(hot,mask)
    if 'Nogi' in m and 'Łydki' not in m:
        if name in ('Unoszenie bioder','Skłon biodrowy','Martwy ciąg rumuński','Uginanie nóg siedząc na maszynie'):
            mark(thigh*back*band(y,-4.0,-.8)*(.45 if name=='Unoszenie bioder' else 1))
        else:
            mark(thigh*front*band(y,-4.1,-.55))
    if 'Pośladki' in m: mark((thigh+torso)*smooth((.68-z)*2.5)*band(y,-1.45,1.05))
    if 'Łydki' in m: mark(calf*band(y,-6.8,-3.9))
    if 'Brzuch' in m: mark(torso*band(y,1.0,3.8)*smooth((z+.12)*2))
    if 'Klatka' in m: mark(torso*front*band(y,3.4,5.55))
    if 'Plecy' in m: mark(torso*back*band(y,1.75,5.75))
    if 'Barki' in m: mark((arm+torso)*band(y,4.1,5.7)*smooth((abs(x)-1.0)*2))
    if 'Biceps' in m: mark(arm*band(y,2.4,4.8)*smooth((z+.1)*2))
    if 'Triceps' in m: mark(arm*band(y,2.35,4.75)*smooth((.68-z)*2))
    if 'Przedramiona' in m: mark(fore)
    hot=smooth(hot*1.6)[:,None]
    return np.repeat(hot,3,axis=1).astype('f4')
ctx=moderngl.create_standalone_context(backend='egl')
ctx.enable(moderngl.DEPTH_TEST)
width,height=(1152,1008) if os.environ.get('FITPLAN_BACK_PREVIEW')=='1' else (576,504)
# Preserve the canvas coordinate system (232 x 202, translated down 10).
prog=ctx.program(vertex_shader='''
#version 330
in vec3 pos; in vec3 norm; in vec3 col;
out vec3 N; out vec3 C; in vec4 uv; in float front; out vec4 UV; out float F;
uniform vec2 camera;
void main(){
 float cs=camera.x, sn=camera.y;
 float x=116.0+(pos.x-116.0)*cs+pos.z*sn;
 float depth=pos.z*cs-(pos.x-116.0)*sn;
 float pitch=.12*abs(cs);
 gl_Position=vec4(x/116.0-1.0,1.0-(pos.y+10.0+pitch*depth)/101.0,-depth/180.0,1.0);
 N=vec3(norm.x*cs+norm.z*sn,-norm.y,norm.z*cs-norm.x*sn); C=col; UV=uv; F=front;
}
''',fragment_shader='''
#version 330
in vec3 N; in vec3 C; in vec4 UV; in float F; uniform sampler2D sheet; uniform int athlete; out vec4 pixel;
void main(){
 vec3 n=normalize(N); vec3 l=normalize(vec3(-0.4,0.65,0.75));
 float diffuse=max(dot(n,l),0.0);
 float rim=pow(1.0-max(n.z,0.0),2.0)*0.12;
 float spec=pow(max(dot(n,normalize(l+vec3(0,0,1))),0.0),25.0)*0.22;
 vec3 color=C;
 if(athlete==1){
   color=mix(texture(sheet,UV.zw).rgb,texture(sheet,UV.xy).rgb,F);
   float lum=dot(color,vec3(.40,.45,.15));
   color=vec3(mix(lum,.72,.28));
   color=mix(color,vec3(.92,.10,.08)*(.62+.7*lum),C.r*.90);
   pixel=vec4(clamp(color*(.86+.25*diffuse)+spec*.22,0.,1.),1.);
 } else pixel=vec4(clamp(C*(.53+diffuse*.59+rim)+spec,0.,1.),1.);
}
''')
prog['camera'].value=(.91,-.415)
fbo=ctx.simple_framebuffer((width,height),components=4)
ibo=ctx.buffer(faces.astype('i4').tobytes())
buf=ctx.buffer(reserve=len(v)*9*4)
from athlete_texture import coordinates
pixels,coords=coordinates(V,faces,ROOT/'app/src/main/assets/anatomy/athlete.webp')
texture=ctx.texture((pixels.shape[1],pixels.shape[0]),3,pixels.tobytes())
texture.build_mipmaps();texture.use()
uvbuf=ctx.buffer(coords.tobytes())
vao=ctx.vertex_array(prog,[(buf,'3f 3f 3f','pos','norm','col'),(uvbuf,'4f 1f','uv','front')],index_buffer=ibo)
def render(P,C,props=()):
    # Averaged triangle normals give continuous lighting across the skin mesh.
    cross=np.cross(P[faces[:,1]]-P[faces[:,0]],P[faces[:,2]]-P[faces[:,0]])
    normal=np.zeros_like(P)
    for i in range(3): np.add.at(normal,faces[:,i],cross)
    normal/=np.maximum(np.linalg.norm(normal,axis=1,keepdims=True),1e-8)
    buf.write(np.concatenate((P,normal,C),axis=1).astype('f4').tobytes())
    prog["athlete"].value=1
    fbo.use();fbo.clear(0,0,0,0,depth=1);vao.render()
    prog["athlete"].value=0
    for first,last,radius,colour in props:
        if isinstance(radius,tuple): draw_beam(first,last,*radius,colour)
        else: draw_bar(first,last,radius,colour)
    return Image.frombytes('RGBA',(width,height),fbo.read(components=4)).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
# Capped cylinders share the athlete's projection and depth buffer.
angles=np.arange(16)*2*np.pi/16
ring=np.stack((np.cos(angles),np.sin(angles),np.zeros(16)),axis=1)
tri=[]
for j in range(16):
    k=(j+1)%16
    tri.extend((j,k,16+j,k,16+k,16+j,32,j,k,33,16+k,16+j))
gearbuf=ctx.buffer(reserve=34*9*4)
gearidx=ctx.buffer(np.asarray(tri,'i4').tobytes())
gearvao=ctx.vertex_array(prog,[(gearbuf,'3f 3f 3f','pos','norm','col')],index_buffer=gearidx)
def draw_bar(first,last,radius,colour):
    first,last=np.array(first),np.array(last)
    axis=unit(last-first)
    if np.linalg.norm(axis)<.1: return
    mat=rotation([0,0,1],axis)
    n=ring@mat.T
    points=np.vstack((first+n*radius,last+n*radius,first,last))
    normals=np.vstack((n,n,-axis,axis))
    gearbuf.write(np.column_stack((points,normals,np.tile(colour,(34,1)))).astype('f4').tobytes())
    gearvao.render()
def draw_beam(first,last,width,height,colour):
    first,last=np.asarray(first),np.asarray(last)
    axis=unit(last-first)
    across=np.array([0.,0.,1.]) if abs(axis[2])<.9 else np.array([1.,0.,0.])
    across=unit(across-axis*(axis@across))
    up=np.cross(across,axis)
    # A chamfered section catches highlights along the upholstered and steel edges.
    section=np.sign(ring[:,:2])*np.power(np.abs(ring[:,:2]),.38)
    offsets=section[:,0,None]*across*width+section[:,1,None]*up*height
    n=section[:,0,None]**5*across+section[:,1,None]**5*up
    points=np.vstack((first+offsets,last+offsets,first,last))
    norms=np.vstack((n,n,-axis,axis))
    gearbuf.write(np.column_stack((points,norms,np.tile(colour,(34,1)))).astype('f4').tobytes())
    gearvao.render()
def weights_for(target,gear,k,name):
    metal=(.42,.51,.55); black=(.17,.21,.23)
    props=equipment(target,k,name)
    def bar(a,b,r,c): props.append((a,b,r,c))
    def weight(center,axis,half,r):
        bar(center-axis*half,center+axis*half,1.35,metal)
        for sign in (-1,1):
            end=center+sign*half*axis
            bar(end-sign*2.7*axis,end+sign*2.7*axis,r,black)
    hands=[target['hand'+side][1] for side in ('L','R')]
    if name=='Wyciskanie francuskie hantlem siedząc':
        bar([99,107,-13],[130,107,-13],3,metal)
        bar([99,107,13],[130,107,13],3,metal)
    if k=='wall':
        for side in (-1,1):
            bar([196,12,side*27],[196,175,side*27],1.6,metal)
        for y in range(18,176,12):
            bar([196,y,-27],[196,y,27],1.3,metal)
    if name=='Goblet squat':
        weight((hands[0]+hands[1])/2+[0,4,0],np.array([0,1,0]),6,5)
    elif gear=='Sztanga':
        weight((hands[0]+hands[1])/2,np.array([0,0,1]),35,10)
    elif gear=='Hantle':
        for hand in hands[:1 if k=='rowbench' else 2]:
            axis=unit(target['lowerarmL'][1]-target['lowerarmL'][0]) if name=='Uginanie ramion młotkowe' else np.array([0,0,1])
            weight(hand,axis,7,4.3)
    return props
def muscle_map(C):
    result=Image.new('RGBA',(384,440))
    for j,direction in enumerate((-1,1)):
        prog['camera'].value=(0,direction)
        P=V.copy()
        P[:,0]+=116; P[:,1]+=93
        im=render(P,C)
        im=im.crop(im.getbbox()); im.thumbnail((188,432),Image.Resampling.LANCZOS)
        result.paste(im,(j*192+(192-im.width)//2,(440-im.height)//2))
    return result
source=(ROOT/'app/src/main/java/pl/fitplan/app/ExerciseLibrary.java').read_text()
pat=r'new E\("([^"]+)","([^"]+)","([^"]+)","(?:[^"\\]|\\.)*","([^"]+)",new float\[\]\{([^}]+)\},new float\[\]\{([^}]+)\}\)'
ex=list(re.finditer(pat,source))
assert len(ex)==source.count('new E("') and len(ex)>=48, len(ex)
experimental=os.environ.get('FITPLAN_BACK_PREVIEW')=='1'
for idx,e in enumerate(ex):
    name,gear,m,k,a,b=e.groups()
    only=os.environ.get('FITPLAN_EXERCISES')
    if only and str(idx) not in only.split(','): continue
    a=np.array([float(i.strip().rstrip('f')) for i in a.split(',')]);b=np.array([float(i.strip().rstrip('f')) for i in b.split(',')])
    C=colors(m,name)
    if not experimental: muscle_map(colors(m,name,True)).save(OUT/f'map-{idx}.webp',lossless=True)
    prog['camera'].value=(.48,-.877) if idx in (4,9,11,14,15,24,30,31,32,33,34,35,38,44,45,46) else (.93,-.368)
    if k=='wrist':
        prog['camera'].value=(.86,-.51)
    if experimental:
        assert k in ('rowbench','pulldown'), name
        prog['camera'].value=(.88,.475) if k=='rowbench' else (.82,.572)
        preview=ROOT/'app/src/main/assets/anatomical_exercises'
        preview.mkdir(parents=True,exist_ok=True)
        atlas=Image.new('RGB',(448*4,392*4),'white')
        import unicodedata
        slug=lambda s: re.sub(r'[^a-z0-9]+','-',unicodedata.normalize('NFKD',s.lower().replace('ł','l')).encode('ascii','ignore').decode()).strip('-')
        frames=[]
        for i in range(16):
            t=(1-math.cos(2*math.pi*i/16))/2
            target=constrained_back(pose(a,k,t,name),k,t)
            pic=render(deform(target, 'L' if k=='rowbench' else True),C,weights_for(target,gear,k,name))
            assert pic.getbbox() is not None, (name,i)
            frames.append(pic)
        # One shared crop/scale for all frames avoids apparent body size changes.
        boxes=[f.getbbox() for f in frames]
        bounds=(max(0,min(q[0] for q in boxes)-6),max(0,min(q[1] for q in boxes)-6),
                min(width,max(q[2] for q in boxes)+6),min(height,max(q[3] for q in boxes)+6))
        for i,pic in enumerate(frames):
            pic=pic.crop(bounds)
            pic.thumbnail((432,376),Image.Resampling.LANCZOS)
            atlas.paste(pic,((i%4)*448+(448-pic.width)//2,(i//4)*392+(392-pic.height)//2),pic)
        atlas.save(preview/(slug(name)+'__'+slug(gear)+'.webp'),quality=92,method=4)
        print('Preview: '+name,flush=True)
        continue
    atlas=Image.new('RGBA',(width*5,height*4))
    for i in range(20):
        t=i/19
        cyclic=k in ('bike','elliptical','treadmill')
        blend=(1-math.cos(2*math.pi*t))/2 if cyclic else t
        target=pose(a+(b-a)*blend,k,t,name)
        pic=render(deform(target,gear in ("Hantle","Sztanga","Wyciąg","Drążek")),C,weights_for(target,gear,k,name))
        assert pic.getbbox() is not None, (name,i)
        atlas.paste(pic,((i%5)*width,(i//5)*height))
    atlas.save(OUT/f'{idx}.webp',quality=94,method=3)
    print(f'{idx+1}/{len(ex)} {name}',flush=True)
if experimental: raise SystemExit(0)
(OUT/'LICENSE.txt').write_text('MakeHuman base mesh, rig and skin weights: CC0 1.0. Source: '+URL+'\nGenerated anatomical surface artwork, exercise poses and highlighting: FitPlan. Not a medically validated atlas.\n')

# One small sheet supplies an immediate first frame while full animations decode.
posters=Image.new('RGBA',(8*144,((len(ex)+7)//8)*126))
for index in range(len(ex)):
    with Image.open(OUT/f'{index}.webp') as sheet:
        frame=sheet.crop((0,0,sheet.width//5,sheet.height//4))
        frame=frame.resize((144,126),Image.Resampling.LANCZOS)
        posters.paste(frame,(index%8*144,index//8*126))
posters.save(OUT/'posters.webp',quality=90)
