package app.zerohour.android;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

// Native adaptation of KRNL's Aero glass and 240 x 60 landscape artwork.
final class Aero {
 static final int CLOCK=0xff064c86, GREEN=0xff154308;
 static final Shader.TileMode CLAMP=Shader.TileMode.CLAMP;
 static final int[] GLASS={0xfaffffff,0xeef2fdff,0xe2cbf1ff,0xffeefffe};
 static final int[] LIME={0xfffbffdc,0xffd5f982,0xff91d80a,0xffc4ff34};
 static final int[] AQUA={0xffedffff,0xff6ad7ff,0xff0087cf,0xff26dfff};
 static final float[] EDGE={0,.43f,.44f,1};
 static Shader wash(float top,float bottom,int... colors){
  return new LinearGradient(0,top,0,bottom,colors,null,CLAMP);
 }
 static void surface(View v,int color){
  boolean primary=color==Palette.AERO.accent;
  int[] shades=primary?LIME:GLASS;
  if(color==Palette.AERO.alert)shades=new int[]{0xffd53b4e,0xffb41d36,0xff920c25,0xffbd1630};
  if(color==Palette.AERO.secondary)shades=new int[]{0xff448421,0xff356c10,0xff215500,0xff386d18};
  glass(v,shades,18);
  if(v instanceof TextView){
   TextView t=(TextView)v;
   if(primary)t.setTextColor(GREEN);
   else if(color==Palette.AERO.alert||color==Palette.AERO.secondary)t.setTextColor(Color.WHITE);
  }
 }
 static void glass(View v,int[] shades,int radius){
  float d=v.getResources().getDisplayMetrics().density;
  v.setBackground(new Glass(shades,radius*d,d));
  v.setElevation(2*d);
  if(android.os.Build.VERSION.SDK_INT>=28){
   v.setOutlineAmbientShadowColor(0xff0075b9);
   v.setOutlineSpotShadowColor(0xff0075b9);
  }
 }
 static final class Glass extends Drawable {
  final int[] shades;
  final float radius,stroke;
  final Paint p=new Paint(1);
  final RectF rect=new RectF();
  Shader shader;
  Glass(int[] shades,float radius,float stroke){this.shades=shades;this.radius=radius;this.stroke=stroke;}
  protected void onBoundsChange(Rect b){
   rect.set(b);rect.inset(stroke/2,stroke/2);
   if(b.height()>0)shader=new LinearGradient(0,b.top,0,b.bottom,shades,EDGE,CLAMP);
  }
  public void draw(Canvas c){
   p.setStyle(Paint.Style.FILL);p.setShader(shader);p.setColor(Color.WHITE);
   c.drawRoundRect(rect,radius,radius,p);
   p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(stroke);
   p.setColor(shades==LIME?0xff72af1a:shades==AQUA?0xff007ec4:Color.WHITE);
   c.drawRoundRect(rect,radius,radius,p);
  }
  public void getOutline(Outline o){o.setRoundRect(getBounds(),radius);o.setAlpha(.8f);}
  public void setAlpha(int a){p.setAlpha(a);}
  public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 static final class Sky extends Drawable {
  static final int TOP=0xff92dbff,BOTTOM=0xffceff86;
  final Paint p=new Paint(1);
  Shader sky;
  protected void onBoundsChange(Rect b){
   if(b.height()>0)sky=new LinearGradient(0,0,0,b.height(),
     new int[]{TOP,0xffd9faff,0xff72d4fa,0xffabf5f0,BOTTOM},
     new float[]{0,.19f,.52f,.9f,1},CLAMP);
  }
  public void draw(Canvas c){
   Rect b=getBounds();p.setShader(sky);c.drawRect(b,p);
   float w=b.width(),h=b.height();
   if(w<=0)return;
   bubble(c,p,w*.086f,h*.135f,w*.042f);
   bubble(c,p,w*.91f,h*.105f,w*.03f);
   bubble(c,p,w*.94f,h*.72f,w*.07f);
   bubble(c,p,w*.04f,h*.77f,w*.025f);
  }
  public void setAlpha(int a){p.setAlpha(a);}
  public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.OPAQUE;}
 }
 static void bubble(Canvas c,Paint p,float x,float y,float r){
  c.save();c.translate(x,y);c.scale(r,r);
  p.setColor(Color.WHITE);
  p.setShader(new RadialGradient(0,0,1,new int[]{0x08ffffff,0x7798fbff,0x701874b9,0xedffffff},
      new float[]{.36f,.75f,.91f,1},CLAMP));
  c.drawCircle(0,0,1,p);p.setShader(null);
  Path a=new Path();a.moveTo(-.79f,-.36f);a.quadTo(-.29f,-1.2f,.56f,-.62f);a.quadTo(-.2f,-.72f,-.79f,-.36f);
  a.moveTo(-.46f,.7f);a.quadTo(.47f,.94f,.79f,.14f);a.quadTo(.5f,1.13f,-.46f,.7f);
  c.drawPath(a,p);c.drawCircle(-.59f,-.18f,.11f,p);c.restore();
 }
 static void fill(Canvas c,Paint p,Path path,Shader shader){
  p.setColor(Color.WHITE);p.setShader(shader);c.drawPath(path,p);p.setShader(null);path.rewind();
 }
 static void mountains(Canvas c,int minute,long now,int frame){
  if(minute<0){minute=628;frame=0;}
  boolean night=minute<360||minute>=1080;
  double phase=((minute+360)%720)/720.0;
  float x=20+200*(float)phase,y=30-16*(float)Math.sin(Math.PI*phase);
  Paint p=new Paint(1);Path a=new Path();
  p.setShader(night?wash(0,41,0xff061451,0xff175ab4,0xff51d8ed):wash(0,41,0xff0074dc,0xff21caff,0xffeafff6));
  c.drawRect(0,0,240,60,p);
  p.setShader(new RadialGradient(x,y,39,night?0xbbafffff:0xffffffdc,0x00ffffff,CLAMP));
  c.drawCircle(x,y,39,p);p.setShader(null);
  if(night){
   p.setColor(0xceffffff);
   for(int i=0;i<60;i++)c.drawCircle(i*73%240,i*i*7%29,.15f+i%4*.07f,p);
   p.setColor(0xff244e99);c.drawCircle(x,y,8,p);
   // Same new moon epoch and mean synodic month as KRNL.
   double turns=(now-947182440000L)/(29.530588853*86400000);
   double moon=turns-Math.floor(turns);
   float edge=(float)Math.cos(2*Math.PI*moon);
   p.setColor(0xffffffec);
   a.moveTo(x,y-8);
   for(int i=0;i<=64;i++){
    float t=i*.25f-8,w=(float)Math.sqrt(64-t*t);
    a.lineTo(x+(moon<.5?edge*w:-w),y+t);
   }
   for(int i=64;i>=0;i--){
    float t=i*.25f-8,w=(float)Math.sqrt(64-t*t);
    a.lineTo(x+(moon<.5?w:-edge*w),y+t);
   }
   c.drawPath(a,p);a.rewind();
  }else{
   p.setColor(0xffffffec);c.drawCircle(x,y,7,p);p.setColor(0x38ffffff);
   c.save();c.translate(x,y);
   a.moveTo(-1,6);a.lineTo(0,29);a.lineTo(1,6);
   for(int i=0;i<16;i++){c.rotate(22.5f);c.drawPath(a,p);}
   c.restore();a.rewind();
  }
  // A 30-second drift on the banner's existing one-second tick.
  float drift=2.5f*(float)Math.sin(Math.PI*(frame%30)/29);
  for(float[] cloud:new float[][]{{19,23,.86f},{59,28,.55f},{185,24,1.15f},{229,18,.6f}}){
   c.save();c.translate(cloud[0]+drift*cloud[2],cloud[1]);c.scale(cloud[2],cloud[2]);
   a.moveTo(-28,0);a.quadTo(-23,-4,-18,-3);a.quadTo(-15,-10,-8,-7);a.cubicTo(-5,-17,7,-17,9,-8);
   a.quadTo(17,-11,20,-4);a.quadTo(28,-5,31,0);
   fill(c,p,a,wash(-14,1,night?0xff76b5da:Color.WHITE,0x00e4ffff));c.restore();
  }
  a.moveTo(0,37);a.quadTo(24,22,59,32);a.lineTo(87,22);a.lineTo(97,26);a.lineTo(111,21);
  a.lineTo(148,34);a.quadTo(177,16,204,27);a.lineTo(231,17);a.lineTo(240,22);a.lineTo(240,60);a.lineTo(0,60);
  fill(c,p,a,wash(21,41,night?0xff2846a1:0xff60becc,0xffb7f8ef));
  a.moveTo(0,40);a.quadTo(54,30,117,36);a.quadTo(168,30,240,34);a.lineTo(240,60);a.lineTo(0,60);
  fill(c,p,a,wash(34,59,0xffc5ffff,0xff09bef1,0xff007dca));
  p.setColor(0x70ffffff);
  for(int i=0;i<68;i++){int u=i*17%240,v=36+17*i%23;c.drawRect(u,v,u+2+i%11,v+.3f,p);}
  a.moveTo(0,30);a.quadTo(42,22,105,39);a.quadTo(70,37,0,52);
  fill(c,p,a,wash(27,47,0xffedf95e,0xff6abc13,0xff148530));
  a.moveTo(240,22);a.cubicTo(184,22,185,43,112,46);a.quadTo(209,43,240,60);
  fill(c,p,a,wash(23,50,0xffddff46,0xff73cc12,0xff16833e));
  a.moveTo(0,37);a.cubicTo(47,32,83,56,171,60);a.lineTo(0,60);
  fill(c,p,a,wash(37,60,0xffe1ff3b,0xff81d600,0xff279509));
  a.moveTo(240,37);a.quadTo(225,51,136,60);a.lineTo(240,60);
  fill(c,p,a,wash(44,60,0xffeaff5d,0xff99db00,0xff30a800));
  for(int i=0;i<115;i++){
   float u=i*17%76,h=2+(i*7%17)*(1-u/76);
   a.moveTo(u,60);a.rQuadTo(-1,-h*.75f,-h*.46f,-h);a.rQuadTo(4,4,4,h);
   p.setColor(i%3==0?0xc4e2ff45:0x98338e0b);c.drawPath(a,p);a.rewind();
  }
  if(night){p.setShader(wash(22,60,0x0014218a,0xae052267));c.drawRect(0,22,240,60,p);p.setShader(null);}
  for(float[] b:new float[][]{{204,17,10},{219,29,4},{186,7,2.2f},{34,33,5},{26,19,2.2f},{14,44,3.5f}})
   bubble(c,p,b[0],b[1],b[2]);
 }
}
