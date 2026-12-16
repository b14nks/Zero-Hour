package app.zerohour.android;

import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;

/** Optional, one-way preset updates. Android enforces the sender permission. */
public final class KrnlThemeReceiver extends BroadcastReceiver {
 static final String ACTION="app.krnl.home.THEME_V1";
 static final String PERMISSION="app.krnl.home.permission.SHARE_THEME";
 static final String FOLLOW="followKrnl";
 static final String PRESET="krnlPreset";

 static void configure(Context c,SharedPreferences.Editor edit,boolean follow){
  setEnabled(c,KrnlThemeReceiver.class,follow);
  edit.putBoolean(FOLLOW,follow);
  if(!follow)edit.remove(PRESET);
 }

 static void setEnabled(Context c,Class<? extends BroadcastReceiver> receiver,boolean follow){
  PackageManager pm=c.getPackageManager();
  ComponentName target=new ComponentName(c,receiver);
  int state=follow?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:
      PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
  if(pm.getComponentEnabledSetting(target)!=state)
   pm.setComponentEnabledSetting(target,state,PackageManager.DONT_KILL_APP);
 }

 // Reject a missing permission or a similarly named permission owned by another app.
 static boolean verifiedPermission(PackageManager pm){
  try{
   PermissionInfo info=pm.getPermissionInfo(PERMISSION,0);
   return "app.krnl.home".equals(info.packageName)
       &&info.protectionLevel==PermissionInfo.PROTECTION_SIGNATURE;
  }catch(PackageManager.NameNotFoundException|SecurityException unavailable){return false;}
 }

 @Override public void onReceive(Context c,Intent intent){
  if(intent==null||!ACTION.equals(intent.getAction())
      ||!new ComponentName(c,KrnlThemeReceiver.class).equals(intent.getComponent()))return;
  SharedPreferences p=Signal.prefs(c);
  if(!p.getBoolean(FOLLOW,false)||!verifiedPermission(c.getPackageManager()))return;
  String name;
  try{name=intent.getStringExtra("theme");}
  catch(RuntimeException invalid){return;}
  for(Palette preset:Palette.values()){
   if(!preset.label.equals(name))continue;
   if(preset.name().equals(p.getString(PRESET,null)))return;
   Palette old=Palette.current(c);
   p.edit().putString(PRESET,preset.name()).apply();
   if(old!=preset){
    ClockWidget.refresh(c);
    AlarmWidget.refresh(c);
   }
   return;
  }
 }
}
