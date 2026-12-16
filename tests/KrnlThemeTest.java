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
  Palette beforeInvalid=Palette.current(c);
  for(String label:new String[]{null,"Unknown","Paper|#ffffff","EVA_MONO","amber",""})receive(label);
  new KrnlThemeReceiver().onReceive(c,new Intent("other").setComponent(receiver).putExtra("theme","Amber"));
  assertEquals(beforeInvalid,Palette.current(c));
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
 void landscape(String id){
  new KrnlLandscapeReceiver().onReceive(c,new Intent("app.krnl.home.LANDSCAPE_V1")
     .setComponent(new ComponentName(c,KrnlLandscapeReceiver.class)).putExtra("scene",id));
 }
 void followLandscape(boolean on){
  SharedPreferences.Editor e=prefs.edit();
  KrnlLandscapeReceiver.configure(c,e,on);e.apply();
 }
 @Test public void scenesAreIndependent()throws Exception{
  ComponentName target=new ComponentName(c,KrnlLandscapeReceiver.class);
  ActivityInfo info=pm.getReceiverInfo(target,PackageManager.MATCH_DISABLED_COMPONENTS);
  assertTrue(info.exported);assertFalse(info.enabled);
  assertEquals(KrnlThemeReceiver.PERMISSION,info.permission);
  permission("app.krnl.home",PermissionInfo.PROTECTION_SIGNATURE);
  follow(true);receive("Amber");landscape("WAVES");
  assertEquals(Landscape.CITY,Landscape.current(c));
  followLandscape(true);
  assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED,pm.getComponentEnabledSetting(target));
  prefs.edit().putBoolean("dynamic",false).putFloat("sunLat",42).apply();
  for(Landscape l:Landscape.values()){
   landscape(l.name());assertEquals(l,Landscape.current(c));
  }
  for(String invalid:new String[]{null,"city","", "CITY|#ffffff","Unknown"})landscape(invalid);
  new KrnlLandscapeReceiver().onReceive(c,new Intent("app.krnl.home.THEME_V1")
    .setComponent(target).putExtra("scene","NONE"));
  assertEquals(Landscape.CASTLE,Landscape.current(c));
  assertEquals(Landscape.CITY,Landscape.local(c));
  assertEquals(Palette.AMBER,Palette.current(c));
  assertFalse(prefs.getBoolean("dynamic",true));assertEquals(42,prefs.getFloat("sunLat",0),0);
  assertEquals(123456L,prefs.getLong("due430",0));
  follow(false);landscape("NONE");
  assertEquals(Landscape.NONE,Landscape.current(c));
  assertEquals(Palette.PAPER,Palette.current(c));
  followLandscape(false);landscape("FOREST");
  assertEquals(Landscape.CITY,Landscape.current(c));
  assertFalse(prefs.contains(KrnlLandscapeReceiver.SCENE));
  assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,pm.getComponentEnabledSetting(target));
 }
 @Test public void scenePermission(){
  followLandscape(true);
  permission("wrong",PermissionInfo.PROTECTION_SIGNATURE);landscape("TORII");
  assertEquals(Landscape.CITY,Landscape.current(c));
  permission("app.krnl.home",PermissionInfo.PROTECTION_NORMAL);landscape("DUNES");
  assertEquals(Landscape.CITY,Landscape.current(c));
 }
 @Test public void scenePickerAndRestore(){
  permission("app.krnl.home",PermissionInfo.PROTECTION_SIGNATURE);
  follow(true);receive("Amber");
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  for(int pass=0;pass<4;pass++){
   ((LinearLayout)h.indicator.getParent()).getChildAt(2).performClick();
   DisplayPanel panel=h.settings;
   if(pass<2)panel.followScene.performClick();
   else{
    assertTrue(panel.followScene.isChecked());
    assertEquals(Landscape.WAVES,panel.scene);
    panel.sceneButton.performClick();
    LinearLayout page=(LinearLayout)((android.view.ViewGroup)panel.gallery.findViewById(android.R.id.content)).getChildAt(0);
    LinearLayout options=(LinearLayout)((ScrollView)page.getChildAt(1)).getChildAt(0);
    options.getChildAt(Landscape.FOREST.ordinal()*2).performClick();
    assertFalse(panel.followScene.isChecked());
    assertTrue(panel.follow.isChecked());
   }
   LinearLayout root=(LinearLayout)((android.view.ViewGroup)panel.findViewById(android.R.id.content)).getChildAt(0);
   ((LinearLayout)root.getChildAt(2)).getChildAt(pass%2).performClick();
   landscape("WAVES");
   assertEquals(pass==0?Landscape.CITY:pass==3?Landscape.FOREST:Landscape.WAVES,Landscape.current(c));
   assertEquals(Palette.AMBER,Palette.current(c));
  }
  assertEquals(Landscape.FOREST,h.displayedScene);
 }

 @Test public void aeroSync(){
  permission("app.krnl.home",PermissionInfo.PROTECTION_SIGNATURE);
  follow(true);
  receive("Frutiger Aero");
  assertEquals(Palette.AERO,Palette.current(c));
  assertEquals(Landscape.CITY,Landscape.current(c));
  followLandscape(true);landscape("MOUNTAINS");
  assertEquals(Landscape.MOUNTAINS,Landscape.current(c));
  assertEquals(Palette.AERO,Palette.current(c));
  follow(false);
  assertEquals(Palette.PAPER,Palette.current(c));
  assertEquals(Landscape.MOUNTAINS,Landscape.current(c));
  followLandscape(false);
  assertEquals(Landscape.CITY,Landscape.current(c));
  assertEquals(123456L,prefs.getLong("due430",0));
 }

}
