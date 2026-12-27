package fr.respire365.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;

public class SessionService extends Service {
    public static final String START="fr.respire365.START", STOP="fr.respire365.STOP";
    public static final String CHANNEL="respire_session";
    public static volatile boolean running=false, completed=false;
    public static volatile long startedAt=0, durationMs=300000, stepMs=5000;
    private static final int NOTIFICATION=365;
    private final Handler h=new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wake;
    private int lastPhase=-1;
    private boolean finishing=false;
    
    public static long elapsed() {
        if(completed && !running) return durationMs;
        return running ? Math.max(0, Math.min(durationMs, SystemClock.elapsedRealtime()-startedAt)) : 0;
    }
    public static int phase() { return (int)(elapsed()/stepMs); }
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onCreate() {
        super.onCreate();
        NotificationChannel c=new NotificationChannel(CHANNEL,"Séance de respiration",NotificationManager.IMPORTANCE_LOW);
        c.setDescription("Notification silencieuse permettant de revenir à la séance ou de l’arrêter.");
        c.setSound(null,null);c.enableVibration(false);c.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(c);
    }
    private Notification notification() {
        PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,SessionService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle("Respire 365")
            .setContentText("Séance de respiration en cours")
            .setContentIntent(open)
            .setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(new Notification.Action.Builder(null,"Arrêter",stop).build())
            .build();
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        if(intent==null) { stopSelf(); return START_NOT_STICKY; }
        if(STOP.equals(intent.getAction())) { finish(false); return START_NOT_STICKY; }
        if(!START.equals(intent.getAction()) || running) return START_NOT_STICKY;
        h.removeCallbacksAndMessages(null); finishing=false;
        int seconds=Math.max(3,Math.min(10,intent.getIntExtra("seconds",5)));
        int minutes=Math.max(1,Math.min(20,intent.getIntExtra("minutes",5)));
        stepMs=seconds*1000L;durationMs=minutes*60000L;
        startedAt=SystemClock.elapsedRealtime();completed=false;lastPhase=-1;
        if(Build.VERSION.SDK_INT>=34)
            startForeground(NOTIFICATION,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        else startForeground(NOTIFICATION,notification());
        PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
        if(pm!=null) {
            wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Respire365:session");
            wake.setReferenceCounted(false);
            wake.acquire(durationMs+3000L);
        }
        running=true;
        tick.run();
        return START_NOT_STICKY;
    }
    private final Runnable tick=new Runnable() {
        @Override public void run() {
            if(!running) return;
            long ms=SystemClock.elapsedRealtime()-startedAt;
            if(ms>=durationMs) { finish(true); return; }
            int phase=(int)(ms/stepMs);
            if(phase!=lastPhase) { lastPhase=phase;Haptics.pulse(SessionService.this,phase%2==0); }
            h.postDelayed(this,Math.max(1,Math.min(stepMs-ms%stepMs,durationMs-ms)));
        }
    };
    private void finish(boolean done) {
        if(finishing && done) return;
        h.removeCallbacksAndMessages(null);
        finishing=true;running=false;completed=done;
        Haptics.cancel(this);
        if(done) {
            Haptics.end(this);
            h.postDelayed(this::cleanup,400);
        } else cleanup();
    }
    private void cleanup() {
        if(wake!=null && wake.isHeld()) wake.release();
        wake=null;
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }
    @Override public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        Haptics.cancel(this);
        if(wake!=null && wake.isHeld()) wake.release();
        wake=null;
        running=false;
        super.onDestroy();
    }
}
