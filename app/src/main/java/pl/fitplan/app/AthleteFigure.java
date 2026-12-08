package pl.fitplan.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;

import java.io.IOException;
import java.io.InputStream;

/** Articulates the approved athlete artwork at the display's native resolution. */
final class AthleteFigure {
    private static final String[] PARTS = {
        "trunk", "head", "arm", "forearm", "hand", "thigh", "shin", "shoe",
        "biceps","shoulder","forearms","chest","abs","quadriceps","calf"
    };
    private static final int TRUNK=0, HEAD=1, ARM=2, FOREARM=3, HAND=4, THIGH=5, SHIN=6, SHOE=7;
    // Source joint centres in each tightly cropped image.
    private static final float[][] ANCHORS = {
        {49,8,49,164}, {32,84,34,37}, {20,18,14,85}, {19,10,14,80},
        {11,6,16,24}, {26,15,16,103}, {29,10,15,129}, {19,7,30,40}
    };
    private static final int[] OVERLAY_BASE={ARM,ARM,FOREARM,TRUNK,TRUNK,THIGH,SHIN};
    private static final Bitmap[] textures = new Bitmap[PARTS.length];
    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    static void load(Context context) {
        if (textures[0] != null) return;
        for (int i=0; i<PARTS.length; i++) {
            try (InputStream input=context.getAssets().open("approved_exercises/"+PARTS[i]+".png")) {
                textures[i]=BitmapFactory.decodeStream(input);
                textures[i].setDensity(Bitmap.DENSITY_NONE);
            } catch (IOException error) {
                throw new IllegalStateException("Missing athlete artwork: "+PARTS[i], error);
            }
        }
    }

    private static PointF joint(float[] pose, int index) {
        return new PointF(pose[2*index],pose[2*index+1]);
    }

    private static PointF offset(PointF p, float x, float y) {
        return new PointF(p.x+x,p.y+y);
    }

    private static void piece(Canvas c,int part,PointF start,PointF end,float widthScale) {
        float[] a=ANCHORS[part<8?part:OVERLAY_BASE[part-8]];
        float dx=end.x-start.x,dy=end.y-start.y;
        float length=(float)Math.hypot(dx,dy);
        float sourceLength=(float)Math.hypot(a[2]-a[0],a[3]-a[1]);
        c.save();
        c.translate(start.x,start.y);
        c.rotate((float)Math.toDegrees(Math.atan2(dy,dx))-90);
        c.scale(widthScale,length/sourceLength);
        c.rotate(90-(float)Math.toDegrees(Math.atan2(a[3]-a[1],a[2]-a[0])));
        c.translate(-a[0],-a[1]);
        c.drawBitmap(textures[part],0,0,paint);
        c.restore();
    }

