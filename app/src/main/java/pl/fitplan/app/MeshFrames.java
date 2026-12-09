package pl.fitplan.app;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;
import android.view.View;
import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** Offline baked frames of a skinned polygon mesh. No per-frame mesh work on UI. */
final class MeshFrames {
    private static final int COLS=5, ROWS=4, COUNT=20;
    private static final Paint PAINT=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private static final ExecutorService WORK=Executors.newSingleThreadExecutor();
    private static final HashSet<Integer> pending=new HashSet<>(), missing=new HashSet<>();
    private static final LruCache<Integer,Bitmap> CACHE=new LruCache<Integer,Bitmap>(40*1024*1024){
        @Override protected int sizeOf(Integer k,Bitmap b){return b.getAllocationByteCount();}
    };
    private static Bitmap posters;
    private static void drawPoster(Canvas canvas,Context context,int index){
        if(posters==null){
            try(java.io.InputStream input=context.getAssets().open("exercise_mesh/posters.webp")){
                posters=BitmapFactory.decodeStream(input);
            }catch(java.io.IOException error){
                android.util.Log.w("FitPlan","Brak podglądu ćwiczeń",error);
            }
        }
        if(posters==null)return;
        int w=posters.getWidth()/8,h=posters.getHeight()/((ExerciseLibrary.BASE.length+7)/8);
        int x=index%8*w,y=index/8*h;
        canvas.drawBitmap(posters,new Rect(x,y,x+w,y+h),new RectF(0,-10,232,192),PAINT);
    }
    static void addMap(android.widget.LinearLayout parent,ExerciseLibrary.E exercise){
        int index=java.util.Arrays.asList(ExerciseLibrary.ALL).indexOf(exercise);
        try(java.io.InputStream input=parent.getContext().getAssets().open("exercise_mesh/map-"+index+".webp")){
            android.widget.ImageView map=new android.widget.ImageView(parent.getContext());
            map.setImageBitmap(BitmapFactory.decodeStream(input));
            map.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            map.setContentDescription("Mapa mięśni z przodu i z tyłu: "+exercise.m);
            int height=Math.round(172*parent.getResources().getDisplayMetrics().density);
            parent.addView(map,new android.widget.LinearLayout.LayoutParams(-1,height));
        }catch(java.io.IOException error){
            android.util.Log.w("FitPlan","Brak mapy mięśni: "+exercise.n,error);
        }
    }
    static boolean draw(Canvas c,Context context,ExerciseLibrary.E e,float t,View view,boolean mini){
        int id=-1;for(int i=0;i<ExerciseLibrary.ALL.length;i++)if(ExerciseLibrary.ALL[i]==e){id=i;break;}
        if(id<0)return false;
        final int index=id;
        final int key=mini ? index : index+ExerciseLibrary.ALL.length;
        Bitmap image=CACHE.get(key);
        if(image==null){
            final Context app=context.getApplicationContext();
            synchronized(pending){
                if(!pending.contains(key)&&!missing.contains(key)){
                    pending.add(key);
                    WORK.execute(()->{
                        Bitmap b=null;
                        try(java.io.InputStream in=app.getAssets().open("exercise_mesh/"+index+".webp")){
                            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;
                            opts.inSampleSize=mini ? 4 : 1;
                            b=BitmapFactory.decodeStream(in,null,opts);
                        }catch(java.io.IOException|RuntimeException ignored){}
                        synchronized(pending){
                            if(b!=null)CACHE.put(key,b);else missing.add(key);
                            pending.remove(key);
                        }
                        view.postInvalidate();
                    });
                }
            }
            drawPoster(c,context,index);
            return false;
        }
        int i=Math.max(0,Math.min(COUNT-1,Math.round(t*(COUNT-1))));
        int w=image.getWidth()/COLS,h=image.getHeight()/ROWS,x=(i%COLS)*w,y=(i/COLS)*h;
        c.drawBitmap(image,new Rect(x,y,x+w,y+h),new RectF(0,-10,232,192),PAINT);
        return true;
    }
}
