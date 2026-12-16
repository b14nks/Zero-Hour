package app.zerohour.android;

import android.content.*;
import android.graphics.*;
import android.view.*;
import android.os.SystemClock;
import java.time.*;
import java.util.*;

final class Console extends View {
 final Palette colors;
 final Main h;
 final Paint b=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path path=new Path();
 final int page,face;
 final LapStats laps;
 final boolean glow,scan,jp,motion;

 Console(Main host){
  super(host);colors=host.colors;h=host;page=h.tab;face=h.p.getInt("face",0);
  laps=page==2?new LapStats(h.p.getString("laps","")):null;
  scan=h.p.getBoolean("scan",false);glow=!colors.flatEva()&&h.p.getBoolean("glow",false);
  jp=h.p.getBoolean("jp",true);motion=motion(h.p);
  b.setTypeface(Typeface.create(colors.font(),1));
  setMinimumHeight(h.dp(page==2?236:page==3?250:face==2?150:292));
  if(colors==Palette.AERO&&page!=0)colors.surface(this,colors.panel);
  if(glow)setLayerType(LAYER_TYPE_SOFTWARE,null);
 }
 static boolean motion(SharedPreferences p){
  return p.getBoolean("animate",true)&&!p.getBoolean("reduce",false)&&android.animation.ValueAnimator.areAnimatorsEnabled();
 }
 void text(Canvas c,String s,float x,float y,float size,int color,Paint.Align a){
  b.setColor(color);b.setTextSize(size);b.setTextAlign(a);c.drawText(s,x,y,b);
 }
 void pair(Canvas c,String left,String right,float y){
  text(c,left,5,y,12,colors.accent,Paint.Align.LEFT);
  text(c,right,335,y,12,colors.secondary,Paint.Align.RIGHT);
 }
 void line(Canvas c,float x,float y,float xx,float yy,int col,float w){
  b.setColor(col);b.setStrokeWidth(w);c.drawLine(x,y,xx,yy,b);
 }
 void glow(int color){if(glow)b.setShadowLayer(6,0,0,(color&0xffffff)|0x66000000);}
 void grid(Canvas c,int top,int bottom){
  for(int x=10;x<=330;x+=20)line(c,x,top,x,bottom,colors.grid,1);
  for(int y=top;y<=bottom;y+=20)line(c,6,y,334,y,colors.grid,1);
 }
 @Override protected void onDraw(Canvas c){
  int height=page==2?252:page==3?280:face==2?144:face==1?336:350;
  float scale=Math.min(getWidth()/340f,getHeight()/(float)height);
  c.translate((getWidth()-340*scale)/2,(getHeight()-height*scale)/2);c.scale(scale,scale);
  if(page==0)clock(c);
  else if(page==2)phase(c);
  else power(c);
  if(scan||colors==Palette.PHOSPHOR)for(int y=1;y<height;y+=3)line(c,0,y,340,y,0x38000000,1);
 }
 void track(Canvas c,String name,int count,int max,int y){
  text(c,name,5,y+9,11,colors.fg,Paint.Align.LEFT);
  for(int i=0;i<max;i++){
   float x=30+i*300f/max;
   b.setColor(i<count?colors.secondary:colors.line);c.drawRect(x,y,x+300f/max-1,y+10,b);
   if(i%(max==24?6:15)==0)text(c,""+i,x,y+23,9,colors.muted,Paint.Align.LEFT);
  }
 }
 void clock(Canvas c){
  LocalTime t=LocalTime.now();
  int s=t.getSecond();
  if(face!=1){
   String time=String.format(Locale.US,"%02d:%02d:%02d",t.getHour(),t.getMinute(),s);
   segments(c,time,face==2?72:48,colors.fg);
   if(face==2)return;
  }else{
   track(c,"HR",t.getHour(),24,6);track(c,"MN",t.getMinute(),60,42);
  }
  c.translate(0,face==1?80:94);
  if(colors==Palette.AERO){
   b.setColor(0xdff4fdff);c.drawRoundRect(0,-2,340,256,17,17,b);
   b.setStyle(Paint.Style.STROKE);b.setStrokeWidth(1);b.setColor(Color.WHITE);
   c.drawRoundRect(1,-1,339,255,17,17,b);b.setStyle(Paint.Style.FILL);
   c.translate(8,6);c.scale(.953f,.95f);
  }
  pair(c,"SYNAPSE CONNECTORS",String.format(Locale.US,"%02d / 60",s));
  if(colors==Palette.NOTHING){
   dotConnectors(c,s,t.getNano()/1e9f);
   return;
  }
  line(c,5,22,335,22,colors.flatEva()?colors.line:colors.accent,1);
  if(!colors.flatEva()&&colors!=Palette.AERO)grid(c,32,232);
  float fraction=t.getNano()/1e9f;
  for(int i=0;i<60;i++){
   int col=i/10,row=i%10;
   float x=12+55*col,y=41+row*19;
   boolean reverse=col%2==1;
   int active=col%3==2?colors.secondary:colors.accent;
   boolean sweep=motion&&s==0&&fraction<.7f;
   int color=sweep?(fraction*90>i?colors.line:active):i<s?active:colors.line;
   if(motion&&i==s&&fraction>.75)color=colors==Palette.EVA?0xff785138:colors.muted;
   if(colors==Palette.AERO){
    b.setColor(color==colors.line?0xffb5dae8:color);
    c.drawRoundRect(x,y-6,x+38,y+6,6,6,b);
    b.setColor(0x85ffffff);c.drawRoundRect(x+2,y-5,x+36,y-1,3,3,b);
    if(row==9)text(c,""+(i+1),x+19,237,10,colors.muted,Paint.Align.CENTER);
    continue;
   }
   if(colors.flatEva()){
    b.setColor(color);c.drawRect(x,y-4,x+38,y+4,b);
    if(row==9)text(c,""+(i+1),x+19,237,10,colors.muted,Paint.Align.CENTER);
    continue;
   }
   line(c,x-5,y,x+43,y,colors.trace,1);
   line(c,x-5,y,x-5,y+9,colors.trace,1);
   line(c,x+43,y,x+43,y-9,colors.trace,1);
   c.save();c.translate(x,y);if(reverse){c.translate(38,0);c.scale(-1,1);}
   if(colors!=Palette.EVA){
    b.setColor(color);
    if(colors==Palette.GAMEBOY||colors==Palette.PHOSPHOR){
     for(int j=0;j<5;j++)c.drawRect(j*8,-3,j*8+6,3,b);
    }else if(colors==Palette.INDUSTRIAL||colors==Palette.OXIDE){
     for(int j=0;j<4;j++)line(c,j*9,-5,j*9+5,5,color,5);
    }else if(colors==Palette.BLUEPRINT){
     b.setStyle(Paint.Style.STROKE);b.setStrokeWidth(1.5f);c.drawRect(1,-5,37,5,b);b.setStyle(Paint.Style.FILL);
    }else if(colors.radius>7)c.drawRoundRect(0,-4,38,4,4,4,b);
    else c.drawRect(0,-4,38,4,b);
    c.restore();
    if(row==9)text(c,""+(i+1),x+19,237,10,colors.muted,Paint.Align.CENTER);
    continue;
   }
   path.reset();path.moveTo(0,1);path.lineTo(6,1);path.lineTo(6,-2);
   path.lineTo(38,-8);path.lineTo(38,2);path.lineTo(0,9);path.close();
   if(i<s)glow(color);
   b.setColor(color);c.drawPath(path,b);b.clearShadowLayer();c.restore();
   if(row==9)text(c,""+(i+1),x+19,237,10,colors.muted,Paint.Align.CENTER);
  }
  if(jp)text(c,"神経接続",170,254,10,colors.muted,Paint.Align.CENTER);
 }
 // Six ten-second columns. Each five-dot group matches the digit matrix.
 void dotConnectors(Canvas c,int second,float fraction){
  float pulse=motion?.45f*(float)Math.sin(Math.PI*fraction):0;
  for(int col=0;col<6;col++){
   float x=30+56*col;
   for(int row=0;row<10;row++){
    int index=col*10+row;
    boolean current=index==second;
    b.setColor(current?colors.accent:index<second?colors.fg:colors.line);
    float radius=current?3.55f+pulse:index<second?3.3f:2.45f;
    if(current)glow(colors.accent);
    for(int j=-2;j<=2;j++)c.drawCircle(x+j*9,40+row*18,radius,b);
    if(current)b.clearShadowLayer();
   }
   text(c,Integer.toString((col+1)*10),x,230,11,colors.muted,Paint.Align.CENTER);
  }
  if(jp)text(c,"神経接続",170,254,10,colors.muted,Paint.Align.CENTER);
 }
 void phase(Canvas c){
  pair(c,"PHASE CONVERGENCE",jp?"位相収束":"LAP OFFSET");
  grid(c,28,148);line(c,38,88,306,88,colors.accent,1);
  text(c,"±0",332,92,10,colors.accent,Paint.Align.RIGHT);
  text(c,"FAST",332,41,10,colors.secondary,Paint.Align.RIGHT);
  text(c,"SLOW",332,144,10,colors.muted,Paint.Align.RIGHT);
  int n=laps.values.length,shown=Math.min(n,6);
  if(n==0){
   text(c,"TAP LAP TO COMPARE",165,73,14,colors.fg,Paint.Align.CENTER);
  }
  for(int j=0;j<shown;j++){
   int i=n-shown+j;
   float y=88+(j-(shown-1)/2f)*19;
   float target=88+laps.offset(i)*48;
   int color=laps.values[i]<laps.mean?colors.secondary:laps.values[i]>laps.mean?colors.accent:colors.fg;
   text(c,""+(i+1),30,y+4,11,color,Paint.Align.RIGHT);
   path.reset();path.moveTo(38,y);path.cubicTo(164,y,188,target,292,target);
   b.setStyle(Paint.Style.STROKE);b.setColor(color);b.setStrokeWidth(1.8f);
   c.drawPath(path,b);b.setStyle(Paint.Style.FILL);c.drawCircle(292,target,3,b);
  }
  pair(c,"OFFSET HISTORY",n<2?"SYNC   —":String.format(Locale.US,"SYNC   %.1f%%",laps.sync),171);
  line(c,6,200,334,200,colors.line,1);
  for(int i=Math.max(0,n-24);i<n;i++){
   float x=325-13*(n-1-i),dy=laps.offset(i)*22;
   line(c,x,200,x,200+(dy==0?2:dy),dy<0?colors.secondary:dy>0?colors.accent:colors.fg,9);
  }
  text(c,n==0?"NO LAPS":"AVG  "+h.lap(Math.round(laps.mean))+"    LAST  "+String.format(Locale.US,"%+.2f s",(laps.values[n-1]-laps.mean)/1000),170,244,12,colors.fg,Paint.Align.CENTER);
 }
 void pair(Canvas c,String left,String right){pair(c,left,right,15);}
 static final int[] MASK={63,6,91,79,102,109,125,7,127,111};
 void segments(Canvas c,String s,float cy,int color){
  if(colors!=Palette.EVA){ThemedDigits.draw(c,s,cy,color,colors,glow);return;}
  digital(c,s,cy,color,b,path,glow);
 }
 static void digital(Canvas c,String s,float cy,int color,Paint b,Path path,boolean glow){
  float units=0;
  char[] chars=s.toCharArray();
  for(char ch:chars)units+=Character.isDigit(ch)?48:16;
  float scale=Math.min(1.44f,332/units);
  c.save();c.translate(170-units*scale/2,cy);c.scale(scale,scale);
  if(glow)b.setShadowLayer(6,0,0,(color&0xffffff)|0x66000000);
  for(char ch:chars){
   if(!Character.isDigit(ch)){
    b.setColor(color);
    if(ch==':'){c.drawCircle(7,-12,4,b);c.drawCircle(7,12,4,b);}else c.drawCircle(7,30,4,b);
    c.translate(16,0);continue;
   }
   for(int k=0;k<7;k++){
    boolean flat=k==0||k==3||k==6;
    float x=flat?23:k<=2?40:6,y=flat?k==0?-34:k==3?34:0:k==1||k==5?-17:17;
    c.save();c.translate(x,y);if(!flat)c.rotate(90);
    path.reset();path.moveTo(-15,0);path.lineTo(-11,-4);path.lineTo(11,-4);path.lineTo(15,0);
    path.lineTo(11,4);path.lineTo(-11,4);path.close();
    b.setColor((MASK[ch-'0']&(1<<k))!=0?color:0xff1a2020);c.drawPath(path,b);c.restore();
   }
   c.translate(48,0);
  }
  b.clearShadowLayer();c.restore();
 }
 void power(Canvas c){
  long ms=h.remaining();
  float ratio=Math.min(1,ms/(float)Math.max(1,h.p.getLong("duration",300000)));
  boolean last=ms<=10000&&h.active;
  int stage=ratio<=.1||last?2:ratio<=.25?1:0;
  int color=stage==2?colors.alert:stage==1?colors.warning:colors.accent;
  pair(c,"ACTIVE TIME REMAINING",jp?"活動限界":"T −");
  for(int i=0;i<30;i++){
   float x=7+i*11;
   int col=last&&motion&&i==(SystemClock.elapsedRealtime()/90)%30?colors.fg:color;
   line(c,x,34,x+5,25,col,5);line(c,x,274,x+5,265,col,5);
  }
  String value=h.fmt(ms+999);
  if(ms<60000&&h.active&&h.p.getBoolean("hundredths",true))value=h.lap(ms).substring(3);
  else if(ms+999<3600000)value=value.substring(3);
  segments(c,value,103,stage==0?colors.fg:color);
  pair(c,"INTERNAL POWER",String.format(Locale.US,"%.1f%%",ratio*100),181);
  for(int i=0;i<40;i++){
   b.setColor(i<ratio*40?color:colors.line);c.drawRect(6+i*8.25f,192,12+i*8.25f,216,b);
  }
  for(int i=0;i<3;i++){
   float x=6+i*111;
   b.setColor(stage==i?color:colors.panel);c.drawRect(x,228,x+106,252,b);
   text(c,new String[]{"NORMAL","WARNING","CRITICAL"}[i],x+53,244,12,i==stage?colors.bg:colors.muted,Paint.Align.CENTER);
  }
 }
}
