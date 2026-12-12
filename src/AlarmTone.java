package app.pulseclock.android;

import android.app.NotificationChannel;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.provider.MediaStore;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

final class AlarmTone {
 static Uri system(){return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);}
 static String key(int minute){return "tone"+(minute+10);}
 static String stored(Context c,int minute){
  return Signal.prefs(c).getString(key(minute),null);
 }
 static Uri readable(Context c,String value){
  if(value==null)return null;
  Uri uri=Uri.parse(value);
  if(!"content".equals(uri.getScheme())||!MediaStore.AUTHORITY.equals(uri.getAuthority()))return null;
  try(AssetFileDescriptor fd=c.getContentResolver().openAssetFileDescriptor(uri,"r")){
   return fd==null?null:uri;
  }catch(Exception unavailable){return null;}
 }
 // Android fixes a channel's sound at creation. Share one per chosen URI.
 static String channel(Context c,int id){
  if(id==1)return Signal.CHANNEL;
  Uri sound=readable(c,stored(c,id-10));
  if(sound==null)return Signal.CHANNEL;
  String name="tone-"+UUID.nameUUIDFromBytes(sound.toString().getBytes(StandardCharsets.UTF_8));
  try{
   NotificationChannel ch=new NotificationChannel(name,"Alarm • "+title(c,sound),4);
   ch.enableVibration(true);
   ch.setSound(sound,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
   Signal.notes(c).createNotificationChannel(ch);
   return name;
  }catch(RuntimeException unavailable){return Signal.CHANNEL;}
 }
 static String title(Context c,Uri uri){
  try{
   android.media.Ringtone tone=RingtoneManager.getRingtone(c,uri);
   if(tone!=null)return tone.getTitle(c);
  }catch(RuntimeException ignored){}
  return "Selected tone";
 }
}
