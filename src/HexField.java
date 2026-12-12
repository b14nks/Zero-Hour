package app.zerohour.android;

import android.content.*;
import android.graphics.*;
import android.os.SystemClock;
import android.widget.LinearLayout;

final class HexField extends LinearLayout {
 final Palette colors;
 final Paint brush=new Paint(1);
 final Path hex=new Path();
 final int id;
 final SharedPreferences p;
 final boolean motion,breach;
 HexField(Context c,int id,boolean breach){
  super(c);colors=Palette.current(c);this.id=id;this.breach=breach;p=Signal.prefs(c);motion=Console.motion(p);
  setGravity(17);setWillNotDraw(false);
 }
 static void draw(Canvas c,int w,int h,float r,int color,float strength,boolean animate,Paint b,Path hex){
  float period=animate?(SystemClock.elapsedRealtime()%4000)/4000f:0;
  hex.reset();
  for(int i=0;i<6;i++){
   float x=r*(float)Math.cos(i*Math.PI/3),y=r*(float)Math.sin(i*Math.PI/3);
   if(i==0)hex.moveTo(x,y);else hex.lineTo(x,y);
  }
  hex.close();
  for(int col=0;col*1.5*r<w+r;col++){
   float x=col*1.5f*r;
   for(float y=(col%2)*.866f*r;y<h+r;y+=1.732f*r){
    float d=(float)Math.hypot(x-w*.5,y-h*.5)/Math.max(w,h);
    float wave=animate?Math.max(0,1-Math.abs(d-period*.86f)*8):0;
    c.save();c.translate(x,y);
    b.setColor(color);b.setStyle(Paint.Style.STROKE);b.setStrokeWidth(Math.max(1,r*.055f));
    b.setAlpha((int)(24+strength*64+wave*65));c.drawPath(hex,b);
    b.setStyle(Paint.Style.FILL);b.setAlpha((int)(strength*18+wave*38));c.drawPath(hex,b);
    c.restore();
   }
  }
 }
 @Override protected void onDraw(Canvas c){
  long left=p.getLong("due"+id,0)-System.currentTimeMillis();
  boolean snooze=p.getBoolean("snooze"+id,false);
  int color=breach?colors.alert:left<=0?colors.muted:snooze?colors.secondary:colors.accent;
  float strength=breach?1:left<=0?0:snooze?Math.max(0,1-left/300000f):.55f;
  boolean moving=motion&&(breach||left>0&&left<=900000);
  draw(c,getWidth(),getHeight(),getResources().getDisplayMetrics().density*(breach?25:13),color,strength,moving,brush,hex);
  if(isShown()&&getWindowVisibility()==VISIBLE){
   if(moving)postInvalidateDelayed(80);
   else if(left>900000&&motion)postInvalidateDelayed(Math.min(60000,left-900000));
   else if(snooze&&left>0)postInvalidateDelayed(10000);
  }
 }
}
