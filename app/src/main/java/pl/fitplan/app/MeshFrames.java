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
    private static final LruCache<Integer,Bitmap> CACHE=new LruCache<Integer,Bitmap>(28*1024*1024){
        @Override protected int sizeOf(Integer k,Bitmap b){return b.getAllocationByteCount();}
    };
    static boolean draw(Canvas c,Context context,ExerciseLibrary.E e,float t,View view){
        int id=-1;for(int i=0;i<ExerciseLibrary.ALL.length;i++)if(ExerciseLibrary.ALL[i]==e){id=i;break;}
        if(id<0)return false;
        final int index=id;
        Bitmap image=CACHE.get(index);
        if(image==null){
            final Context app=context.getApplicationContext();
            synchronized(pending){
                if(!pending.contains(index)&&!missing.contains(index)){
                    pending.add(index);
                    WORK.execute(()->{
                        Bitmap b=null;
                        try(java.io.InputStream in=app.getAssets().open("exercise_mesh/"+index+".webp")){
                            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;
                            b=BitmapFactory.decodeStream(in,null,opts);
                        }catch(java.io.IOException|RuntimeException ignored){}
                        synchronized(pending){
                            if(b!=null)CACHE.put(index,b);else missing.add(index);
                            pending.remove(index);
                        }
                        view.postInvalidate();
                    });
                }
            }
            return false;
        }
        int i=Math.max(0,Math.min(COUNT-1,Math.round(t*(COUNT-1))));
        int w=image.getWidth()/COLS,h=image.getHeight()/ROWS,x=(i%COLS)*w,y=(i/COLS)*h;
        c.drawBitmap(image,new Rect(x,y,x+w,y+h),new RectF(0,0,232,202),PAINT);
        return true;
    }
}
