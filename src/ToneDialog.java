package app.zerohour.android;

import android.app.Dialog;
import android.database.Cursor;
import android.content.ContentUris;
import android.provider.MediaStore.Audio.Media;
import android.graphics.Typeface;
import android.media.*;
import android.net.Uri;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.util.*;

final class ToneDialog extends Dialog {
 final Palette colors;
 final AlarmEditor owner;
 final Main h;
 final RadioGroup choices;
 final TextView preview;
 final Runnable timeout=this::stopPreview;
 final Map<String,RadioButton> rows=new LinkedHashMap<>();
 String selection;
 Ringtone playing;

 ToneDialog(AlarmEditor editor,String pending){
  super(editor.host,editor.host.colors.dialog);colors=editor.host.colors;
  owner=editor;h=editor.host;selection=pending;
  LinearLayout panel=h.column();
  panel.setPadding(h.dp(16),h.dp(12),h.dp(16),h.dp(12));panel.setBackgroundColor(colors.bg);
  TextView title=h.label("ALARM   /   SOUND",22,colors.accent);
  if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);
  h.fill(panel,title,42);
  View rule=new View(h);rule.setBackgroundColor(colors.accent);h.fill(panel,rule,2);
  preview=h.button("▶  PREVIEW",false,this::togglePreview);
  preview.setTextColor(colors.secondary);h.fill(panel,preview,50);
  ScrollView scroll=new ScrollView(h);
  choices=new RadioGroup(getContext());
  choices.setOrientation(LinearLayout.VERTICAL);
  scroll.addView(choices);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
  addTone(null,"Default alarm");
  if(pending!=null){
   Uri saved=AlarmTone.readable(h,pending);
   if(saved==null)selection=null;
   else addTone(pending,AlarmTone.title(h,saved));
  }
  select(selection);
  LinearLayout actions=h.row();
  editor.action(actions,"Cancel",false,this::cancel);
  editor.action(actions,"More…",false,()->{stopPreview();owner.pick();});
  editor.action(actions,"Apply",true,this::apply);
  h.fill(panel,actions,52);
  setContentView(panel);
  setOnDismissListener(d->{if(owner.sounds==this)owner.sounds=null;});
  show();
  getWindow().setLayout(h.dp(Math.min(420,h.width()-16)),ViewGroup.LayoutParams.WRAP_CONTENT);
  new Thread(this::load,"ZeroHour-tones").start();
 }
 void load(){
  Map<String,String> tones=new LinkedHashMap<>();
  for(Uri source:new Uri[]{Media.INTERNAL_CONTENT_URI,Media.EXTERNAL_CONTENT_URI}){
   try(Cursor cursor=h.getContentResolver().query(source,new String[]{Media._ID,Media.TITLE},
       Media.IS_ALARM+"=1",null,Media.TITLE+" ASC")){
    while(cursor!=null&&cursor.moveToNext()){
     Uri uri=ContentUris.withAppendedId(source,cursor.getLong(0));
     tones.put(uri.toString(),cursor.getString(1));
    }
   }catch(RuntimeException ignored){
    // Other volumes and the system picker can still provide tones.
   }
  }
  h.runOnUiThread(()->{
   if(!isShowing())return;
   for(Map.Entry<String,String> entry:tones.entrySet())addTone(entry.getKey(),entry.getValue());
  });
 }
 void addTone(String uri,String label){
  if(rows.containsKey(uri))return;
  RadioButton row=new RadioButton(getContext());
  row.setId(View.generateViewId());row.setTypeface(Typeface.MONOSPACE);
  row.setText(label==null?"Alarm tone":label);row.setTextColor(colors.fg);
  row.setMinHeight(h.dp(52));row.setPadding(h.dp(8),h.dp(6),h.dp(4),h.dp(6));
  row.setOnClickListener(v->select(uri));
  rows.put(uri,row);choices.addView(row,-1,-2);
 }
 void select(String uri){
  stopPreview();selection=uri;
  RadioButton selected=rows.get(uri);
  choices.check(selected.getId());
  for(RadioButton r:rows.values()){
   r.setTextColor(r==selected?colors.secondary:colors.fg);
   r.jumpDrawablesToCurrentState();
  }
 }
 void picked(Uri uri){
  String value=RingtoneManager.isDefault(uri)?null:uri.toString();
  if(value!=null){
   if(AlarmTone.readable(h,value)==null){owner.message("Sound unavailable. Choose another tone.");return;}
   addTone(value,AlarmTone.title(h,uri));
  }
  select(value);
  RadioButton row=rows.get(value);
  row.post(()->row.requestRectangleOnScreen(new android.graphics.Rect(0,0,row.getWidth(),row.getHeight())));
 }
 void apply(){
  if(selection!=null&&AlarmTone.readable(h,selection)==null){
   owner.message("Sound unavailable. Choose another tone.");return;
  }
  owner.sound=selection;owner.updateTone();dismiss();
 }
 void togglePreview(){
  if(playing!=null){stopPreview();return;}
  Uri uri=selection==null?AlarmTone.system():AlarmTone.readable(h,selection);
  try{
   playing=uri==null?null:RingtoneManager.getRingtone(h,uri);
   if(playing!=null){
    playing.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
    playing.play();preview.setText("■  STOP");h.handler.postDelayed(timeout,5000);return;
   }
  }catch(RuntimeException ignored){}
  stopPreview();owner.message("Preview unavailable");
 }
 void stopPreview(){
  h.handler.removeCallbacks(timeout);
  if(playing!=null){
   try{playing.stop();}catch(RuntimeException ignored){}
   playing=null;
  }
  preview.setText("▶  PREVIEW");
 }
 @Override protected void onStop(){stopPreview();super.onStop();}
}
