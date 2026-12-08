package pl.fitplan.app;

import android.graphics.*;
import java.util.*;

final class AnatomyModel {
 // Articulated ellipsoids in 3D world coordinates, projected orthographically.
 // Smooth highlights and separate muscle volumes give a shaded mannequin, without bundled images.
 static final int SILVER=0xffadb8bd, TENDON=0xff83949b, RED=0xffd94e39, DARK=0xff34434b;
 static final double YAW=0.36, CS=Math.cos(YAW), SN=Math.sin(YAW);
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 final ArrayList<Part> parts=new ArrayList<>(45);
 static final class V{
 final float x,y,z;
 V(float x,float y,float z){this.x=x;this.y=y;this.z=z;}
 V add(V b){return new V(x+b.x,y+b.y,z+b.z);}
 V sub(V b){return new V(x-b.x,y-b.y,z-b.z);}
 V mul(float k){return new V(x*k,y*k,z*k);}
 V unit(){float n=(float)Math.sqrt(x*x+y*y+z*z);return n<0.001f?new V(0,1,0):mul(1/n);}
 V cross(V b){return new V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
 }
 static final class Part{
 final V center,axis,side,depth;final float len,w,h;final int color;final float sort;
 Part(V center,V axis,float len,float w,float h,int color){
 this.center=center;this.axis=axis.unit();V s=this.axis.cross(new V(0,0,1));
 if(Math.abs(this.axis.z)>0.98f)s=this.axis.cross(new V(0,1,0));
 side=s.unit();depth=this.axis.cross(side).unit();this.len=len;this.w=w;this.h=h;this.color=color;sort=projectDepth(center);
 }
 }
 static float px(V v){return (float)(116+(v.x-116)*CS+v.z*SN);}
 static float py(V v){return v.y;}
 static float projectDepth(V v){return (float)(v.z*CS-(v.x-116)*SN);}
 static V at(float[] p,int i,float z){return new V(p[i*2],p[i*2+1],z);}
 static V mix(V a,V b,float t){return a.mul(1-t).add(b.mul(t));}
 static float distance(V a,V b){V d=a.sub(b);return (float)Math.sqrt(d.x*d.x+d.y*d.y+d.z*d.z);}
 static int color(int base,float shade){return Color.rgb(Math.min(255,Math.round(Color.red(base)*shade)),Math.min(255,Math.round(Color.green(base)*shade)),Math.min(255,Math.round(Color.blue(base)*shade)));}
 void ball(V center,V axis,float length,float width,float depth,int color){parts.add(new Part(center,axis,length,width,depth,color));}
 void segment(V a,V b,float width,float depth,int color){ball(mix(a,b,.5f),b.sub(a),Math.max(1,distance(a,b)*.54f),width,depth,color);}
 boolean has(ExerciseLibrary.E e,String s){return e.m.contains(s);}
 int tint(boolean active){return active?RED:SILVER;}
 void leg(V hip,V knee,V foot,boolean near,boolean thigh,boolean glute,boolean calf){
 segment(hip,knee,6.6f,6.4f,TENDON);segment(knee,foot,4.2f,4.4f,TENDON);
 V axis=knee.sub(hip);
 ball(mix(hip,knee,.39f).add(new V(1,0,near?2:-2)),axis,distance(hip,knee)*.43f,8.2f,7.1f,tint(thigh));
 ball(mix(hip,knee,.45f).add(new V(-3,0,near?2:-2)),axis,distance(hip,knee)*.36f,5.5f,5.5f,tint(thigh||glute));
 ball(knee,new V(0,1,0),5.2f,5.4f,5.1f,TENDON);
 ball(mix(knee,foot,.32f),foot.sub(knee),distance(knee,foot)*.34f,6.1f,5.5f,tint(calf));
 ball(mix(knee,foot,.72f),foot.sub(knee),distance(knee,foot)*.29f,3.8f,3.8f,SILVER);
 ball(foot.add(new V(5,1,0)),new V(1,0,0),9,3.4f,4.3f,DARK);
 }
 void arm(V shoulder,V elbow,V hand,boolean near,boolean biceps,boolean triceps,boolean fore,boolean deltoid){
 segment(shoulder,elbow,4.5f,4.4f,TENDON);segment(elbow,hand,3.6f,3.6f,TENDON);
 V axis=elbow.sub(shoulder);
 ball(shoulder,axis,8,7.2f,7,tint(deltoid));
 ball(mix(shoulder,elbow,.53f).add(new V(2,0,near?1:-1)),axis,distance(shoulder,elbow)*.38f,5.7f,5.4f,tint(biceps));
 ball(mix(shoulder,elbow,.48f).add(new V(-3,0,near?1:-1)),axis,distance(shoulder,elbow)*.38f,4.8f,5.1f,tint(triceps));
 ball(elbow,new V(0,1,0),3.7f,3.9f,3.8f,TENDON);
 ball(mix(elbow,hand,.35f),hand.sub(elbow),distance(elbow,hand)*.37f,4.8f,4.6f,tint(fore));
 ball(hand,hand.sub(elbow),4.8f,3.8f,3.4f,SILVER);
 }
 void dumbbell(V hand,boolean bar){
 if(bar)return; // common bar is drawn separately through both hands
 V axis=new V(0,0,1);
 ball(hand,axis,9,1.8f,1.8f,TENDON);
 ball(hand.add(new V(0,0,-8)),axis,3,6,6,DARK);
 ball(hand.add(new V(0,0,8)),axis,3,6,6,DARK);
 }
 void draw(Canvas c,ExerciseLibrary.E e,float[] p,float t){
 parts.clear();
 V neck=at(p,1,0),hip=at(p,2,0),head=at(p,0,0);
 V torso=neck.sub(hip).unit();V up=new V(0,-1,0);
 boolean back=has(e,"Plecy"),chest=has(e,"Klatka"),abs=has(e,"Brzuch")||has(e,"Stabilizacja"),glute=has(e,"Pośladki"),thigh=has(e,"Nogi"),calf=has(e,"Łydki"),bi=has(e,"Biceps"),tri=has(e,"Triceps"),fore=has(e,"Przedramiona"),deltoid=has(e,"Barki");
 // Neutral base volumes, then paired surface muscle groups.
 ball(mix(hip,neck,.58f),torso,distance(hip,neck)*.48f,11.0f,14.2f,SILVER);
 ball(mix(hip,neck,.24f),torso,distance(hip,neck)*.28f,9.0f,10.0f,SILVER);
 ball(hip,torso,7.8f,9.5f,11,DARK);
 for(int sign:new int[]{-1,1}){
 float z=sign*9f;
 V pelvis=hip.add(new V(0,0,z*.8f)),shoulder=neck.add(new V(0,2,z*1.35f));
 ball(pelvis.add(new V(-3,0,0)),torso,8,7,6,tint(glute));
 V rib=mix(hip,neck,.69f).add(new V(5,0,z*.65f));
 ball(rib,torso,8.5f,5.7f,7.2f,tint(chest));
 V lat=mix(hip,neck,.56f).add(new V(-5,0,z*.72f));
 ball(lat,torso,12.5f,5.4f,6.2f,tint(back));
 for(int j=0;j<3;j++){V ab=mix(hip,neck,.25f+j*.14f).add(new V(6,0,z*.36f));ball(ab,torso,3.1f,3.8f,3.3f,tint(abs));}
 V knee=at(p,5,z*.8f),foot=at(p,6,z*.8f);
 if(sign<0&&e.k.equals("lunge")){knee=new V(83,145,z);foot=new V(56,169,z);}
 if(sign<0&&(e.k.equals("bike")||e.k.equals("treadmill")||e.k.equals("elliptical"))){knee=new V(220-p[10],p[11],z);foot=new V(220-p[12],p[13],z);}
 leg(pelvis,knee,foot,sign>0,thigh,glute,calf);
 V elbow=at(p,3,sign*13f),hand=at(p,4,sign*13f);
 if(sign<0&&e.k.equals("rowbench")){elbow=new V(171,91,-12);hand=new V(171,129,-12);}
 if(e.k.equals("lateral")){elbow=new V(p[6],p[7],sign*(13+25*t));hand=new V(p[8],p[9],sign*(13+43*t));}
 arm(shoulder,elbow,hand,sign>0,bi,tri,fore,deltoid);
 if(e.g.equals("Hantle")&&!(sign<0&&e.k.equals("rowbench")))dumbbell(hand,false);
 }
 segment(neck,head,4.5f,4.5f,SILVER);
 ball(head,up,10.8f,7.9f,7.7f,SILVER);
 ball(head.add(new V(3,3,0)),up,5.7f,6.1f,6.4f,SILVER);
 if(e.g.equals("Sztanga")){
 V hand=at(p,4,0);if(e.n.equals("Przysiad ze sztangą"))hand=neck.add(new V(-3,1,0));
 V axis=new V(0,0,1);ball(hand,axis,31,1.6f,1.6f,TENDON);
 for(int sign:new int[]{-1,1})ball(hand.add(new V(0,0,sign*28)),axis,4,10,10,DARK);
 }
 if(e.k.equals("pulldown")||e.k.equals("hang")){V hand=at(p,4,0);ball(hand,new V(0,0,1),26,1.5f,1.5f,TENDON);}
 paint.setStyle(Paint.Style.FILL);paint.setShader(new RadialGradient(116,173,54,new int[]{0x65000000,0x00000000},null,Shader.TileMode.CLAMP));c.save();c.scale(1,.17f,116,173);c.drawCircle(116,173,54,paint);c.restore();paint.setShader(null);
 Collections.sort(parts,(a,b)->Float.compare(a.sort,b.sort));
 for(Part part:parts)render(c,part);
 }
 void drawGrips(Canvas c,ExerciseLibrary.E e,PointF[] hands,PointF neck){
 parts.clear();
 if(e.g.equals("Hantle")){
   for(int i=0;i<2;i++){
     if((e.k.equals("rowbench")||e.n.equals("Goblet squat"))&&i==0)continue;
     PointF hand=hands[i];
     dumbbell(new V((float)(116+(hand.x-116)/CS),hand.y,0),false);
   }
 }
 if(e.g.equals("Sztanga")||e.k.equals("pulldown")||e.k.equals("hang")){
   float mid=(hands[0].x+hands[1].x)*.5f,y=(hands[0].y+hands[1].y)*.5f;
   if(e.n.equals("Przysiad ze sztangą")){mid=neck.x;y=neck.y+3;}
   paint.setShader(null);paint.setColor(TENDON);paint.setStrokeWidth(2.5f);
   c.drawLine(mid-24,y,mid+24,y,paint);
   if(e.g.equals("Sztanga")){
     paint.setColor(DARK);
     for(int sign:new int[]{-1,1})c.drawRoundRect(mid+sign*22-2,y-7,mid+sign*22+2,y+7,1,1,paint);
   }
 }
 Collections.sort(parts,(a,b)->Float.compare(a.sort,b.sort));
 for(Part part:parts)render(c,part);
 }
 void render(Canvas c,Part p){
 // Projection of the 3D ellipsoid: covariance of its three projected axes.
 float x=px(p.center),y=py(p.center);
 V a=p.axis.mul(p.len),b=p.side.mul(p.w),d=p.depth.mul(p.h);
 float ax=px(a.add(new V(116,0,0)))-116,ay=a.y,bx=px(b.add(new V(116,0,0)))-116,by=b.y,dx=px(d.add(new V(116,0,0)))-116,dy=d.y;
 float xx=ax*ax+bx*bx+dx*dx,yy=ay*ay+by*by+dy*dy,xy=ax*ay+bx*by+dx*dy;
 float theta=(float)(.5*Math.atan2(2*xy,xx-yy));
 float disc=(float)Math.sqrt((xx-yy)*(xx-yy)+4*xy*xy);
 float major=(float)Math.sqrt(Math.max(.4f,(xx+yy+disc)/2)),minor=(float)Math.sqrt(Math.max(.4f,(xx+yy-disc)/2));
 c.save();c.translate(x,y);c.rotate((float)Math.toDegrees(theta));c.scale(major,minor);
 paint.setStyle(Paint.Style.FILL);
 paint.setShader(new RadialGradient(-.32f,-.37f,1.38f,new int[]{color(p.color,1.55f),color(p.color,1.07f),color(p.color,.69f),color(p.color,.42f)},new float[]{0,.32f,.74f,1},Shader.TileMode.CLAMP));
 c.drawOval(-1,-1,1,1,paint);paint.setShader(null);
 c.restore();
 }
}
