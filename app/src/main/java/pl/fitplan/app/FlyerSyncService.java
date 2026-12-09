package pl.fitplan.app;

import android.app.job.*;
import android.content.*;

public final class FlyerSyncService extends JobService {
    private static final int JOB=9137;
    private Thread worker;
    static void schedule(Context context){
        JobScheduler scheduler=(JobScheduler)context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if(scheduler==null||scheduler.getPendingJob(JOB)!=null)return;
        JobInfo job=new JobInfo.Builder(JOB,new ComponentName(context,FlyerSyncService.class))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setRequiresBatteryNotLow(true)
            .setPeriodic(12*60*60*1000L).build();
        scheduler.schedule(job);
    }
    @Override public boolean onStartJob(JobParameters params){
        worker=new Thread(()->{
            FlyerReader.sync(getApplicationContext(),false);
            if(!Thread.currentThread().isInterrupted())jobFinished(params,false);
        });
        worker.start();return true;
    }
    @Override public boolean onStopJob(JobParameters params){if(worker!=null)worker.interrupt();return true;}
}
