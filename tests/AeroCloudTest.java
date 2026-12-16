package app.zerohour.android;

import android.graphics.*;
import android.view.*;
import java.util.TimeZone;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AeroCloudTest {
 Landscape.Banner find(View v){
  if(v instanceof Landscape.Banner)return (Landscape.Banner)v;
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++){
    Landscape.Banner b=find(g.getChildAt(i));
    if(b!=null)return b;
   }
  }
  return null;
 }

 @Test public void clockSky(){
  TimeZone original=TimeZone.getDefault();
  try {
   Signal.prefs(RuntimeEnvironment.getApplication()).edit()
    .putString("theme","AERO").putString("landscape","MOUNTAINS").apply();
   Main h=Robolectric.buildActivity(Main.class).setup().get();
   Landscape.Banner b=find(h.getWindow().getDecorView());
   assertNotNull(b);
   assertEquals(4,b.artist.scale);
   Canvas screen=new Canvas(Bitmap.createBitmap(480,120,Bitmap.Config.ARGB_8888));
   for(int hour:new int[]{12,0}){
    int offset=Math.floorMod(hour-java.time.LocalTime.now(java.time.ZoneOffset.UTC).getHour()+12,24)-12;
    TimeZone.setDefault(TimeZone.getTimeZone(java.time.ZoneOffset.ofHours(offset)));
    b.draw(screen);
    assertEquals(hour,b.lastMinute/60);
    assertEquals(b.lastMinute,b.lastFrame/60);
    Landscape.Artist a=b.artist;
    Bitmap rest=a.render(b.scene,b.lastMinute,0).copy(Bitmap.Config.ARGB_8888,false);
    Bitmap moving=a.render(b.scene,b.lastMinute,14);
    assertFalse(rest.sameAs(moving));
    assertTrue(Bitmap.createBitmap(rest,0,160,960,80).sameAs(Bitmap.createBitmap(moving,0,160,960,80)));
    assertTrue(rest.sameAs(a.render(b.scene,b.lastMinute,29)));
    assertTrue(rest.sameAs(a.render(b.scene,b.lastMinute,30)));
   }
   h.p.edit().putBoolean("reduce",true).apply();
   b.draw(screen);assertEquals(0,b.lastFrame);
   h.p.edit().putBoolean("reduce",false).putBoolean("animate",false).apply();
   b.draw(screen);assertEquals(0,b.lastFrame);
   h.p.edit().putBoolean("animate",true).apply();
   for(boolean live:new boolean[]{true,false}){
    Landscape.Banner still=new Landscape.Banner(h,b.scene,Palette.AERO,!live,live,null);
    still.layout(0,0,480,120);still.draw(screen);assertEquals(0,still.lastFrame);
   }
  }finally{TimeZone.setDefault(original);}
 }

 @Test public void pixelCloudsStillMove(){
  for(Palette theme:new Palette[]{Palette.AERO,Palette.EVA}){
   Landscape.Artist a=new Landscape.Artist(theme);
   Landscape scene=theme==Palette.AERO?Landscape.CITY:Landscape.MOUNTAINS;
   Bitmap start=a.render(scene,720,0).copy(Bitmap.Config.ARGB_8888,false);
   assertFalse(start.sameAs(a.render(scene,720,14)));
   assertTrue(start.sameAs(a.render(scene,720,0)));
  }
 }
}
