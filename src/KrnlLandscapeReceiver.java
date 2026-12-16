package app.zerohour.android;

import android.content.*;

/** Independent from theme following. Only the scene ID crosses the app boundary. */
public final class KrnlLandscapeReceiver extends BroadcastReceiver {
 static final String ACTION="app.krnl.home.LANDSCAPE_V1";
 static final String FOLLOW="followKrnlLandscape";
 static final String SCENE="krnlScene";

 static void configure(Context c,SharedPreferences.Editor edit,boolean follow){
  KrnlThemeReceiver.setEnabled(c,KrnlLandscapeReceiver.class,follow);
  edit.putBoolean(FOLLOW,follow);
  if(!follow)edit.remove(SCENE);
 }

 @Override public void onReceive(Context c,Intent intent){
  if(intent==null||!ACTION.equals(intent.getAction())
      ||!new ComponentName(c,KrnlLandscapeReceiver.class).equals(intent.getComponent()))return;
  SharedPreferences p=Signal.prefs(c);
  if(!p.getBoolean(FOLLOW,false)||!KrnlThemeReceiver.verifiedPermission(c.getPackageManager()))return;
  String id;
  try{id=intent.getStringExtra("scene");}
  catch(RuntimeException invalid){return;}
  if(Landscape.fromId(id)!=null&&!id.equals(p.getString(SCENE,null)))
   p.edit().putString(SCENE,id).apply();
 }
}
