package pl.fitplan.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/** Approved reference artwork. Six pre-rendered exercise frames; no live 3D model. */
final class ApprovedExerciseFrames {
 private static Bitmap atlas;
 private static boolean attempted;
 private static final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 static boolean draw(Canvas c,Context context,ExerciseLibrary.E e,float phase,int w,int h){
  if(!"Uginanie ramion".equals(e.n)||!"Hantle".equals(e.g))return false;
  if(!attempted){
   attempted=true;
   try(java.io.InputStream in=context.getAssets().open("approved_exercises/dumbbell_curl.webp")){
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;
    atlas=BitmapFactory.decodeStream(in,null,opts);
   }catch(java.io.IOException|RuntimeException ignored){}
  }
  if(atlas==null||atlas.getWidth()!=1530||atlas.getHeight()!=1016)return false;
  int i=Math.min(5,Math.max(0,(int)(phase*6f)));
  int x=(i%3)*510,y=(i/3)*508;
  c.drawColor(0xff10191f);
  float side=Math.min(w,h),left=(w-side)*.5f,top=(h-side)*.5f;
  c.drawBitmap(atlas,new Rect(x,y,x+510,y+508),new RectF(left,top,left+side,top+side),paint);
  return true;
 }
}
