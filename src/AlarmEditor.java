package app.zerohour.android;

import android.app.Dialog;
import android.content.*;
import android.graphics.Typeface;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

final class AlarmEditor {
 final Palette colors;
 static final int PICK=17;
 final Main host;
 final Dialog dialog;
 final LinearLayout panel,content,actions;
 final boolean choosingTime;
 int minute,mask;
 String sound;
 TextView tone;
 ToneDialog sounds;
 TimePicker picker;

 AlarmEditor(Main h,int time,boolean first,Bundle state){
  host=h;minute=time;choosingTime=first;
  colors=h.colors;dialog=new Dialog(h,colors.dialog);
  panel=h.column();content=h.column();actions=h.row();
  panel.setPadding(h.dp(16),h.dp(12),h.dp(16),h.dp(12));
  panel.setBackgroundColor(colors.bg);
  TextView heading=h.label(first?"ALARM   /   SET TIME":"ALARM   /   "+format(time),22,colors.accent);
  if(android.os.Build.VERSION.SDK_INT>=28)heading.setAccessibilityHeading(true);
  h.fill(panel,heading,42);
  View stripe=new View(h);stripe.setBackgroundColor(colors.accent);h.fill(panel,stripe,2);
  ScrollView scroll=new ScrollView(h);scroll.addView(content);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
  h.fill(panel,actions,52);
  action("Cancel",false,dialog::cancel);
  if(first)timePage();
  else{
   mask=state==null?Signal.days(h,time+10):state.getInt("mask");
   sound=state==null?AlarmTone.stored(h,time):state.getString("tone");
   repeatPage();
  }
  dialog.setOnDismissListener(d->{if(h.editor==this)h.editor=null;});
  Screen.popup(h,dialog,panel,420);
  if(!first&&state!=null&&state.getBoolean("soundOpen"))
   sounds=new ToneDialog(this,state.getString("pendingSound"));
 }
 String format(int m){return java.time.LocalTime.of(m/60,m%60).toString();}
 void action(String title,boolean hot,Runnable run){
  action(actions,title,hot,run);
 }
 void action(LinearLayout target,String title,boolean hot,Runnable run){
  Button b=new Button(dialog.getContext());
  b.setText(title);b.setTypeface(colors.font(),Typeface.BOLD);
  b.setAutoSizeTextTypeUniformWithConfiguration(10,16,1,2);b.setMaxLines(1);
  b.setPadding(host.dp(3),0,host.dp(3),0);b.setTextColor(hot?colors.bg:colors.fg);
  b.setBackgroundTintList(null);
  colors.surface(b,hot?colors.accent:colors.panel);b.setOnClickListener(v->run.run());
  if(!hot&&target.getChildCount()==0)Screen.secondary(host,b);
  host.flex(target,b);
 }
 void timePage(){
  picker=(TimePicker)dialog.getLayoutInflater().inflate(R.layout.alarm_time,content,false);
  picker.setIs24HourView(android.text.format.DateFormat.is24HourFormat(host));picker.setHour(minute/60);picker.setMinute(minute%60);
  Screen.wheels(host,picker);
  content.addView(picker);
  picker.setOnTimeChangedListener((v,h,m)->minute=h*60+m);
  action("Next",true,()->{
   picker.clearFocus();
   minute=picker.getHour()*60+picker.getMinute();
   dialog.dismiss();host.repeatDialog(minute);
  });
 }
 void repeatPage(){
  Main h=host;
  tone=h.button("",false,()->sounds=new ToneDialog(this,sound));tone.setTextColor(colors.secondary);
  updateTone();
  h.fill(content,tone,54);
  h.fill(content,h.label("REPEAT WEEKLY",15,colors.accent),38);
  for(int i=0;i<7;i++){
   int bit=1<<i;
   CheckBox day=new CheckBox(dialog.getContext());
   day.setText(Repeat.DAYS[i]);day.setTextColor(colors.fg);day.setTypeface(colors.font());
   day.setChecked((mask&bit)!=0);
   day.setOnCheckedChangeListener((v,on)->mask=on?mask|bit:mask&~bit);
   h.fill(content,day,48);
  }
  h.fill(content,h.label("No days selected = one time",13,colors.muted),34);
  action("Once",false,()->save(0));
  action("Save",true,()->save(mask));
 }
 void updateTone(){
  Uri selected=AlarmTone.readable(host,sound);
  String label=selected==null?"Default alarm":AlarmTone.title(host,selected);
  tone.setText("♪  "+label);tone.setContentDescription("Change alarm sound, "+label);
 }
 void pick(){
  Uri current=AlarmTone.readable(host,sounds.selection);
  Intent i=new Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
   .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE,RingtoneManager.TYPE_ALARM)
   .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE,"Alarm sound")
   .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT,false)
   .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,true)
   .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,AlarmTone.system())
   .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,current==null?AlarmTone.system():current);
  try{host.startActivityForResult(i,PICK);}
  catch(ActivityNotFoundException|SecurityException ex){message("System alarm picker unavailable");}
 }
 void result(Intent data){
  Uri uri=data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
  if(uri!=null&&sounds!=null)sounds.picked(uri);
 }
 void message(String text){Toast.makeText(host,text,Toast.LENGTH_LONG).show();}
 void save(int days){
  if(!host.ready())return;
  host.saveAlarm(minute,days,sound);dialog.dismiss();
 }
 void store(Bundle b){
  if(picker!=null)picker.clearFocus();
  if(sounds!=null&&sounds.isShowing()){
   b.putBoolean("soundOpen",true);b.putString("pendingSound",sounds.selection);
  }
  b.putInt("minute",minute);b.putInt("mask",mask);
  b.putString("tone",sound);b.putBoolean("first",choosingTime);
 }
}
