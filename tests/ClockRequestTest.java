package app.zerohour.android;

import android.app.Application;
import android.content.*;
import android.content.pm.*;
import android.os.SystemClock;
import android.provider.AlarmClock;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static app.zerohour.android.Signal.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public class ClockRequestTest {
 Application app;
 SharedPreferences p;
 @Before public void setup(){
  app=RuntimeEnvironment.getApplication();
  p=prefs(app);
  p.edit().clear().commit();
  Shadows.shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS");
  Shadows.shadowOf(manager(app)).setCanScheduleExactAlarms(true);
 }
 Intent alarm(int h,int m){
  return new Intent(AlarmClock.ACTION_SET_ALARM).setPackage(app.getPackageName())
    .putExtra(AlarmClock.EXTRA_HOUR,h).putExtra(AlarmClock.EXTRA_MINUTES,m);
 }
 Intent timer(int s){
  return new Intent(AlarmClock.ACTION_SET_TIMER).setPackage(app.getPackageName()).putExtra(AlarmClock.EXTRA_LENGTH,s);
 }
 void send(Intent i,boolean timer){
  ResolveInfo info=app.getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);
  assertNotNull(info);
  assertEquals(ClockRequest.class.getName(),info.activityInfo.name);
  assertTrue(info.activityInfo.exported);
  assertEquals("com.android.alarm.permission.SET_ALARM",info.activityInfo.permission);
  ClockRequest activity=Robolectric.buildActivity(ClockRequest.class,i).create().get();
  Intent next=Shadows.shadowOf(activity).getNextStartedActivity();
  assertEquals(Main.class.getName(),next.getComponent().getClassName());
  assertEquals(timer?"timers":"alarms",next.getAction());
  assertTrue(activity.isFinishing());
 }
 @Test public void alarmAndDuplicate(){
  send(alarm(7,30),false);
  assertTrue(alarms(app).contains("0450"));
  long due=p.getLong("due460",0);
  assertTrue(due>System.currentTimeMillis());
  assertEquals(460,nearestAlarm(p));
  assertEquals(due,manager(app).getNextAlarmClock().getTriggerTime());
  send(alarm(7,30),false);assertEquals(1,alarms(app).size());assertEquals(due,p.getLong("due460",0));
 }
 @Test public void timerAndConflict(){
  long start=SystemClock.elapsedRealtime();
  send(timer(900),true);
  long due=p.getLong("due1",0);
  assertEquals(900000L,p.getLong("duration",0));
  assertTrue(due>=start+900000L&&due<=SystemClock.elapsedRealtime()+900000L);
  assertTrue(p.getLong("end",0)>System.currentTimeMillis());
  send(timer(3),true);assertEquals(due,p.getLong("due1",0));
  schedule(app,1,0);p.edit().putLong("left",12345).apply();
  send(timer(5),true);assertEquals(12345,p.getLong("left",0));assertEquals(0,p.getLong("due1",0));
 }
 @Test public void existingAlarmIsPreserved(){
  p.edit().putInt("days460",31).putString("tone460","chosen").apply();
  send(alarm(7,30),false);
  assertEquals(31,days(app,460));assertEquals("chosen",p.getString("tone460",""));assertEquals(0,p.getLong("due460",0));
  p.edit().putInt("days460",0).putBoolean("snooze460",true).apply();
  send(alarm(7,30),false);assertTrue(p.getBoolean("snooze460",false));
 }
 @Test public void invalidAndDenied(){
  send(alarm(24,0),false);send(alarm(7,60),false);send(timer(0),true);send(timer(86401),true);
  send(alarm(8,0).putExtra(AlarmClock.EXTRA_DAYS,new int[]{1}),false);
  Shadows.shadowOf(manager(app)).setCanScheduleExactAlarms(false);
  send(alarm(7,30),false);send(timer(900),true);
  assertTrue(alarms(app).isEmpty());assertFalse(p.contains("due1"));
 }
 @Test public void notificationDeniedAndRecreation(){
  Shadows.shadowOf(app).denyPermissions("android.permission.POST_NOTIFICATIONS");
  ClockRequest target=Robolectric.buildActivity(ClockRequest.class,timer(120)).create().get();
  assertFalse(p.contains("due1"));
  target.onRequestPermissionsResult(1,new String[]{"android.permission.POST_NOTIFICATIONS"},new int[]{-1});
  assertFalse(p.contains("due1"));
  Shadows.shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS");
  Robolectric.buildActivity(ClockRequest.class,timer(120)).create(new android.os.Bundle());
  assertFalse(p.contains("due1"));
 }
 @Test public void mainDoesNotSchedule(){
  Main main=Robolectric.buildActivity(Main.class,timer(900)).setup().get();
  assertFalse(p.contains("due1"));assertEquals(0,main.tab);
  main.onNewIntent(new Intent("timers"));assertEquals(3,main.tab);
  main.onNewIntent(new Intent("alarms"));assertEquals(1,main.tab);
 }
}
