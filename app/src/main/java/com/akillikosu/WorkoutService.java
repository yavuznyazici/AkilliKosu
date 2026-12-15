package com.akillikosu;
import android.app.*;import android.content.*;import android.os.*;import android.media.*;import java.util.*;
public class WorkoutService extends Service {
 static final String CHANNEL="timer"; Handler h=new Handler(Looper.getMainLooper()); Ringtone ring; PowerManager.WakeLock lock;
 android.content.SharedPreferences p; final Runnable tick=new Runnable(){public void run(){if(p.getBoolean("active",false)){long end=p.getLong("end",0);if(end>0&&System.currentTimeMillis()>=end){p.edit().putLong("end",0).putBoolean("waiting",true).apply();alert();}notifyState();h.postDelayed(this,1000);}else stopSelf();}};
 public void onCreate(){super.onCreate();p=Store.p(this);NotificationManager n=getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel(CHANNEL,"Antrenman sayacı",NotificationManager.IMPORTANCE_LOW));lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"AkilliKosu:timer");lock.acquire(4*60*60*1000L);}
 public int onStartCommand(Intent i,int f,int id){startForeground(1,notification());h.removeCallbacks(tick);if(!p.getBoolean("waiting",false))silence();h.post(tick);return START_STICKY;}
 void alert(){if(p.getBoolean("sound",true)){ring=RingtoneManager.getRingtone(this,RingtoneManager.getDefaultUri(p.getBoolean("alarm",false)?RingtoneManager.TYPE_ALARM:RingtoneManager.TYPE_NOTIFICATION));if(ring!=null){if(Build.VERSION.SDK_INT>=28)ring.setLooping(p.getBoolean("alarm",false));ring.play();}}if(p.getBoolean("vibrate",true))getSystemService(Vibrator.class).vibrate(VibrationEffect.createOneShot(900,VibrationEffect.DEFAULT_AMPLITUDE));}
 void silence(){if(ring!=null){ring.stop();ring=null;}}
 Notification notification(){return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("Akıllı Koşu").setContentText(p.getBoolean("waiting",false)?"Set bitti • OK bekleniyor":"Antrenman sürüyor").setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).setOngoing(true).build();}
 void notifyState(){getSystemService(NotificationManager.class).notify(1,notification());}
 public void onDestroy(){h.removeCallbacks(tick);silence();if(lock!=null&&lock.isHeld())lock.release();super.onDestroy();}public IBinder onBind(Intent i){return null;}
}