    static void draw(Canvas c,ExerciseLibrary.E e,float[] pose,float t,float phase,AnatomyModel equipment) {
        PointF neck=joint(pose,1),hip=joint(pose,2),head=joint(pose,0);
        float dx=hip.x-neck.x,dy=hip.y-neck.y;
        float len=Math.max(1f,(float)Math.hypot(dx,dy));
        float acrossX=dy/len,acrossY=-dx/len;
        PointF[] grips=new PointF[2];
        for (int side=0;side<2;side++) {
            float sign=side==0?-1:1;
            PointF pelvis=offset(hip,sign*8*acrossX,sign*8*acrossY);
            PointF knee=offset(joint(pose,5),sign*7,0);
            PointF foot=offset(joint(pose,6),sign*7,-3);
            boolean cardio=e.g.equals("Cardio");
            if (side==0 && cardio) {
                knee.x=e.s[10]+e.t[10]-pose[10]-7;
                knee.y=e.s[11]+e.t[11]-pose[11];
                foot.x=e.s[12]+e.t[12]-pose[12]-7;
                foot.y=e.s[13]+e.t[13]-pose[13]-3;
            }
            if (side==0 && e.k.equals("lunge")) {
                knee.x+=(83-e.t[10])*t;
                foot.x+=(56-e.t[12])*t;
            }
            if (e.k.equals("bike")) {
                float angle=phase*2*(float)Math.PI+(side==0?(float)Math.PI:0);
                foot=new PointF(113+22*(float)Math.cos(angle),141+17*(float)Math.sin(angle));
                knee=new PointF(128+15*(float)Math.cos(angle),115+12*(float)Math.sin(angle));
            }
            piece(c,THIGH,pelvis,knee,.35f);
            if(e.m.contains("Nogi")) piece(c,13,pelvis,knee,.35f);
            piece(c,SHIN,knee,foot,.33f);
            if(e.m.contains("Łydki")) piece(c,14,knee,foot,.33f);
            boolean seatedLeg=e.k.equals("legext") || e.k.equals("legcurl") || e.k.equals("hang");
            PointF toe=seatedLeg ? offset(foot,(foot.x-knee.x)*.18f+4,(foot.y-knee.y)*.18f+2) : offset(foot,4,9);
            piece(c,SHOE,foot,toe,.34f);
        }
        for (int side=0;side<2;side++) {
            float sign=side==0?-1:1;
            PointF shoulder=offset(neck,dx*.14f+sign*14*acrossX,dy*.14f+sign*14*acrossY);
            PointF elbow=offset(joint(pose,3),sign*14,0);
            PointF grip=offset(joint(pose,4),sign*14,0);
            if (e.k.equals("lateral")) {
                elbow=offset(shoulder,sign*(3+28*t),28*(1-t));
                grip=offset(elbow,sign*(2+28*t),29*(1-t));
            } else if (e.k.equals("pecdeck")) {
                elbow.x+=sign*16*(1-t);
                grip.x+=sign*(23-34*t);
            } else if (side==0 && e.k.equals("rowbench")) {
                elbow=new PointF(163,94);
                grip=new PointF(164,127);
            } else if (side==0 && (e.k.equals("treadmill") || e.k.equals("elliptical"))) {
                elbow.x=e.s[6]+e.t[6]-pose[6]-14;
                grip.x=e.s[8]+e.t[8]-pose[8]-14;
            }
            if (e.n.equals("Goblet squat")) {
                grip=offset(joint(pose,4),sign*2,0);
            }
            if (e.k.equals("wrist")) {
                // In these two exercises the moving joint is the wrist.
                elbow=offset(joint(e.s,3),sign*14,0);
            }
            if (side==1) {
                piece(c,TRUNK,neck,hip,.35f);
            if(e.m.contains("Brzuch")) piece(c,12,neck,hip,.35f);
                if(e.m.contains("Klatka")) piece(c,11,neck,hip,.35f);
                piece(c,HEAD,neck,head,.35f);
            }
            piece(c,ARM,shoulder,elbow,.35f);
            if(e.m.contains("Biceps")) piece(c,8,shoulder,elbow,.35f);
            if(e.m.contains("Barki")) piece(c,9,shoulder,elbow,.35f);
            float foreX=grip.x-elbow.x,foreY=grip.y-elbow.y;
            float foreLength=Math.max(1,(float)Math.hypot(foreX,foreY));
            PointF wrist=offset(grip,-4*foreX/foreLength,-4*foreY/foreLength);
            if (e.k.equals("wrist")) {
                wrist=offset(joint(e.s,4),sign*14-6,-1);
                grip=offset(wrist,6*(1-t),1-8*t);
            }
            piece(c,FOREARM,elbow,wrist,.34f);
            if(e.m.contains("Przedramiona")) piece(c,10,elbow,wrist,.34f);
            piece(c,HAND,wrist,offset(grip,2*foreX/foreLength,2*foreY/foreLength),.34f);
            grips[side]=grip;
        }
        equipment.drawGrips(c,e,grips,neck);
    }
}
