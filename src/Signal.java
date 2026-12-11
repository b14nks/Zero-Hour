package app.pulseclock.android;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import java.time.*;
import java.util.*;

public class Signal extends BroadcastReceiver {
 static final String CHANNEL="rings";
 static final int FLAGS=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("clock",0);}
 static AlarmManager manager(Context c){return c.getSystemService(AlarmManager.class);}
 static NotificationManager notes(Context c){return c.getSystemService(NotificationManager.class);}
 static void channel(Context c){
  NotificationChannel n=new NotificationChannel(CHANNEL,"Alarms and timers",4);
  n.enableVibration(true);
  n.setSound(RingtoneManager.getDefaultUri(4),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
  notes(c).createNotificationChannel(n);
 }
 static long next(int minute){
  ZonedDateTime now=ZonedDateTime.now();
  LocalTime time=LocalTime.of(minute/60,minute%60);
  ZonedDateTime at=now.toLocalDate().atTime(time).atZone(now.getZone());
  if(!at.isAfter(now))at=now.toLocalDate().plusDays(1).atTime(time).atZone(now.getZone());
  return at.toInstant().toEpochMilli();
 }
 static PendingIntent action(Context c,int id,String op){
  return PendingIntent.getBroadcast(c,id,new Intent(c,Signal.class).setAction(op).putExtra("id",id),FLAGS);
 }
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,0,new Intent(c,Main.class),FLAGS);}
 static void schedule(Context c,int id,long at){
  PendingIntent pi=action(c,id,"ring");
  if(at==0)manager(c).cancel(pi);
  else if(id==1)manager(c).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,pi);
  else manager(c).setAlarmClock(new AlarmManager.AlarmClockInfo(at,open(c)),pi);
  prefs(c).edit().putLong("due"+id,at).apply();
 }
 static Set<String> alarms(Context c){return new TreeSet<>(prefs(c).getStringSet("alarms",Collections.emptySet()));}
 static void alert(Context c,int id){
  channel(c);
  Notification.Builder b=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.pulse)
   .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
   .setContentTitle(id==1?"Timer complete":"Zero Hour • Alarm")
   .setContentText(id==1?"Time is up":String.format(Locale.US,"%02d:%02d",(id-10)/60,(id-10)%60))
   .setContentIntent(open(c)).setTimeoutAfter(300000)
   .addAction(0,"Dismiss",action(c,id,"dismiss"));
  if(id!=1)b.addAction(0,"Snooze 5 min",action(c,id,"snooze"));
  Notification n=b.build();
  n.flags|=Notification.FLAG_INSISTENT;
  notes(c).notify(id,n);
 }
 public void onReceive(Context c,Intent i){
  String op=i.getAction();
  int id=i.getIntExtra("id",0);
  SharedPreferences p=prefs(c);
  if(id!=0){
   if("ring".equals(op)){
    long due=p.getLong("due"+id,0);
    if(due==0)return;
    if(id==1)p.edit().remove("left").remove("end").apply();
    p.edit().remove("due"+id).apply();
    alert(c,id);
   }else{
    notes(c).cancel(id);
    if("snooze".equals(op))schedule(c,id,System.currentTimeMillis()+300000);
   }
   return;
  }
  boolean boot=Intent.ACTION_BOOT_COMPLETED.equals(op);
  if(boot)p.edit().remove("since").apply();
  for(String key:alarms(c)){
   int a=Integer.parseInt(key)+10;
   long due=p.getLong("due"+a,0);
   if(due>0){
    if(Intent.ACTION_TIMEZONE_CHANGED.equals(op))due=next(a-10);
    if(due<=System.currentTimeMillis()){
     schedule(c,a,0);
     if(System.currentTimeMillis()-due<300000)alert(c,a);
    }else schedule(c,a,due);
   }
  }
  long due=p.getLong("due1",0);
  if(due>0){
   if(boot)due=SystemClock.elapsedRealtime()+p.getLong("end",0)-System.currentTimeMillis();
   if(due<=SystemClock.elapsedRealtime()){
    schedule(c,1,0);
    p.edit().remove("end").apply();
    alert(c,1);
   }else{
    schedule(c,1,due);
    p.edit().putLong("end",System.currentTimeMillis()+due-SystemClock.elapsedRealtime()).apply();
   }
  }
 }
}
