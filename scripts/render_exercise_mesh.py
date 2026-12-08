"""Bake exercise illustrations using the CC0 MakeHuman base mesh and rig.
No Internet access is required by the Android app. Run in CI with Mesa/EGL.
Pose data is illustrative, not motion capture or a validated technique atlas.
"""
from pathlib import Path
import urllib.request, json, re, math
import numpy as np
from PIL import Image
import moderngl

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'app/src/main/assets/exercise_mesh'
OUT.mkdir(parents=True,exist_ok=True)
URL='https://raw.githubusercontent.com/makehumancommunity/makehuman/a8bc2d54ff0ac92e78ff71431b1023eda42bf482/'
def load(path):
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
# MakeHuman axes -> exercise illustration axes: forward, down, lateral.
def world(a):
    a=np.asarray(a)
    return np.stack((a[...,2],-a[...,1],a[...,0]),axis=-1)*9.0
V=world(v)
def joint(bone,edge='head'):
    return world(v[rig['joints'][rig['bones'][bone][edge]]].mean(axis=0))
def unit(a):
    return a/max(float(np.linalg.norm(a)),1e-8)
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
def deform(target):
    result=np.zeros_like(V)
    for i,n in enumerate(names):
        a,b=rest[n]; c,d=target[n]; x=b-a; y=d-c
        u=unit(x); R=rotation(x,y)
        stretch=np.clip(np.linalg.norm(y)/max(np.linalg.norm(x),1e-8),.75,1.30)
        T=R@(np.eye(3)+(stretch-1)*np.outer(u,u))
        result+=((V-a)@T.T+c)*W[:,i:i+1]
    return result
def pose(p,k,t):
    p=np.asarray(p,dtype=float).reshape(7,2)
    def P(i,z=0): return np.array([*p[i],z])
    H,N,A=P(2),P(1),P(0)
    torso=unit(N-H)
    target={'torso':(H,N),'head':(N,A)}
    for side,sign in [('L',1),('R',-1)]:
        sh=N-torso*5+np.array([0,0,sign*14.5])
        el=P(3,sign*14.5); hand=P(4,sign*14.5)
        if k=='lateral':
            el=sh+np.array([0,28*(1-t),sign*26*t])
            hand=el+np.array([0,29*(1-t),sign*29*t])
        if side=='R' and k=='rowbench':
            el=np.array([171,91,-12]);hand=np.array([171,129,-12])
        hp=H+np.array([0,0,sign*10]); knee=P(5,sign*10); ft=P(6,sign*10)
        if side=='R' and k=='lunge':
            knee=(1-t)*knee+t*np.array([83,145,-10])
            ft=(1-t)*ft+t*np.array([56,169,-10])
        if side=='R' and k in ('bike','treadmill','elliptical'):
            knee[0]=220-knee[0];ft[0]=220-ft[0]
        # Hand coordinates in the original illustration are grip centres.
        wrist=hand-unit(hand-el)*4
        ankle=ft-np.array([0,4,0])
        target.update({'upperarm'+side:(sh,el),'lowerarm'+side:(el,wrist),
          'hand'+side:(wrist,hand),'upperleg'+side:(hp,knee),
          'lowerleg'+side:(knee,ankle),'foot'+side:(ankle,ankle+np.array([5,3,0]))})
    return target
def colors(m):
    # Approximate surface region highlighting; not individual anatomical muscles.
    x,y,z=v.T
    weights_by=lambda n: W[:,names.index(n+'L')]+W[:,names.index(n+'R')]
    arm=weights_by('upperarm'); fore=weights_by('lowerarm'); thigh=weights_by('upperleg')
    calf=weights_by('lowerleg'); torso=W[:,0]
    hot=np.zeros(len(v),dtype=np.float32)
    def add(name,a):
        nonlocal hot
        if name in m: hot=np.maximum(hot,a.astype(np.float32))
    add('Biceps',arm*(z>0.1));add('Triceps',arm*(z<=0.1))
    add('Przedramiona',fore);add('Nogi',thigh*.95+calf*.45)
    add('Łydki',calf);add('Pośladki',((y>-1.2)&(y<1.3)&(z<0.25))*(thigh+torso))
    add('Klatka',torso*((y>3.1)&(y<5.4)&(z>0.45)))
    add('Plecy',torso*((y>1.3)&(y<5.7)&(z<0.15)))
    add('Brzuch',torso*((y>0.8)&(y<3.6)&(z>0.3)))
    add('Stabilizacja',torso*((y>0.8)&(y<3.6)&(z>0.3)))
    add('Barki',((y>4.5)&(y<5.8)&(abs(x)>1.25))*(arm+torso))
    hot=np.clip(hot*1.35,0,1)[:,None]
    col=np.array([.69,.75,.78])*(1-hot)+np.array([.92,.17,.13])*hot
    # Training shorts cover the groin; body is a non-photorealistic mannequin.
    shorts=(y<.85)&(y>-1.35)&(abs(x)<1.9)
    col[shorts]=np.array([.20,.26,.30])*(1-hot[shorts]*.65)+np.array([.92,.17,.13])*hot[shorts]*.65
    return col.astype(np.float32)
