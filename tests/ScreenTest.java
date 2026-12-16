package app.zerohour.android;

import android.graphics.Insets;
import android.view.*;
import android.widget.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public class ScreenTest {
 @Test public void safeArea(){
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  View root=((ViewGroup)h.findViewById(android.R.id.content)).getChildAt(0);
  WindowInsets.Builder b=new WindowInsets.Builder()
   .setInsets(WindowInsets.Type.systemBars(),Insets.of(0,25,0,48))
   .setInsets(WindowInsets.Type.displayCutout(),Insets.of(42,0,0,0))
   .setInsets(WindowInsets.Type.ime(),Insets.of(0,0,0,175));
  root.dispatchApplyWindowInsets(b.build());
  assertEquals(42,root.getPaddingLeft());assertEquals(25,root.getPaddingTop());
  assertEquals(175,root.getPaddingBottom());
  root.dispatchApplyWindowInsets(b.setInsets(WindowInsets.Type.ime(),Insets.NONE).build());
  assertEquals(48,root.getPaddingBottom());
  assertTrue(Screen.darkIcons(Aero.Sky.TOP));assertTrue(Screen.darkIcons(Aero.Sky.BOTTOM));
  assertFalse(Screen.darkIcons(Palette.MONOCHROME.bg));assertTrue(Screen.darkIcons(Palette.PAPER.bg));
 }
 @Test public void alarmFormat(){
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  for(String mode:new String[]{"12","24"}){
   android.provider.Settings.System.putString(h.getContentResolver(),android.provider.Settings.System.TIME_12_24,mode);
   h.editor=new AlarmEditor(h,23*60+59,true,null);
   assertEquals("24".equals(mode),h.editor.picker.is24HourView());
   assertEquals(23,h.editor.picker.getHour());
   h.editor.picker.setMinute(43);
   h.editor.actions.getChildAt(1).performClick();
   assertEquals(23*60+43,h.editor.minute);
   h.editor.dialog.cancel();
  }
 }
 @Test public void compactRing(){
  RuntimeEnvironment.setQualifiers("w640dp-h320dp-land-mdpi");
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  Signal.alert(h,430);
  Ring ring=Robolectric.buildActivity(Ring.class,Signal.screen(h,430)).setup().get();
  ScrollView sc=(ScrollView)((ViewGroup)ring.findViewById(android.R.id.content)).getChildAt(0);
  sc.dispatchApplyWindowInsets(new WindowInsets.Builder().setInsets(WindowInsets.Type.systemBars(),Insets.of(0,24,0,48)).build());
  int exact=View.MeasureSpec.EXACTLY;
  sc.measure(View.MeasureSpec.makeMeasureSpec(640,exact),View.MeasureSpec.makeMeasureSpec(320,exact));
  sc.layout(0,0,640,320);
  ViewGroup panel=(ViewGroup)sc.getChildAt(0);
  assertTrue(panel.getChildAt(2).isClickable());
  assertTrue(panel.getChildAt(4).isClickable());
  assertTrue(panel.getTop()+panel.getChildAt(4).getBottom()<=272);
 }
 @Test public void timerDraft(){
  RuntimeEnvironment.setQualifiers("w320dp-h640dp-port-mdpi");
  RuntimeEnvironment.setFontScale(1.6f);
  Signal.prefs(RuntimeEnvironment.getApplication()).edit().putString("theme","AERO").apply();
  org.robolectric.android.controller.ActivityController<Main> c=Robolectric.buildActivity(Main.class).setup();
  Main h=c.get();
  h.nav.getChildAt(3).performClick();h.scope.performClick();
  DurationDialog d=h.durationDialog;
  d.fields[0].setValue(2);d.fields[1].setValue(37);d.fields[2].setValue(58);
  RuntimeEnvironment.setQualifiers("w640dp-h320dp-land-mdpi");c.recreate();
  h=c.get();d=h.durationDialog;
  assertEquals(9478,d.seconds());
  d.onBackPressed();assertFalse(d.isShowing());
  assertFalse(h.p.contains("duration"));
  h.chooseDuration();d=h.durationDialog;d.fields[2].setValue(19);
  LinearLayout panel=(LinearLayout)((ViewGroup)d.findViewById(android.R.id.content)).getChildAt(0);
  ((ViewGroup)panel.getChildAt(2)).getChildAt(1).performClick();
  assertEquals(319000,h.p.getLong("duration",0));
 }
}
