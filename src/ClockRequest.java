package app.zerohour.android;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.AlarmClock;
import android.widget.Toast;
import java.util.*;
import static app.zerohour.android.Signal.*;

// Only this permission-protected entry point accepts scheduling requests.
// Main remains an ordinary, unprivileged launcher activity.
public final class ClockRequest extends Activity {
 private boolean timer;
 private int value;
 private boolean waiting;

 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  try{
   Intent i=getIntent();
   if((i.getFlags()&Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)!=0||
      (state!=null&&!state.getBoolean("waiting"))){finish();return;}
   timer=AlarmClock.ACTION_SET_TIMER.equals(i.getAction());
   if(timer){
    value=i.getIntExtra(AlarmClock.EXTRA_LENGTH,-1);
    if(value<1||value>86400){result("Choose a timer between 1 second and 24 hours");return;}
   }else if(AlarmClock.ACTION_SET_ALARM.equals(i.getAction())){
    int h=i.getIntExtra(AlarmClock.EXTRA_HOUR,-1),m=i.getIntExtra(AlarmClock.EXTRA_MINUTES,0);
    if(h<0||h>23||m<0||m>59||i.hasExtra(AlarmClock.EXTRA_DAYS)){
     result("Choose a time and repeat days in ZeroHour");return;
    }
    value=h*60+m;
   }else{finish();return;}
   if(state!=null){waiting=true;return;}
   channel(this);
   if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
    waiting=true;
    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
    return;
   }
   execute();
  }catch(RuntimeException e){result("Clock request unavailable");}
 }

 @Override protected void onSaveInstanceState(Bundle state){
  super.onSaveInstanceState(state);state.putBoolean("waiting",waiting);
 }
 @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
  super.onRequestPermissionsResult(code,permissions,results);
  if(code!=1||!waiting)return;
  waiting=false;
  if(results.length==0||results[0]!=0){result("Nothing scheduled. Enable ZeroHour notifications and retry.");return;}
  execute();
 }
 private void execute(){
  try{
   if(!notes(this).areNotificationsEnabled()||notes(this).getNotificationChannel(CHANNEL).getImportance()==0){
    result("Nothing scheduled. Enable alarms and timer notifications in ZeroHour.");return;
   }
   if(Build.VERSION.SDK_INT>=31&&!manager(this).canScheduleExactAlarms()){
    result("Nothing scheduled. Allow alarms and reminders for ZeroHour and retry.");return;
   }
   SharedPreferences p=prefs(this);
   if(timer){
    if(p.getLong("due1",0)!=0||p.contains("left")||ringing(this,1)){
     result("Existing timer kept. Reset it before starting another.");return;
    }
    startTimer(this,value*1000L,true);
    result("Timer started");
   }else{
    int id=value+10;
    if(days(this,id)!=0||p.getBoolean("snooze"+id,false)||ringing(this,id)){
     result("Existing alarm kept. Choose a different time.");return;
    }
    if(p.getLong("due"+id,0)!=0){result("Alarm already set");return;}
    Set<String> keys=alarms(this);
    keys.add(String.format(Locale.US,"%04d",value));
    arm(this,id,true);
    p.edit().putStringSet("alarms",keys).apply();
    AlarmWidget.refresh(this);
    result(String.format(Locale.US,"Alarm set for %02d:%02d",value/60,value%60));
   }
  }catch(RuntimeException e){result("Unable to schedule. Check ZeroHour permissions.");}
 }
 private void result(String message){
  Toast.makeText(this,message,Toast.LENGTH_LONG).show();
  startActivity(new Intent(this,Main.class).setAction(timer?"timers":"alarms"));
  finish();
 }
}
