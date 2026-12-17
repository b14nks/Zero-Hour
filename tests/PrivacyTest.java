package app.zerohour.android;

import android.app.Notification;
import android.content.SharedPreferences;
import android.view.ViewGroup;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public class PrivacyTest {
 @Test public void migration(){
  SharedPreferences p=Signal.prefs(RuntimeEnvironment.getApplication());
  p.edit().putFloat("sunLat",40.78f).putFloat("sunLon",-74.07f)
   .putBoolean("dynamic",false).putLong("due430",123456L).apply();
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  assertEquals(40.8f,p.getFloat("sunLat",0),0);
  assertEquals(-74.1f,p.getFloat("sunLon",0),0);
  Landscape.reduceSavedPrecision(h);
  assertEquals(40.8,Landscape.savedSun(h).lat,0);
  assertFalse(p.getBoolean("dynamic",true));
  assertEquals(123456L,p.getLong("due430",0));
 }
 Notification ring(Main h,int id){
  Signal.alert(h,id);
  return Shadows.shadowOf(Signal.notes(h)).getNotification(id);
 }
 void toggle(Main h,boolean apply){
  ((ViewGroup)h.indicator.getParent()).getChildAt(2).performClick();
  DisplayPanel d=h.settings;
  d.hideTimes.performClick();
  ViewGroup root=(ViewGroup)((ViewGroup)d.findViewById(android.R.id.content)).getChildAt(0);
  ((ViewGroup)root.getChildAt(2)).getChildAt(apply?1:0).performClick();
 }
 @Test public void notifications(){
  Main h=Robolectric.buildActivity(Main.class).setup().get();
  assertNull(Landscape.savedSun(h));
  toggle(h,false);
  assertEquals("07:00",ring(h,430).extras.getString(Notification.EXTRA_TEXT));
  toggle(h,true);
  assertTrue(h.p.getBoolean(Signal.HIDE_TIMES,false));
  Notification n=ring(h,430);
  assertEquals(Notification.VISIBILITY_PRIVATE,n.visibility);
  assertEquals("Alarm ringing",n.extras.getString(Notification.EXTRA_TEXT));
  assertFalse(n.extras.getBoolean(Notification.EXTRA_SHOW_WHEN));
  assertEquals(2,n.actions.length);
  assertEquals("Time is up",ring(h,1).extras.getString(Notification.EXTRA_TEXT));
  toggle(h,true);
  assertEquals("07:00",ring(h,430).extras.getString(Notification.EXTRA_TEXT));
 }
}