ctx=moderngl.create_standalone_context(backend='egl')
ctx.enable(moderngl.DEPTH_TEST)
width,height=348,303
# Preserve the canvas coordinate system (232 x 202, translated down 10).
prog=ctx.program(vertex_shader='''
#version 330
in vec3 pos; in vec3 norm; in vec3 col;
out vec3 N; out vec3 C;
void main(){
 float cs=0.9358968, sn=0.3522742;
 float x=116.0+(pos.x-116.0)*cs+pos.z*sn;
 float depth=pos.z*cs-(pos.x-116.0)*sn;
 gl_Position=vec4(x/116.0-1.0,1.0-pos.y/101.0,-depth/180.0,1.0);
 N=vec3(norm.x*cs+norm.z*sn,-norm.y,norm.z*cs-norm.x*sn); C=col;
}
''',fragment_shader='''
#version 330
in vec3 N; in vec3 C; out vec4 pixel;
void main(){
 vec3 n=normalize(N); vec3 l=normalize(vec3(-0.4,0.65,0.75));
 float diffuse=max(dot(n,l),0.0);
 float rim=pow(1.0-max(n.z,0.0),2.0)*0.12;
 float spec=pow(max(dot(n,normalize(l+vec3(0,0,1))),0.0),25.0)*0.22;
 pixel=vec4(clamp(C*(0.39+diffuse*0.68+rim)+spec,0.0,1.0),1.0);
}
''')
fbo=ctx.simple_framebuffer((width,height),components=4)
ibo=ctx.buffer(faces.astype('i4').tobytes())
buf=ctx.buffer(reserve=len(v)*9*4)
vao=ctx.vertex_array(prog,[(buf,'3f 3f 3f','pos','norm','col')],index_buffer=ibo)
def render(P,C):
    # Averaged triangle normals give continuous lighting across the skin mesh.
    cross=np.cross(P[faces[:,1]]-P[faces[:,0]],P[faces[:,2]]-P[faces[:,0]])
    normal=np.zeros_like(P)
    for i in range(3): np.add.at(normal,faces[:,i],cross)
    normal/=np.maximum(np.linalg.norm(normal,axis=1,keepdims=True),1e-8)
    buf.write(np.concatenate((P,normal,C),axis=1).astype('f4').tobytes())
    fbo.use();fbo.clear(0,0,0,0,depth=1);vao.render()
    return Image.frombytes('RGBA',(width,height),fbo.read(components=4)).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
source=(ROOT/'app/src/main/java/pl/fitplan/app/ExerciseLibrary.java').read_text()
pat=r'new E\("([^"]+)","([^"]+)","([^"]+)","(?:[^"\\]|\\.)*","([^"]+)",new float\[\]\{([^}]+)\},new float\[\]\{([^}]+)\}\)'
ex=list(re.finditer(pat,source))
assert len(ex)==source.count('new E("') and len(ex)>=48, len(ex)
for idx,e in enumerate(ex):
    name,gear,m,k,a,b=e.groups()
    a=np.array([float(i.strip().rstrip('f')) for i in a.split(',')]);b=np.array([float(i.strip().rstrip('f')) for i in b.split(',')])
    C=colors(m)
    atlas=Image.new('RGBA',(width*5,height*4))
    for i in range(20):
        t=i/19
        pic=render(deform(pose(a+(b-a)*t,k,t)),C)
        assert pic.getbbox() is not None, (name,i)
        atlas.paste(pic,((i%5)*width,(i//5)*height))
    atlas.save(OUT/f'{idx}.webp',lossless=True,method=2)
    print(f'{idx+1}/{len(ex)} {name}',flush=True)
(OUT/'LICENSE.txt').write_text('MakeHuman base mesh, rig and skin weights: CC0 1.0. Source: '+URL+'\nIllustrative exercise poses and highlighting: FitPlan. Not a medically validated atlas.\n')
