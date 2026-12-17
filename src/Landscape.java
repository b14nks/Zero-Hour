package app.zerohour.android;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

enum Landscape {
 NONE("None"), MOUNTAINS("Mountain sunset"), CITY("City skyline"), FOREST("Pine forest"),
 WAVES("Ocean waves"), DUNES("Desert dunes"), TORII("Japanese torii gate"),
 LUNAR("Lunar surface"), SYNTH("Synthwave grid"), CASTLE("Pixel-art castle");

 final String label;
 Landscape(String label){this.label=label;}
 static Landscape current(Context c){
  android.content.SharedPreferences p=Signal.prefs(c);
  if(p.getBoolean(KrnlLandscapeReceiver.FOLLOW,false)){
   Landscape shared=fromId(p.getString(KrnlLandscapeReceiver.SCENE,null));
   if(shared!=null)return shared;
  }
  return local(c);
 }
 static Landscape local(Context c){
  Landscape scene=fromId(Signal.prefs(c).getString("landscape",null));
  return scene==null?NONE:scene;
 }
 static Landscape fromId(String id){
  for(Landscape scene:values())if(scene.name().equals(id))return scene;
  return null;
 }
 // Replace older two-decimal preferences even when landscapes are disabled.
 static void reduceSavedPrecision(Context c){
  Solar point=savedSun(c);
  if(point==null)return;
  android.content.SharedPreferences p=Signal.prefs(c);
  float lat=(float)point.lat,lon=(float)point.lon;
  if(p.getFloat("sunLat",0)!=lat||p.getFloat("sunLon",0)!=lon)
   p.edit().putFloat("sunLat",lat).putFloat("sunLon",lon).apply();
 }
 static Solar savedSun(Context c){
  android.content.SharedPreferences p=Signal.prefs(c);
  return p.contains("sunLat")&&p.contains("sunLon")?new Solar(p.getFloat("sunLat",0),p.getFloat("sunLon",0)):null;
 }
 static final class Banner extends View {
  final Artist artist;
  final Solar sun;
  long lastEpoch=Long.MIN_VALUE;
  int phase;
  final Landscape scene;
  final boolean dynamic, live;
  final Rect dest=new Rect();
  final Path outline=new Path();
  @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
   super.onSizeChanged(w,h,oldW,oldH);
   if(artist.theme==Palette.AERO){
    float r=18*getResources().getDisplayMetrics().density;
    outline.rewind();outline.addRoundRect(0,0,w,h,r,r,Path.Direction.CW);
   }
  }
  int lastMinute=-2,lastFrame=-1;
  Banner(Context c,Landscape scene,Palette theme){
   this(c,scene,theme,Signal.prefs(c).getBoolean("dynamic",true),true,savedSun(c));
  }
  Banner(Context c,Landscape scene,Palette theme,boolean dynamic,boolean live,Solar point){
   super(c);sun=point;
   this.scene=scene;this.dynamic=dynamic;this.live=live;
   boolean aero=theme==Palette.AERO;
   artist=new Artist(theme,aero&&scene==MOUNTAINS?(live?4:2):1);
   if(aero){
    setBackgroundResource(R.drawable.aero_frame);
    setClipToOutline(true);
    setElevation(getResources().getDisplayMetrics().density*2);
   }
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }
  final Runnable refresh=this::invalidate;
  @Override protected void onDetachedFromWindow(){
   removeCallbacks(refresh);
   super.onDetachedFromWindow();
  }
  @Override protected void onDraw(Canvas c){
   int minute=-1,frame=0;
   if(dynamic){
    removeCallbacks(refresh);
    int seconds=java.time.LocalTime.now().toSecondOfDay();
    minute=seconds/60;
    if(sun!=null){
     long epoch=System.currentTimeMillis()/60000L;
     if(epoch!=lastEpoch){phase=sun.phase(epoch);lastEpoch=epoch;}
     minute=phase;
    }
    boolean move=live&&Console.motion(Signal.prefs(getContext()));
    if(move)frame=seconds;
    if(live&&isShown()&&getWindowVisibility()==VISIBLE)
     postDelayed(refresh,move?1000:(60-seconds%60)*1000L);
   }
   if(minute!=lastMinute||frame!=lastFrame){
    artist.render(scene,minute,frame);
    lastMinute=minute;lastFrame=frame;
   }
   dest.set(0,0,getWidth(),getHeight());
   if(artist.theme==Palette.AERO){c.save();c.clipPath(outline);}
   c.drawBitmap(artist.bitmap,null,dest,null);
   if(artist.theme==Palette.AERO){
    c.restore();
    Paint rim=artist.p;rim.setStyle(Paint.Style.STROKE);rim.setColor(Color.WHITE);
    float d=getResources().getDisplayMetrics().density;
    rim.setStrokeWidth(d);rim.setAntiAlias(true);c.drawRoundRect(d/2,d/2,getWidth()-d/2,getHeight()-d/2,18*d,18*d,rim);
    rim.setStyle(Paint.Style.FILL);rim.setAntiAlias(false);
   }
  }
 }

 static final class Artist {
  final Bitmap bitmap;
  final Canvas c;
  final int scale;
  final Paint p=new Paint();
  final Random random=new Random(731);
  final Palette theme;
  final int[] bands=new int[60];
  int sky,far,mid,near,sun,glint;
  boolean night;
  int orb,step;
  Artist(Palette t){this(t,1);}
  Artist(Palette t,int scale){
   this.scale=scale;
   bitmap=Bitmap.createBitmap(240*scale,60*scale,Bitmap.Config.ARGB_8888);
   c=new Canvas(bitmap);c.scale(scale,scale);
   theme=t;
   reset();
  }
  void reset(){
   Palette t=theme;
   night=false;orb=157;step=0;
   sky=t.bg;far=t.line;mid=t.muted;near=t.fg;sun=t.accent;glint=t.secondary;
  }
  void box(int x,int y,int w,int h,int color){
   p.setColor(color);c.drawRect(x,y,x+w,y+h,p);
  }
  void disk(int x,int y,int r,int color){
   for(int i=-r;i<=r;i++){
    int a=(int)Math.sqrt(r*r-i*i);
    box(x-a,y+i,2*a+1,1,color);
   }
  }
  void line(int x,int y,int u,int v,int color){
   int n=Math.max(1,Math.max(Math.abs(u-x),Math.abs(v-y)));
   for(int i=0;i<=n;i++)box(x+(u-x)*i/n,y+(v-y)*i/n,1,1,color);
  }
  void stars(){
   for(int i=0;i<60;i++){
    int x=random.nextInt(240),y=random.nextInt(34);
    box(x,y,1,1,i%3==0?glint:mid);
    if(i%14==0){box(x-1,y,3,1,glint);box(x,y-1,1,3,glint);}
   }
  }
  void birds(int x,int y){
   for(int i=0;i<3;i++){
    int a=x+i*11,b=y+(i==1?-5:2*i);
    line(a-3,b-1,a,b+1,mid);line(a,b+1,a+3,b-1,mid);
   }
  }
  void ridge(int y,int seed,int color){
   for(int x=0;x<240;x++){
    int h=y+(int)(8*Math.sin(x*.049+seed)+4*Math.cos(x*.13+2*seed)+2*Math.sin(x*.29)+random.nextInt(3));
    box(x,h,1,60,color);
   }
  }
  void pine(int x,int y,int height,int color){
   box(x-1,y-height,2,height,color);
   for(int j=0;j<3;j++){
    int top=y-height+j*height/5;
    for(int i=0;i<height*2/5;i++){
     int w=i/3+j;
     box(x-w,top+i,1+2*w,1,color);
    }
   }
  }
  void tower(int x,int y,int w,int color){
   box(x,y,w,60,color);box(x-1,y, w+2,3,color);
   for(int j=0;j<w;j+=4)box(x+j,y-2,2,2,color);
   for(int j=0;j<8;j++)box(x+w/2-j,y-11+j,1+j*2,1,color);
   box(x+w/2,y-18,1,9,color);box(x+w/2+1,y-18,6,3,sun);
   for(int i=0;i<2;i++)box(x+3+i*(w-7),y+5,2,4,night?sun:sky);
  }
  int mix(int a,int b,double f){
   return Color.rgb((int)Math.round(Color.red(a)*(1-f)+Color.red(b)*f),
     (int)Math.round(Color.green(a)*(1-f)+Color.green(b)*f),
     (int)Math.round(Color.blue(a)*(1-f)+Color.blue(b)*f));
  }
  // Normalized phase. Sunrise is 360 and sunset is 1080.
  void skyAt(Landscape scene,int minute,int frame){
   double elevation=-Math.cos(minute*Math.PI/720);
   double light=Math.max(0,Math.min(1,.5+elevation*1.8));
   double twilight=Math.max(0,1-Math.abs(elevation)*2.6);
   night=minute<360||minute>=1080;
   double arc=((minute+360)%720)/720.0;
   orb=24+(int)Math.round(192*arc);
   int height=10+(int)Math.round(28*(1-Math.abs(elevation)));
   int dark=theme.light()?near:sky,bright=theme.light()?sky:near;
   int ink=mix(dark,Color.BLACK,.35);
   int top=mix(ink,mix(bright,glint,.35),light);
   int horizon=mix(mix(ink,glint,.55),bright,light);
   horizon=mix(horizon,sun,twilight*.92);
   near=ink;mid=mix(ink,glint,.20+.23*light);
   far=mix(mid,horizon,.52);
   if(theme.flatEva()){
    // Keep the light disc legible against KRNL's dark sky, even at noon.
    top=theme.bg;
    horizon=mix(theme.panel,theme.line,light);
    horizon=mix(horizon,sun,.30*twilight);
    far=mix(theme.line,theme.muted,.24*twilight);
    mid=mix(theme.line,theme.muted,.44+.56*light);
    near=mix(theme.muted,theme.fg,.22+.78*light);
   }
   sky=top;
   for(int y=0;y<60;y++){
    bands[y]=mix(top,horizon,Math.min(1,(y/4)*.125));
    box(0,y,240,1,bands[y]);
   }
   if(light<1){
    for(int i=0;i<64;i++){
     int x=random.nextInt(240),y=random.nextInt(34);
     double pulse=(frame+i*13)%9==0?1:i%3==0?.82:.45;
     int color=mix(bands[y],bright,pulse*(1-light));
     box(x,y,1,1,color);
     if(i%12==0){box(x-1,y,3,1,color);box(x,y-1,1,3,color);}
    }
   }
   if(light>0&&scene!=LUNAR&&scene!=SYNTH){
    for(int i=0;i<4;i++){
     int x=(frame/(2+i%2)+i*73)%290-45,y=4+i*5;
     int cloud=mix(bands[y],bright,(theme.flatEva()?.18:.58)*light);
     box(x,y,27,2,cloud);box(x+8,y-2,12,2,cloud);box(x+30,y+1,6,1,cloud);
    }
   }
   sun=night?mix(bright,Color.WHITE,.65):mix(sun,theme.warning,.25);
   int r=scene==SYNTH?16:night?9:11;
   int cy=height+(scene==SYNTH?7:1);
   disk(orb,cy,r,sun);
   if(night){
    for(int i=-r;i<=r;i++){
     int a=(int)Math.sqrt(r*r-i*i);
     box(orb+5-a,cy-3+i,2*a+1,1,bands[Math.max(0,cy-3+i)]);
    }
   }else if(scene==SYNTH){
    for(int y=cy-4;y<=cy+r&&y<36;y+=4)box(orb-r,y,2*r+1,2,bands[y]);
   }
   random.setSeed(731); // Keep terrain identical when stars appear.
  }
  Bitmap render(Landscape scene){return render(scene,-1,0);}
  Bitmap render(Landscape scene,int minute,int frame){
   if(theme==Palette.AERO&&scene==MOUNTAINS){
    // The glass scene owns its entire sky. Never overlay the pixel clouds.
    Aero.mountains(c,minute,System.currentTimeMillis(),frame);
    return bitmap;
   }
   reset();random.setSeed(731);
   boolean dynamic=minute>=0&&scene!=NONE;
   if(dynamic){step=frame%37;skyAt(scene,minute,frame);}
   else c.drawColor(sky);
   switch(scene){
    case MOUNTAINS:
     if(!dynamic){disk(174,24,19,sun);birds(38,14);}
     ridge(30,2,far);ridge(39,5,mid);ridge(53,8,near);
     for(int x=0;x<55;x+=6)pine(x,60,15+random.nextInt(20),near);
     break;
    case CITY:
     if(!dynamic){disk(68,25,20,sun);}
     for(int depth=0;depth<3;depth++){
      int color=depth==0?far:depth==1?mid:near;
      for(int x=-4;x<240;){
       int w=6+random.nextInt(12),y=13+depth*11+random.nextInt(23);
       box(x,y,w,60,color);box(x+2,y-2,w/2,2,color);
       if(x%3==0)box(x+w/2,y-8,1,8,color);
       for(int a=x+2;a<x+w-1;a+=3)for(int b=y+3;b<60;b+=4)
        if(random.nextInt(4)==0)box(a,b,1,2,night?((frame/6+a*b)%17==0?mid:sun):depth==2?sky:glint);
       x+=w+1;
      }
     }
     box(158,21,10,39,near);box(161,10,4,13,near);box(162,2,1,10,near);
     box(156,16,14,3,near);box(162,1,2,2,sun);
     break;
    case FOREST:
     if(!dynamic){disk(121,16,11,sun);}ridge(34,4,far);
     for(int i=0;i<3;i++){
      for(int x=-2;x<248;x+=4+i*3){
       int height=(int)(Math.abs(x-120)*.21)+random.nextInt(14)+15-i*5;
       pine(x,48+i*6,height,i==0?far:i==1?mid:near);
      }
     }
     box(0,56,240,4,near);pine(33,60,56,near);pine(210,60,49,near);
     break;
    case WAVES:
     if(!dynamic){disk(157,26,16,sun);birds(50,12);}box(0,28,240,32,far);
     for(int i=0;i<5;i++)for(int x=0;x<240;x++){
      int y=30+i*7+(int)((1+i*.7)*Math.sin(x*.16-i)+Math.cos(x*.28));
      box(x,y,1,5,i%2==0?mid:near);
      if(Math.abs(x-orb)<random.nextInt(17)+i)box(x,y,1,2,sun);
      if((x+13*i+step)%37<6)box(x,y,1,1,sky);
     }
     box(62,13,1,20,near);
     for(int i=1;i<16;i++)box(61-i/2,13+i,i/2,1,near);
     for(int i=0;i<4;i++)box(51+i,31+i,23-2*i,1,near);
     break;
    case DUNES:
     if(!dynamic){disk(65,23,18,sun);}
     for(int j=0;j<3;j++)for(int x=0;x<240;x++){
      int y=31+j*11+(int)(9*Math.sin(x*.035+j*2)+3*Math.sin(x*.07+j));
      box(x,y,1,40,j==0?far:j==1?mid:near);
      if(x%19<12)box(x,y+2,1,1,j==2?mid:sky);
     }
     for(int x:new int[]{179,202}){
      int y=x==179?10:21;
      box(x,y,4,40,near);box(x-7,y+6,3,10,near);box(x-6,y+14,7,3,near);
      box(x+9,y+10,3,12,near);box(x+3,y+20,8,3,near);
     }
     break;
    case TORII:
     if(!dynamic){disk(131,22,18,sun);}ridge(36,3,far);ridge(47,1,mid);
     box(0,47,240,13,far);
     for(int i=0;i<100;i++)box(random.nextInt(240),47+random.nextInt(13),random.nextInt(9)+1,1,mid);
     for(int j=0;j<4;j++){
      line(97+j,14,94+j,52,near);line(140+j,14,143+j,52,near);
      box(79,10+j,82,1,near);line(70,6+j,80,10+j,near);line(160,10+j,170,6+j,near);
     }
     box(85,15,70,2,near);box(87,23,66,3,near);box(117,16,6,8,near);
     for(int i=0;i<5;i++)box(102-i*4,50+i*2,36+i*8,2,near);
     pine(16,60,51,near);pine(30,60,37,near);pine(219,60,44,near);
     break;
    case LUNAR:
     if(!dynamic){stars();disk(170,18,14,sun);disk(164,14,11,sky);}
     ridge(46,1,far);
     for(int x=0;x<240;x++)box(x,34+(x-95)*(x-95)/1100,1,60,mid);
     for(int i=0;i<25;i++){
      int x=random.nextInt(240),y=36+(x-95)*(x-95)/1100+random.nextInt(20),w=3+random.nextInt(8);
      box(x-w,y,2*w,2,far);box(x-w+2,y+2,2*w-4,1,near);
     }
     box(83,17,1,22,near);box(84,17,12,7,glint);box(87,19,7,1,sky);
     break;
    case SYNTH:
     if(!dynamic){stars();disk(120,25,22,sun);
     for(int y=15;y<42;y+=4)box(96,y,48,y<23?1:2,sky);}
     box(0,36,240,24,sky);
     for(int i=-12;i<=12;i++)line(120+i*6,36,120+i*28,59,mid);
     for(int y:new int[]{36,38,41,46,54})box(0,y,240,1,glint);
     for(int x=0;x<92;x++){
      int y=(int)(12+x*.28+Math.sin(x*.16)*4);
      if(y<36){box(x,y,1,36-y,far);box(239-x,y,1,36-y,far);box(x,y,1,1,glint);box(239-x,y,1,1,glint);}
     }
     break;
    case CASTLE:
     if(!dynamic){stars();disk(63,18,13,sun);}ridge(34,1,far);ridge(49,5,mid);
     tower(130,19,17,mid);tower(107,28,14,near);tower(155,26,14,near);
     box(118,34,40,23,near);
     for(int x=119;x<155;x+=5)box(x,31,3,4,near);
     disk(137,45,5,sky);box(132,45,11,10,sky);
     for(int x=0;x<240;x++)box(x,49+(int)(Math.abs(x-138)*.11),1,15,near);
     for(int i=0;i<11;i++)box(132-i/2,49+i,11+i,1,far);
     pine(92,60,25,near);pine(188,60,32,near);pine(201,60,23,near);
     break;
    default:break;
   }
   return bitmap;
  }
 }
}
