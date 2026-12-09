package pl.fitplan.app;

import android.graphics.*;

/** Flat, offline vector exercise illustrations. No bitmap decoding or 3D skinning. */
final class ExerciseMotion2D {
 private static final int BG=0xff162329, STEEL=0xff657b86, PAD=0xff3d5965, SKIN=0xffcbd6d8, DARK=0xff84979e, HOT=0xfff47b54, SHIRT=0xffb5c5c8, SHORTS=0xff71878f;
 private static final float PI=(float)Math.PI;
 private static final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private static class V {
  final float x,y;
  V(float x,float y){this.x=x;this.y=y;}
  V plus(float dx,float dy){return new V(x+dx,y+dy);}
 }
 private static V v(float x,float y){return new V(x,y);}
 private static float mix(float a,float b,float t){return a+(b-a)*t;}
 private static V polar(V a,float len,float angle){double r=angle*PI/180;return a.plus((float)Math.cos(r)*len,(float)Math.sin(r)*len);}
 private static V lerp(V a,V b,float t){return v(mix(a.x,b.x,t),mix(a.y,b.y,t));}
 private static class Chain {
  final V a,b,c;
  Chain(V a,V b,V c){this.a=a;this.b=b;this.c=c;}
  Chain shift(float x,float y){return new Chain(a.plus(x,y),b.plus(x,y),c.plus(x,y));}
 }
 private static Chain angles(V root,float l1,float l2,float a,float b){
  V joint=polar(root,l1,a);return new Chain(root,joint,polar(joint,l2,b));
 }
 // Two-link inverse kinematics: stable segment lengths and explicitly selected bend plane.
 private static Chain reach(V a,V end,float l1,float l2,int bend){
  float dx=end.x-a.x,dy=end.y-a.y,d=(float)Math.hypot(dx,dy);
  float ux=d<0.01f?1:dx/d,uy=d<0.01f?0:dy/d;
  d=Math.max(Math.abs(l1-l2)+0.01f,Math.min(l1+l2-0.01f,d));
  float along=(l1*l1-l2*l2+d*d)/(2*d),off=(float)Math.sqrt(Math.max(0,l1*l1-along*along))*bend;
  return new Chain(a,v(a.x+ux*along-uy*off,a.y+uy*along+ux*off),v(a.x+ux*d,a.y+uy*d));
 }
 private static class Pose {
  V h,s,head; Chain arm,otherArm,leg,otherLeg; boolean front; float wrist=0;
  Pose(float x,float y,float angle){h=v(x,y);s=polar(h,49,angle);head=polar(s,19,angle);
   arm=angles(s,29,27,90,90);leg=angles(h,37,37,90,90);}
  void arms(float a,float b){arm=angles(s,29,27,a,b);}
  void hand(float x,float y,int bend){arm=reach(s,v(x,y),29,27,bend);}
  void feet(float x,float y){leg=reach(h,v(x,y),37,37,-1);}
  void legs(float a,float b){leg=angles(h,37,37,a,b);}
  void frontArms(float a,float b){front=true;V root=s.plus(16,0);arm=angles(root,29,27,a,b);
   otherArm=mirror(arm,h.x);}
  void frontLegs(){leg=reach(h.plus(9,0),v(h.x+16,169),37,37,-1);otherLeg=mirror(leg,h.x);}
  void frontHand(float x,float y,int bend){front=true;arm=reach(s.plus(16,0),v(x,y),29,27,bend);otherArm=mirror(arm,h.x);}
 }
 private static Chain mirror(Chain a,float x){return new Chain(v(2*x-a.a.x,a.a.y),v(2*x-a.b.x,a.b.y),v(2*x-a.c.x,a.c.y));}
 private static Pose standing(){Pose q=new Pose(110,95,-90);q.feet(110,169);return q;}
 private static Pose sitting(){Pose q=new Pose(88,109,-90);q.feet(127,169);return q;}
 private static Pose squat(float t){Pose q=new Pose(mix(110,82,t),mix(95,131,t),mix(-90,-60,t));q.feet(110,169);q.arms(mix(80,0,t),mix(-20,0,t));return q;}
 private static Pose hinge(float t){Pose q=new Pose(mix(110,81,t),mix(95,100,t),mix(-90,-20,t));q.feet(110,169);q.arms(85,85);return q;}
 private static Pose pose(int id,float t,float phase){
  Pose q=standing();
  switch(id){
   case 0: case 1: q=squat(t);break;
   case 2: {float angle=mix(-67,-54,t);V h=polar(v(72,169),74,angle);q=new Pose(h.x,h.y,angle);q.leg=angles(q.h,37,37,angle+180,angle+180);q.hand(173,66,1);break;}
   case 3: {V shoulder=v(62,155),hip=polar(shoulder,49,mix(0,-36,t));q=new Pose(hip.x,hip.y,mix(180,144,t));q.head=v(43,155);q.feet(165,169);q.arms(15,0);break;}
   case 4: q=new Pose(110,mix(95,86,t),-90);q.feet(110,mix(169,160,t));q.hand(155,76,1);break;
   case 5: q=hinge(t);q.arms(mix(88,100,t),mix(-80,165,t));break;
   case 6: q=new Pose(110,157,mix(180,212,t));q.feet(166,169);q.arms(mix(-70,-95,t),mix(-170,-165,t));break;
   case 7: {V h=polar(v(72,169),74,-59);q=new Pose(h.x,h.y,-59);q.leg=angles(q.h,37,37,121,121);q.arm=new Chain(q.s,v(170,94),v(173,68));break;}
   case 8: q=new Pose(119,150,190);q.legs(15,15);q.arms(90,180);break;
   case 9: q=squat(t);q.arms(65,-85);break;
   case 10: q=hinge(t);break;
   case 11: case 30: q.arms(90,mix(90,-70,t));break;
   case 12: case 16: q=new Pose(125,112,180);q.feet(159,169);q.arms(mix(68,-90,t),mix(-90,-90,t));break;
   case 13: q=new Pose(82,91,-18);q.feet(105,169);q.otherLeg=reach(q.h.plus(-4,-2),v(106,122),37,37,-1);q.arms(mix(90,160,t),mix(90,25,t));q.otherArm=reach(q.s.plus(-4,-2),v(145,122),29,27,1);break;
   case 14: case 24: case 35: q.frontArms(mix(42,-72,t),mix(-90,-90,t));q.frontLegs();break;
   case 15: q=squat(t);q.hand(q.s.x+9,q.s.y-3,1);break;
   case 17: q=sitting();q.leg=angles(q.h,37,37,0,mix(90,0,t));q.hand(110,112,1);break;
   case 18: q=sitting();q.hand(mix(112,143,t),78,1);break;
   case 19: q=sitting();q.feet(155,154);q.hand(mix(143,102,t),87,1);break;
   case 20: case 28: q=new Pose(112,112,-90);q.frontHand(mix(id==28?140:163,id==28?133:153,t),mix(14,69,t),1);q.frontLegs();break;
   case 21: q.arms(90,mix(-20,90,t));break;
   case 22: {
    float a=(float)Math.sin(phase*2*PI);
    q=new Pose(110,94,-90);q.feet(110+29*a,169-12*Math.max(0,-a));
    q.otherLeg=reach(q.h.plus(-4,-1),v(110-29*a,169-12*Math.max(0,a)),37,37,-1);
    q.arms(90+30*a,60+20*a);q.otherArm=angles(q.s.plus(-4,-1),29,27,90-30*a,60-20*a);break;}
   case 23: {
    float a=(float)Math.sin(phase*2*PI),b=(float)Math.cos(phase*2*PI);
    q=new Pose(110,91,-90);q.feet(110+25*a,155+6*b);
    q.otherLeg=reach(q.h.plus(-4,-1),v(110-25*a,155-6*b),37,37,-1);
    q.hand(151+13*a,62+5*a,1);q.otherArm=reach(q.s.plus(-4,-1),v(151-13*a,62-5*a),29,27,1);break;}
   case 25: q=new Pose(110,111,-90);q.frontHand(145,17,1);q.leg=angles(q.h,37,37,mix(90,-25,t),mix(90,65,t));q.otherLeg=q.leg.shift(-6,1);break;
   case 26: q=new Pose(104,123,-122);q.arms(125,70);q.legs(mix(20,-60,t),mix(35,65,t));break;
   case 27: q=new Pose(88,109,mix(-90,-40,t));q.feet(127,169);q.arms(-20,-100);break;
   case 29: q=new Pose(110,mix(116,76,t),-90);q.frontHand(152,17,1);q.frontLegs();q.leg=angles(q.h.plus(9,0),37,37,90,90);q.otherLeg=mirror(q.leg,q.h.x);break;
   case 31: q.arms(90,mix(90,-70,t));break;
   case 32: q.frontArms(mix(82,4,t),mix(88,8,t));q.frontLegs();break;
   case 33: q.arms(mix(90,0,t),mix(90,5,t));break;
   case 34: q.s=q.s.plus(0,-6*t);q.head=q.head.plus(0,-2*t);q.arms(90,90);break;
   case 36: q=new Pose(110,111,-90);q.front=true;q.arm=new Chain(q.s.plus(16,0),v(mix(155,134,t),65),v(mix(182,116,t),67));q.otherArm=mirror(q.arm,110);q.frontLegs();break;
   case 37: q=new Pose(119,119,-150);q.feet(159,169);q.arms(mix(45,-85,t),-90);break;
   case 38: q=sitting();q.arms(-85,mix(155,-85,t));break;
   case 39: q=hinge(0.85f);q.arms(mix(90,155,t),mix(90,20,t));break;
   case 40: q.hand(mix(165,131,t),mix(53,37,t),1);break;
   case 41: q=new Pose(mix(110,104,t),mix(95,124,t),-86);q.feet(122,169);
    q.otherLeg=reach(q.h.plus(-3,0),v(mix(110,60,t),169),37,37,1);q.arms(90,90);break;
   case 42: q=new Pose(78,141,-140);q.hand(100,148,1);q.feet(mix(137,146,t),mix(105,67,t));break;
   case 43: q=sitting();q.legs(0,mix(0,105,t));q.hand(110,110,1);break;
   case 44: q=new Pose(88,mix(109,104,t),-90);q.legs(0,90);q.hand(110,100,1);break;
   case 45: case 46: q=sitting();q.arms(70,0);q.wrist=id==45?mix(25,-35,t):mix(35,-25,t);break;
   case 47: {
    float a=(float)Math.sin(phase*2*PI),b=(float)Math.cos(phase*2*PI);
    q=new Pose(93,108,-69);q.hand(158,78,1);q.feet(126+20*a,140+20*b);
    q.otherLeg=reach(q.h.plus(-4,-2),v(126-20*a,140-20*b),37,37,-1);break;}
   default: throw new IllegalArgumentException("Unknown exercise "+id);
  }
  if(q.otherArm==null)q.otherArm=q.arm.shift(-5,-2);
  if(q.otherLeg==null)q.otherLeg=q.leg.shift(-5,-2);
  return q;
 }
 private static void line(Canvas c,V a,V b,int color,float w){
  p.setStyle(Paint.Style.STROKE);p.setColor(color);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(a.x,a.y,b.x,b.y,p);p.setStyle(Paint.Style.FILL);
 }
 private static void line(Canvas c,float x,float y,float X,float Y,int color,float w){line(c,v(x,y),v(X,Y),color,w);}
 private static void disk(Canvas c,V a,float r,int color){p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawCircle(a.x,a.y,r,p);}
 private static void round(Canvas c,float x,float y,float X,float Y,float r,int color){p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawRoundRect(x,y,X,Y,r,r,p);}
 private static void bench(Canvas c,float x,float y,float X,float Y){
  line(c,x+8,y+5,x+8,173,STEEL,5);line(c,X-8,Y+5,X-8,173,STEEL,5);
  line(c,x,y,X,Y,0xff81959e,11);line(c,x,y-2,X,Y-2,PAD,8);
 }
 private static void tower(Canvas c,float x,float y,float X,float Y){
  line(c,x,174,x,y,STEEL,5);line(c,x,y,X,y,STEEL,5);line(c,x,174,x+25,174,STEEL,5);
  round(c,x-9,Y,x+9,169,3,PAD);
  for(float i=Y+7;i<166;i+=8)line(c,x-7,i,x+7,i,STEEL,1);
 }
 private static void dumbbell(Canvas c,V hand,float angle){
  c.save();c.translate(hand.x,hand.y);c.rotate(angle);round(c,-13,-2,13,2,2,0xffd0dce0);
  round(c,-13,-8,-7,8,2,STEEL);round(c,7,-8,13,8,2,STEEL);c.restore();
 }
 private static void bar(Canvas c,V hand,V other,boolean front){
  if(front){line(c,hand,other,0xffd0dce0,3);round(c,other.x-9,other.y-8,other.x-3,other.y+8,2,STEEL);round(c,hand.x+3,hand.y-8,hand.x+9,hand.y+8,2,STEEL);}
  else {disk(c,hand,10,STEEL);disk(c,hand,3,0xffb9c9cc);}
 }
 private static boolean has(ExerciseLibrary.E e,String s){return e.m.contains(s);}
 private static void chain(Canvas c,Chain a,int upper,int lower,float w){
  line(c,a.a,a.b,upper,w);line(c,a.b,a.c,lower,w*0.77f);disk(c,a.b,w*0.36f,upper);
 }
 private static void foot(Canvas c,Chain leg,boolean front,boolean calf,float t,int color){
  V a=leg.c;V toe=front?a.plus(a.x<110?-9:9,3):a.plus(13,calf?8*t:2);
  line(c,a,toe,color,7);
 }
 private static void equipment(Canvas c,int id,Pose q,float t,float phase){
  switch(id){
   case 0: bench(c,42,138,84,138);line(c,42,138,42,87,STEEL,6);break;
   case 2: case 7: round(c,176,12,185,175,2,STEEL);break;
   case 3: case 6: case 8: round(c,25,174,205,179,2,PAD);break;
   case 4: line(c,158,174,158,76,STEEL,5);line(c,145,76,170,76,STEEL,5);break;
   case 12: case 16: bench(c,52,124,141,124);if(id==16){line(c,57,174,57,43,STEEL,5);line(c,57,48,69,48,STEEL,4);}break;
   case 13: bench(c,88,128,157,128);break;
   case 15: line(c,47,174,47,24,STEEL,5);line(c,47,24,180,24,STEEL,4);line(c,180,24,180,174,STEEL,5);break;
   case 17: case 43: case 44: case 27: case 18:
    bench(c,74,120,128,120);line(c,70,120,70,52,PAD,10);
    if(id==17||id==43){line(c,125,109,q.leg.c.x,q.leg.c.y,STEEL,5);disk(c,q.leg.c,8,PAD);}
    if(id==44){line(c,66,98,125,98,STEEL,5);round(c,104,97,135,105,4,PAD);}
    if(id==27||id==18){tower(c,184,32,104,97);line(c,184,78,q.arm.c.x,q.arm.c.y,STEEL,4);}break;
   case 19: bench(c,72,120,112,120);tower(c,194,81,184,108);line(c,194,87,q.arm.c.x,q.arm.c.y,STEEL,2);line(c,157,153,172,140,STEEL,7);break;
   case 20: case 28: tower(c,190,7,112,94);bench(c,84,123,141,123);line(c,89,108,140,108,PAD,8);line(c,112,7,112,q.arm.c.y,STEEL,2);line(c,q.otherArm.c,q.arm.c,STEEL,5);break;
   case 21: case 40: tower(c,193,id==40?43:18,160,91);line(c,193,id==40?43:18,q.arm.c.x,q.arm.c.y,STEEL,2);break;
   case 22: round(c,46,171,180,180,4,PAD);line(c,176,171,176,62,STEEL,5);line(c,176,62,153,62,STEEL,5);round(c,161,49,184,64,3,STEEL);break;
   case 23: disk(c,v(110,165),14,PAD);line(c,54,174,174,174,STEEL,5);line(c,155,172,q.arm.c.x,q.arm.c.y,STEEL,4);line(c,149,172,q.otherArm.c.x,q.otherArm.c.y,STEEL,4);
    line(c,110,165,q.leg.c.x,q.leg.c.y,STEEL,4);line(c,110,165,q.otherLeg.c.x,q.otherLeg.c.y,STEEL,4);line(c,q.leg.c.x-9,q.leg.c.y+5,q.leg.c.x+16,q.leg.c.y+5,PAD,5);line(c,q.otherLeg.c.x-9,q.otherLeg.c.y+5,q.otherLeg.c.x+16,q.otherLeg.c.y+5,STEEL,5);break;
   case 25: case 29: line(c,54,174,54,17,STEEL,5);line(c,178,174,178,17,STEEL,5);line(c,54,17,178,17,STEEL,5);break;
   case 26: bench(c,62,134,135,134);break;
   case 36: bench(c,87,122,135,122);line(c,110,121,110,52,PAD,10);line(c,52,50,52,170,STEEL,5);line(c,180,50,180,170,STEEL,5);line(c,52,50,q.otherArm.c.x,q.otherArm.c.y,STEEL,4);line(c,180,50,q.arm.c.x,q.arm.c.y,STEEL,4);break;
   case 37: bench(c,66,95,118,131);bench(c,118,131,144,131);break;
   case 38: case 45: case 46: bench(c,69,120,128,120);if(id>=45)line(c,110,91,157,91,PAD,7);break;
   case 42: bench(c,42,119,78,153);line(c,77,153,109,153,PAD,10);line(c,113,174,189,39,STEEL,6);line(c,126,174,202,39,STEEL,4);line(c,q.leg.c.x-13,q.leg.c.y-10,q.leg.c.x+13,q.leg.c.y+10,PAD,9);break;
   case 47: disk(c,v(126,140),23,PAD);line(c,68,174,171,174,STEEL,5);line(c,93,174,93,116,STEEL,5);line(c,80,116,106,116,PAD,7);line(c,160,174,160,76,STEEL,5);line(c,148,78,168,78,STEEL,6);line(c,v(126,140),q.leg.c,STEEL,3);line(c,v(126,140),q.otherLeg.c,STEEL,3);break;
  }
 }
 static void draw(Canvas c,ExerciseLibrary.E e,float t,float phase){
  int id=java.util.Arrays.asList(ExerciseLibrary.ALL).indexOf(e);
  if(id<0)return;
  Pose q=pose(id,t,phase);
  c.save();c.translate(7,7);c.scale(0.94f,0.94f);
  round(c,4,-5,228,182,12,BG);line(c,18,177,214,177,0xff2e434b,1.5f);
  equipment(c,id,q,t,phase);
  int upperLeg=has(e,"Nogi")||has(e,"Pośladki")?HOT:SHORTS;
  int lowerLeg=has(e,"Łydki")?HOT:SKIN;
  int upperArm=has(e,"Biceps")||has(e,"Triceps")||has(e,"Barki")?HOT:SKIN;
  int lowerArm=has(e,"Przedramiona")?HOT:SKIN;
  int torso=has(e,"Klatka")||has(e,"Plecy")||has(e,"Brzuch")?HOT:SHIRT;
  chain(c,q.otherLeg,upperLeg==HOT?0xffb84f39:DARK,lowerLeg==HOT?0xffb84f39:DARK,14);
  foot(c,q.otherLeg,q.front,id==4||id==44,t,DARK);
  chain(c,q.otherArm,upperArm==HOT?0xffb84f39:DARK,lowerArm==HOT?0xffb84f39:DARK,10);
  line(c,q.h,q.s,torso,q.front?34:27);
  line(c,q.h,lerp(q.h,q.s,0.22f),upperLeg,25);
  line(c,q.s,q.head,SKIN,10);disk(c,q.head,12,SKIN);
  if(!q.front)disk(c,q.head.plus(7,-1),1.4f,0xff52656b);
  chain(c,q.leg,upperLeg,lowerLeg,14);foot(c,q.leg,q.front,id==4||id==44,t,0xffdbe5e7);
  chain(c,q.arm,upperArm,lowerArm,10);disk(c,q.arm.c,5.2f,SKIN);disk(c,q.otherArm.c,4.7f,DARK);
  if(id==45||id==46){V hand=polar(q.arm.c,9,q.wrist);line(c,q.arm.c,hand,SKIN,6);dumbbell(c,hand,90+q.wrist);}
  else if(id==9){dumbbell(c,q.arm.c,90);}
  else if(id==11||id==12||id==13||id==14||id==10||id==24||id==30||id==32||id==33||id==34||id==37||id==38){
   if(q.front)dumbbell(c,q.otherArm.c,0);
   dumbbell(c,q.arm.c,id==30||id==38?90:0);
  }else if(id==15||id==16||id==31||id==35||id==39){if(id==15)bar(c,q.s,q.s,false);else bar(c,q.arm.c,q.otherArm.c,q.front);}
  c.restore();
 }
}
