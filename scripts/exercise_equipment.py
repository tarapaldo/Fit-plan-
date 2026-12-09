"""Equipment in the same world coordinates and depth buffer as the athlete."""
import numpy as np

def equipment(target, kind, name):
    parts=[]
    steel=(.31,.38,.42); bright=(.66,.72,.74); rubber=(.13,.16,.17)
    pad=(.12,.28,.31); piping=(.23,.41,.42); plate=(.19,.23,.26)
    def tube(a,b,r=2,color=steel): parts.append((a,b,r,color))
    def beam(a,b,w,h,color=steel):parts.append((a,b,(w,h),color))
    def pad_between(a,b,width):
        beam(a,b,width,4.2,pad)
        for z in (-width+.9,width-.9):
            tube(np.array(a)+[0,-2.3,z],np.array(b)+[0,-2.3,z],.55,piping)
    def foot(x,y=171,z=0,width=18):
        tube((x,y,z-width),(x,y,z+width),2.6,steel)
        for s in (-1,1):
            tube((x,y,z+s*(width-3)),(x,y,z+s*(width+1)),3,rubber)
    def bench(x1,x2,y,z=0,width=12):
        pad_between((x1,y,z),(x2,y,z),width)
        beam((x1+4,y+6,z),(x2-3,y+6,z),2,3)
        for x in (x1+9,x2-9):
            beam((x,y+6,z),(x,170,z),2.1,2.1);foot(x,z=z)
    def tower(x):
        for z in (-13,13):
            beam((x,24,z),(x,169,z),2,2)
            tube((x-5,28,z*.60),(x-5,151,z*.60),.7,bright)
        beam((x-1,24,-15),(x-1,24,15),2.6,2.6)
        for i in range(9):
            beam((x-5,150-4*i,-11),(x-5,150-4*i,11),4,1.55,plate)
        foot(x);tube((x,28,-2),(x,28,2),4.3,rubber)
    hands=[target['hand'+s][1] for s in ('L','R')]
    grip=np.mean(hands,axis=0)
    feet=[target['foot'+s][0] for s in ('L','R')]
    ankle=np.mean(feet,axis=0)
    if kind in ('bench','barbench','incline','rowbench','seatedbench','wrist','chair') or name=='Wyciskanie francuskie hantlem siedząc':
        if kind in ('bench','barbench'):
            bench(31,130,116)
            if kind=='barbench':
                for z in (-31,31):
                    beam((54,68,z),(54,169,z),2,2)
                    tube((54,69,z),(61,69,z),2.2,bright)
                    beam((40,170,z),(75,170,z),2.5,2.5)
        elif kind=='rowbench':
            knee=target['upperlegR'][1]
            palm=target['handR'][1]
            bench(float(knee[0]-45),float(palm[0]+12),float(palm[1]+5.5),float(knee[2]),13)
        elif kind=='incline':
            bench(111,147,129)
            pad_between((46,62,0),(114,128,0),12)
            beam((58,74,0),(91,166,0),2.5,2.5);foot(91)
        elif kind=='seatedbench':bench(43,137,135)
        elif kind=='chair':
            bench(61,104,128);pad_between((61,91,0),(61,122,0),16)
        else:bench(70,139,116)
    if kind in ('legext','legcurl','seatedcalf','press','pecdeck','crunchmachine','cable','pulldown'):
        if kind=='pulldown':
            bench(91,140,132)
            tube((143,121,-22),(143,121,22),4.8,rubber)
            beam((151,130,-22),(151,121,-22),2,2)
        else:bench(71,137,119)
        if kind not in ('cable','pulldown','seatedcalf'):
            pad_between((68,56,0),(73,113,0),13)
    if kind in ('press','pecdeck','crunchmachine','legext','legcurl'):
        tower(43)
        beam((43,168,0),(101,168,0),3,3)
    if kind in ('pulldown','pushdown','facepull','cable'):
        tower(201)
        y=82 if kind=='cable' else (42 if kind=='facepull' else 10)
        beam((201,29,0),(176,y,0),2,2)
        tube((176,y,-2),(176,y,2),3.7,rubber)
        tube((176,y,0),grip,.68,bright)
        tube(hands[0]+[0,0,4],hands[1]-[0,0,4],1.6,rubber)
    if kind in ('press','pecdeck','crunchmachine'):
        for hand in hands:
            z=hand[2];pivot=(56,39,z*1.35)
            tube((44,40,0),pivot,2.5);tube(pivot,hand+[0,-3,0],2.2)
            tube(hand+[0,-4,0],hand+[0,4,0],1.9,rubber)
    if kind in ('legext','legcurl','seatedcalf'):
        if kind=='seatedcalf':
            point=target['upperlegL'][1]+[0,-5,0]
            pad_between((point[0]-7,point[1],0),(point[0]+6,point[1],0),17)
            beam((90,133,-19),(point[0],point[1],-19),2,2)
            beam((148,170,0),(159,170,0),16,2)
        else:
            roller=ankle+[3,-5,0]
            tube(roller+[0,0,-18],roller+[0,0,18],4.7,rubber)
            tube((140,113,-22),roller+[0,0,-22],2.2)
            tube((139,113,-24),(139,113,-20),4,bright)
    if kind=='legpress':
        pad_between((37,101,0),(112,153,0),14)
        pad_between((113,153,0),(133,144,0),14)
        for z in (-20,20):
            beam((124,167,z),(211,62,z),2,2,bright)
            beam((39,172,z),(207,172,z),2,3)
            beam((207,172,z),(207,69,z),2,2)
        p=ankle+[5,4,0]
        beam(p+[-8,-10,0],p+[8,10,0],21,2.5,rubber)
    if kind=='hang':
        for z in (-36,36):
            beam((145,8,z),(145,176,z),2,2);beam((126,175,z),(159,175,z),2,2)
        tube((143,7,-37),(143,7,37),1.6,bright)
    if kind=='treadmill':
        beam((32,177,0),(176,177,0),20,4,plate)
        beam((36,173,0),(173,173,0),16,1.2,rubber)
        for z in (-20,20):
            beam((168,173,z),(155,91,z),2,2);tube((155,96,z),(132,106,z),1.8,rubber)
        beam((151,88,0),(159,93,0),18,2.5,pad)
    if kind in ('bike','elliptical'):
        for x in (76,165):foot(x)
        beam((76,168,0),(165,168,0),2,2)
        cx=119 if kind=='bike' else 159
        tube((cx,146,-5),(cx,146,5),16,plate)
        tube((cx,146,-6),(cx,146,6),9,steel)
        beam((cx,148,0),(160,86,0),3,3)
        beam((158,84,0),(170,77,0),7,1.8,pad)
        if kind=='bike':
            beam((87,166,0),(96,117,0),2.5,2.5)
            pad_between((83,117,0),(105,117,0),6)
            tube((163,77,-21),(163,77,21),1.8,rubber)
        for ft,hand in zip(feet,hands):
            z=ft[2];pedal=ft+[3,5,0]
            tube((cx,146,z),pedal,1.8)
            beam(pedal+[-5,0,0],pedal+[8,0,0],3.7,1.4,rubber)
            if kind=='elliptical':
                tube(pedal,hand,1.8);tube(hand+[0,-5,0],hand+[0,5,0],2,rubber)
    return parts
