package app.zerohour.android;

import android.content.*;
import android.content.pm.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public class KrnlThemeTest {
 Context c;
 SharedPreferences prefs;
 ComponentName receiver;
 PackageManager pm;
 @Before public void setup(){
  c=RuntimeEnvironment.getApplication();
  pm=c.getPackageManager();
  receiver=new ComponentName(c,KrnlThemeReceiver.class);
  prefs=Signal.prefs(c);
  prefs.edit().clear().putString("theme","PAPER").putString("landscape","CITY")
    .putLong("due430",123456L).putInt("days430",31).commit();
 }
 void permission(String owner,int protection){
  PermissionInfo info=new PermissionInfo();
  info.name="app.krnl.home.permission.SHARE_THEME";
  info.packageName=owner;info.protectionLevel=protection;
  Shadows.shadowOf(pm).addPermissionInfo(info);
 }
 void follow(boolean enabled){
  SharedPreferences.Editor edit=prefs.edit();
  KrnlThemeReceiver.configure(c,edit,enabled);edit.apply();
 }
 void receive(String label){
  new KrnlThemeReceiver().onReceive(c,new Intent("app.krnl.home.THEME_V1")
     .setComponent(receiver).putExtra("theme",label));
 }
 @Test public void disabledAndUntrusted()throws Exception{
  ActivityInfo info=pm.getReceiverInfo(receiver,PackageManager.MATCH_DISABLED_COMPONENTS);
  assertTrue(info.exported);assertFalse(info.enabled);
  assertEquals("app.krnl.home.permission.SHARE_THEME",info.permission);
  receive("Amber");assertEquals(Palette.PAPER,Palette.current(c));
  follow(true);
  assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED,pm.getComponentEnabledSetting(receiver));
  receive("Amber");assertEquals(Palette.PAPER,Palette.current(c));
  permission("other.package",PermissionInfo.PROTECTION_SIGNATURE);
  receive("Amber");assertEquals(Palette.PAPER,Palette.current(c));
  permission("app.krnl.home",PermissionInfo.PROTECTION_NORMAL);
  receive("Amber");assertEquals(Palette.PAPER,Palette.current(c));
 }
 @Test public void presetOnly(){
  permission("app.krnl.home",PermissionInfo.PROTECTION_SIGNATURE);
  follow(true);
  for(Palette choice:Palette.values()){
   receive(choice.label);
   assertEquals(choice,Palette.current(c));
  }
  for(String label:new String[]{null,"Unknown","Paper|#ffffff","EVA_MONO","amber",""})receive(label);
  new KrnlThemeReceiver().onReceive(c,new Intent("other").setComponent(receiver).putExtra("theme","Amber"));
  assertEquals(Palette.EVA_MONO,Palette.current(c));
  assertEquals("PAPER",prefs.getString("theme",""));
  assertEquals(Landscape.CITY,Landscape.current(c));
  assertEquals(123456L,prefs.getLong("due430",0));assertEquals(31,prefs.getInt("days430",0));
  follow(false);receive("Amber");
  assertEquals(Palette.PAPER,Palette.current(c));
  assertFalse(prefs.contains(KrnlThemeReceiver.PRESET));
  assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,pm.getComponentEnabledSetting(receiver));
 }
 @Test public void applyAndCancel(){
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  for(int i=0;i<2;i++){
   ((LinearLayout)h.indicator.getParent()).getChildAt(2).performClick();
   DisplayPanel panel=h.settings;
   panel.follow.performClick();
   assertFalse(prefs.getBoolean(KrnlThemeReceiver.FOLLOW,false));
   LinearLayout root=(LinearLayout)((android.view.ViewGroup)panel.findViewById(android.R.id.content)).getChildAt(0);
   ((LinearLayout)root.getChildAt(2)).getChildAt(i).performClick();
   assertEquals(i==1,prefs.getBoolean(KrnlThemeReceiver.FOLLOW,false));
  }
 }
}
