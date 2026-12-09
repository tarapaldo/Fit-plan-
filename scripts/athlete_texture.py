"""Project a matched front/back character sheet in bind space, before posing."""
import numpy as np
from PIL import Image,ImageDraw
from scipy.ndimage import distance_transform_edt

def coordinates(vertices,faces,path):
    image=np.asarray(Image.open(path).convert('RGB'))
    # Pad the pigment out past the contour for bilinear filtering on silhouettes.
    ink=image.max(axis=2)>28
    near=distance_transform_edt(~ink,return_distances=False,return_indices=True)
    pixels=image[tuple(near)].copy()
    h,w=ink.shape
    scale=5
    silhouette=Image.new('1',(600,810)); draw=ImageDraw.Draw(silhouette)
    xy=np.column_stack((300+scale*vertices[:,2],5+scale*(vertices[:,1]+84)))
    for tri in xy[faces].astype(int): draw.polygon([tuple(p) for p in tri],fill=1)
    model=np.array(silhouette)[:,300:]
    def runs(row):
        edges=np.flatnonzero(np.diff(np.r_[False,row,False]))
        return [(a,b-1) for a,b in edges.reshape(-1,2) if b-a>=2]
    # Match the scalp, face, shoulders, waist, pelvis, knees and soles independently
    # of the hands, which extend lower in the artwork's relaxed A-pose.
    body_y=[-83.7,-79,-71,-65,-59,-53,-44,-32,-20,-10,5,28,40,67,73.6]
    art_y=[7,21,53,71,91,105,139,177,214,245,273,349,385,470,498]
    arm_y=[-61,-54,-45,-35,-24,-17,-10]
    arm_art=[93,109,138,169,220,246,274]
    out=[]
    for center,flip in [(222,-1),(579,1)]:
        cx=int(center*w/800);half=ink[:,cx:cx+int(.23*w)]
        uvs=[]
        for _,yy,zz in vertices:
            ax=abs(zz);iy=np.clip(round(5+(yy+84)*scale),0,len(model)-1)
            limb=-60<yy<-8 and ax>np.interp(yy,[-60,-48,-36,-20,-8],[16,18,19,23,27])
            sy=np.interp(yy,arm_y if limb else body_y,arm_art if limb else art_y)*h/533
            mr=runs(model[iy]); sr=runs(half[np.clip(round(sy),0,h-1)])
            if not sr or not mr:
                uvs.append((cx/w,sy/h));continue
            # The outer interval is the arm after the axilla separates it from the trunk.
            a,b=mr[-1 if limb else 0]; c,d=sr[-1 if limb else 0]
            if limb and len(mr)==1 and len(sr)>1:a=int(.65*b)
            if limb and len(sr)==1 and len(mr)>1:c=int(.65*d)
            if not limb and len(mr)>1 and len(sr)==1 and -55<yy<-27:d=int(.7*d)
            if not limb and len(sr)>1 and len(mr)==1 and -55<yy<-27:b=int(.7*b)
            rel=np.clip((ax*scale-a)/max(b-a,1),.012,.988)
            uvs.append(((cx+np.sign(zz)*flip*(c+rel*(d-c)))/w,sy/h))
        out.append(np.asarray(uvs))
    norms=np.zeros_like(vertices)
    cross=np.cross(vertices[faces[:,1]]-vertices[faces[:,0]],vertices[faces[:,2]]-vertices[faces[:,0]])
    for i in range(3):np.add.at(norms,faces[:,i],cross)
    norms/=np.maximum(np.linalg.norm(norms,axis=1,keepdims=True),1e-8)
    mix=np.clip((norms[:,0]+.38)/.76,0,1)
    head=vertices[:,1]<-65
    mix[head]=np.clip((vertices[head,0]+1.5)/4,0,1)
    return pixels,np.column_stack((*out,mix)).astype('f4')
