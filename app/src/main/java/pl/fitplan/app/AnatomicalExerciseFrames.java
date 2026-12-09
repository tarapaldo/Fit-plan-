package pl.fitplan.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.LruCache;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Offline, individually reviewed anatomical frame sheets shared by list and detail views. */
final class AnatomicalExerciseFrames {
 private static final String DIR="anatomical_exercises/";
 private static final int GRID=4, FRAMES=16, MAX_SIDE=2048;
 private static final Set<String> missing=new HashSet<>();
 private static final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(24*1024*1024){
  @Override protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
 };
 private static final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private static String slug(String s){
  return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('ł','l'),Normalizer.Form.NFD)
      .replaceAll("\\p{M}+","").replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
 }
 static String assetName(ExerciseLibrary.E e){return slug(e.n)+"__"+slug(e.g)+".webp";}
 private static Bitmap load(Context context,String name){
  Bitmap found=cache.get(name);if(found!=null)return found;
  if(missing.contains(name))return null;
  try {
   BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
   try(InputStream in=context.getAssets().open(DIR+name)){BitmapFactory.decodeStream(in,null,bounds);}
   if(bounds.outWidth<256||bounds.outHeight<256||bounds.outWidth>MAX_SIDE||bounds.outHeight>MAX_SIDE
      ||bounds.outWidth%GRID!=0||bounds.outHeight%GRID!=0){missing.add(name);return null;}
   BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
   try(InputStream in=context.getAssets().open(DIR+name)){found=BitmapFactory.decodeStream(in,null,opts);}
   if(found!=null){cache.put(name,found);return found;}
  }catch(IOException|RuntimeException ignored){}
  missing.add(name);return null;
 }
 static boolean draw(Canvas c,Context context,ExerciseLibrary.E e,float phase,int w,int h){
  if(w<=0||h<=0)return false;
  Bitmap atlas=load(context,assetName(e));if(atlas==null)return false;
  int fw=atlas.getWidth()/GRID,fh=atlas.getHeight()/GRID;
  int i=Math.max(0,Math.min(FRAMES-1,(int)(phase*FRAMES)));
  int x=(i%GRID)*fw,y=(i/GRID)*fh;
  // The import workflow strips grid lines; reserve a one-pixel guard for filtered edges.
  Rect src=new Rect(x+1,y+1,x+fw-1,y+fh-1);
  float scale=Math.min((float)w/src.width(),(float)h/src.height());
  float dw=src.width()*scale,dh=src.height()*scale;
  c.drawColor(0xffffffff);
  c.drawBitmap(atlas,src,new RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),paint);
  return true;
 }
}
