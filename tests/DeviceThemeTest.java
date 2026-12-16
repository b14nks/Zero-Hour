package app.zerohour.android;

import android.content.*;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public class DeviceThemeTest {
 private View find(View v,String title){
  if(v instanceof TextView&&((TextView)v).getText().toString().startsWith(title))return v;
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++){
    View result=find(g.getChildAt(i),title);
    if(result!=null)return result;
   }
  }
  return null;
 }
 @Test public void defaultsAndOverrides(){
  Context c=RuntimeEnvironment.getApplication();
  SharedPreferences p=Signal.prefs(c);
  p.edit().clear().commit();
  RuntimeEnvironment.setQualifiers("+notnight");
  assertEquals(Palette.PAPER,Palette.current(c));
  RuntimeEnvironment.setQualifiers("+night");
  assertEquals(Palette.MONOCHROME,Palette.current(c));
  p.edit().putString("theme","EVA").commit();
  assertEquals(Palette.EVA,Palette.current(c));
  p.edit().putBoolean(KrnlThemeReceiver.FOLLOW,true).putString(KrnlThemeReceiver.PRESET,"AERO").commit();
  assertEquals(Palette.AERO,Palette.current(c));
  assertEquals(Palette.EVA,Palette.local(c));
 }
 @Test public void chooseAndApply(){
  Signal.prefs(RuntimeEnvironment.getApplication()).edit().clear().putString("theme","EVA").commit();
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  DisplayPanel panel=new DisplayPanel(h);
  panel.themeButton.performClick();
  find(panel.gallery.getWindow().getDecorView(),"Follow device").performClick();
  assertTrue(panel.deviceTheme);
  assertEquals(Palette.device(h),panel.chosen);
  assertTrue(h.p.contains("theme"));
  find(panel.getWindow().getDecorView(),"APPLY").performClick();
  assertFalse(h.p.contains("theme"));
 }
}
