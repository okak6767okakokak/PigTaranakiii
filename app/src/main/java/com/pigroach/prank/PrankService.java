package com.pigroach.prank;
import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.media.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import java.util.Random;
public class PrankService extends Service {
    static volatile boolean running=false;
    private static final String STOP="com.pigroach.prank.STOP";
    private WindowManager wm; private CritterView view;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Random rng=new Random();
    private SoundPool pool; private int grunt; private boolean loaded, sound;
    private PowerManager power; private KeyguardManager keyguard;
    private boolean screenActive(){return power.isInteractive()&&!keyguard.isKeyguardLocked();}
    private final Runnable oink=new Runnable(){public void run(){if(!running)return;if(!Settings.canDrawOverlays(PrankService.this)){stopSelf();return;}if(sound&&loaded&&screenActive()&&pool!=null)pool.play(grunt,.70f,.70f,1,0,.85f+rng.nextFloat()*.30f);handler.postDelayed(this,2500+rng.nextInt(5500));}};
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onCreate(){super.onCreate();wm=getSystemService(WindowManager.class);power=getSystemService(PowerManager.class);keyguard=getSystemService(KeyguardManager.class);NotificationChannel ch=new NotificationChannel("prank","PigRoach — активный эффект",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);getSystemService(NotificationManager.class).createNotificationChannel(ch);}
    private Notification notification(){PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,PrankService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);return new Notification.Builder(this,"prank").setSmallIcon(R.drawable.ic_pig).setContentTitle("PigRoach активен").setContentText("Тараканы и свиньи поверх экрана").setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Остановить",stop).build()).build();}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        startForeground(23,notification());
        if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        SharedPreferences p=getSharedPreferences("settings",MODE_PRIVATE);sound=p.getBoolean("sound",true);
        clearOverlay();handler.removeCallbacks(oink);if(pool!=null){pool.release();pool=null;}loaded=false;
        try{
            view=new CritterView(this,p.getInt("roaches",6),p.getInt("pigs",2));
            WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
            lp.alpha=.78f;lp.gravity=Gravity.TOP|Gravity.LEFT;lp.setTitle("PigRoach animation");wm.addView(view,lp);
            if(sound){pool=new SoundPool.Builder().setMaxStreams(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).build();pool.setOnLoadCompleteListener((sp,sample,status)->{if(sp==pool&&status==0)loaded=true;});grunt=pool.load(this,R.raw.oink,1);}
            running=true;handler.postDelayed(oink,1100);
        }catch(RuntimeException e){stopSelf();}
        return START_NOT_STICKY;
    }
    private void clearOverlay(){if(view!=null){view.halt();try{wm.removeViewImmediate(view);}catch(RuntimeException ignored){}view=null;}}
    @Override public void onTaskRemoved(Intent root){stopSelf();super.onTaskRemoved(root);}
    @Override public void onDestroy(){running=false;handler.removeCallbacksAndMessages(null);clearOverlay();if(pool!=null){pool.release();pool=null;}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}