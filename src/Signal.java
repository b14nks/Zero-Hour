package app.zerohour.android;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import java.time.*;
import java.util.*;

public class Signal extends BroadcastReceiver {
 static final String HIDE_TIMES="hideAlarmTimes";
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
 static int days(Context c,int id){return prefs(c).getInt("days"+id,0);}
 static long next(Context c,int id){
  return Repeat.next(id-10,days(c,id),ZonedDateTime.now());
 }
 static void arm(Context c,int id,boolean enable){
  prefs(c).edit().remove("snooze"+id).apply();
  schedule(c,id,enable?next(c,id):0);
 }
 static PendingIntent action(Context c,int id,String op){
  return PendingIntent.getBroadcast(c,id,new Intent(c,Signal.class).setAction(op).putExtra("id",id),FLAGS);
 }
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,0,new Intent(c,Main.class),FLAGS);}
 static void startTimer(Context c,long millis,boolean newDuration){
  notes(c).cancel(1);
  schedule(c,1,SystemClock.elapsedRealtime()+millis);
  SharedPreferences.Editor edit=prefs(c).edit().putLong("end",System.currentTimeMillis()+millis).remove("left");
  if(newDuration)edit.putLong("duration",millis);
  edit.apply();
 }
 static void schedule(Context c,int id,long at){
  PendingIntent pi=action(c,id,"ring");
  if(at==0)manager(c).cancel(pi);
  else if(id==1)manager(c).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,pi);
  else manager(c).setAlarmClock(new AlarmManager.AlarmClockInfo(at,open(c)),pi);
  prefs(c).edit().putLong("due"+id,at).apply();
  if(id!=1)AlarmWidget.refresh(c);
 }
 static Set<String> alarms(Context c){return new TreeSet<>(prefs(c).getStringSet("alarms",Collections.emptySet()));}
 // The clock tab and home-screen widget must agree on which alarm is next.
 static int nearestAlarm(SharedPreferences p){
  int result=0;
  long earliest=Long.MAX_VALUE;
  for(String key:p.getStringSet("alarms",Collections.emptySet())){
   int id=Integer.parseInt(key)+10;
   long due=p.getLong("due"+id,0);
   if(due>0&&(due<earliest||(due==earliest&&id<result))){
    earliest=due;
    result=id;
   }
  }
  return result;
 }
 static Intent screen(Context c,int id){
  return new Intent(c,Ring.class).putExtra("id",id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
 }
 static boolean ringing(Context c,int id){
  for(android.service.notification.StatusBarNotification n:notes(c).getActiveNotifications())
   if(n.getId()==id)return true;
  return false;
 }
 static void alert(Context c,int id){
  channel(c);
  PendingIntent screen=PendingIntent.getActivity(c,id,screen(c,id),FLAGS);
  boolean hide=id!=1&&prefs(c).getBoolean(HIDE_TIMES,false);
  Notification.Builder b=new Notification.Builder(c,AlarmTone.channel(c,id)).setSmallIcon(R.drawable.zerohour)
   .setCategory(Notification.CATEGORY_ALARM).setVisibility(hide?Notification.VISIBILITY_PRIVATE:Notification.VISIBILITY_PUBLIC)
   .setContentTitle(id==1?"Timer complete":"ZeroHour • Alarm")
   .setShowWhen(!hide)
   .setContentText(id==1?"Time is up":hide?"Alarm ringing":String.format(Locale.US,"%02d:%02d",(id-10)/60,(id-10)%60))
   .setContentIntent(screen).setTimeoutAfter(300000)
   .addAction(0,"Dismiss",action(c,id,"dismiss"));
  if(id!=1)b.addAction(0,"Snooze 5 min",action(c,id,"snooze"));
  if(Build.VERSION.SDK_INT<34||notes(c).canUseFullScreenIntent())b.setFullScreenIntent(screen,true);
  Notification n=b.build();
  n.flags|=Notification.FLAG_INSISTENT;
  try{notes(c).notify(id,n);}
  catch(SecurityException unavailable){
   b.setFullScreenIntent(null,false);
   Notification fallback=b.setChannelId(CHANNEL).build();
   fallback.flags|=Notification.FLAG_INSISTENT;
   notes(c).notify(id,fallback);
  }
  prefs(c).edit().putInt("alertId",id).putLong("alertEvent",SystemClock.elapsedRealtimeNanos()).apply();
 }
 public void onReceive(Context c,Intent i){
  String op=i.getAction();
  int id=i.getIntExtra("id",0);
  SharedPreferences p=prefs(c);
  if(id!=0){
   if("ring".equals(op)){
    long due=p.getLong("due"+id,0);
    if(due==0)return;
    if(id==1)p.edit().remove("left").remove("end").remove("due1").apply();
    else arm(c,id,days(c,id)!=0);
    alert(c,id);
   }else{
    notes(c).cancel(id);
    p.edit().putLong("dismissEvent",SystemClock.elapsedRealtimeNanos()).apply();
    if("snooze".equals(op)){
     p.edit().putBoolean("snooze"+id,true).apply();
     schedule(c,id,System.currentTimeMillis()+300000);
    }
   }
   return;
  }
  boolean boot=Intent.ACTION_BOOT_COMPLETED.equals(op);
  if(boot)p.edit().remove("since").apply();
  for(String key:alarms(c)){
   int a=Integer.parseInt(key)+10;
   long due=p.getLong("due"+a,0);
   if(due>0){
    boolean zone=Intent.ACTION_TIMEZONE_CHANGED.equals(op);
    boolean snoozed=p.getBoolean("snooze"+a,false);
    ZonedDateTime now=ZonedDateTime.now();
    long late=now.toInstant().toEpochMilli()-due;
    long restored=Repeat.restore(a-10,days(c,a),due,snoozed,zone,now);
    if(snoozed&&late>=0)p.edit().remove("snooze"+a).apply();
    schedule(c,a,restored);
    if(late>=0&&late<300000&&(!zone||snoozed))alert(c,a);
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
