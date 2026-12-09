package pl.fitplan.app;

import android.content.Context;
import android.graphics.*;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Decode only requested assets off the UI thread; thumbnail and full sheet caches are separate. */
final class AnatomicalExerciseFrames {
 private static final String DIR="anatomical_exercises/";
 private static final int GRID=4, FRAMES=16, MAX_SIDE=2048;
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final Handler ui=new Handler(Looper.getMainLooper());
 private static final LruCache<String,Bitmap> posters=new LruCache<String,Bitmap>(8*1024*1024){
  @Override protected int sizeOf(String k,Bitmap v){return v.getAllocationByteCount();}
 };
 private static final LruCache<String,Bitmap> sheets=new LruCache<String,Bitmap>(16*1024*1024){
  @Override protected int sizeOf(String k,Bitmap v){return v.getAllocationByteCount();}
 };
 private static final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private static String slug(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('ł','l'),Normalizer.Form.NFD).replaceAll("\\p{M}+","").replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");}
 static String assetName(ExerciseLibrary.E e){return slug(e.n)+"__"+slug(e.g)+".webp";}
 static Future<?> request(Context context,ExerciseLibrary.E e,boolean mini,Consumer<Bitmap> done){
  final Context app=context.getApplicationContext();final String name=assetName(e);
  return worker.submit(()->{
   Bitmap bitmap=null;
   try{
    LruCache<String,Bitmap> cache=mini?posters:sheets;bitmap=cache.get(name);
    if(bitmap==null && !Thread.currentThread().isInterrupted()){
     BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
     try(InputStream in=app.getAssets().open(DIR+name)){BitmapFactory.decodeStream(in,null,bounds);}
     if(bounds.outWidth>=256&&bounds.outHeight>=256&&bounds.outWidth<=MAX_SIDE&&bounds.outHeight<=MAX_SIDE&&bounds.outWidth%GRID==0&&bounds.outHeight%GRID==0){
      BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
      if(mini){
       // Decode the full sheet once on worker, then retain only a small independent poster.
       Bitmap all;try(InputStream in=app.getAssets().open(DIR+name)){all=BitmapFactory.decodeStream(in,null,opts);}
       if(all!=null){int fw=all.getWidth()/GRID,fh=all.getHeight()/GRID;float s=Math.min(1f,Math.min(320f/fw,320f/fh));bitmap=Bitmap.createBitmap(Math.max(1,Math.round(fw*s)),Math.max(1,Math.round(fh*s)),Bitmap.Config.ARGB_8888);new Canvas(bitmap).drawBitmap(all,new Rect(1,1,fw-1,fh-1),new Rect(0,0,bitmap.getWidth(),bitmap.getHeight()),new Paint(Paint.FILTER_BITMAP_FLAG));all.recycle();}
      }else try(InputStream in=app.getAssets().open(DIR+name)){bitmap=BitmapFactory.decodeStream(in,null,opts);}
      if(bitmap!=null)cache.put(name,bitmap);
     }
    }
   }catch(Exception ignored){}
   if(!Thread.currentThread().isInterrupted()){final Bitmap result=bitmap;ui.post(()->done.accept(result));}
  });
 }
 static void draw(Canvas c,Bitmap bitmap,boolean mini,float phase,int w,int h){
  if(bitmap==null||w<=0||h<=0)return;
  Rect src;
  if(mini)src=new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
  else{int fw=bitmap.getWidth()/GRID,fh=bitmap.getHeight()/GRID,i=Math.max(0,Math.min(FRAMES-1,(int)(phase*FRAMES)));int x=i%GRID*fw,y=i/GRID*fh;src=new Rect(x+1,y+1,x+fw-1,y+fh-1);}
  float s=Math.min((float)w/src.width(),(float)h/src.height()),dw=src.width()*s,dh=src.height()*s;
  c.drawColor(0xff171f24);c.drawBitmap(bitmap,src,new RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),paint);
 }
}
