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
  String id=Signal.prefs(c).getString("landscape","NONE");
  for(Landscape scene:values())if(scene.name().equals(id))return scene;
  return NONE;
 }
 static final class Banner extends View {
  final Bitmap art;
  final Rect dest=new Rect();
  Banner(Context c,Landscape scene,Palette theme){
   super(c);
   art=new Artist(theme).render(scene);
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }
  @Override protected void onDraw(Canvas c){
   dest.set(0,0,getWidth(),getHeight());
   c.drawBitmap(art,null,dest,null);
  }
 }

 // Fixed pixel grid and seed keep the scene still between clock ticks.
 static final class Artist {
  final Bitmap bitmap=Bitmap.createBitmap(240,60,Bitmap.Config.ARGB_8888);
  final Canvas c=new Canvas(bitmap);
  final Paint p=new Paint();
  final Random random=new Random(731);
  final int sky,far,mid,near,sun,glint;
  Artist(Palette t){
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
   for(int i=0;i<2;i++)box(x+3+i*(w-7),y+5,2,4,sky);
  }
  Bitmap render(Landscape scene){
   c.drawColor(sky);
   switch(scene){
    case MOUNTAINS:
     disk(174,24,19,sun);birds(38,14);
     ridge(30,2,far);ridge(39,5,mid);ridge(53,8,near);
     for(int x=0;x<55;x+=6)pine(x,60,15+random.nextInt(20),near);
     break;
    case CITY:
     disk(68,25,20,sun);
     for(int depth=0;depth<3;depth++){
      int color=depth==0?far:depth==1?mid:near;
      for(int x=-4;x<240;){
       int w=6+random.nextInt(12),y=13+depth*11+random.nextInt(23);
       box(x,y,w,60,color);box(x+2,y-2,w/2,2,color);
       if(x%3==0)box(x+w/2,y-8,1,8,color);
       for(int a=x+2;a<x+w-1;a+=3)for(int b=y+3;b<60;b+=4)
        if(random.nextInt(4)==0)box(a,b,1,2,depth==2?sky:glint);
       x+=w+1;
      }
     }
     box(158,21,10,39,near);box(161,10,4,13,near);box(162,2,1,10,near);
     box(156,16,14,3,near);box(162,1,2,2,sun);
     break;
    case FOREST:
     disk(121,16,11,sun);ridge(34,4,far);
     for(int i=0;i<3;i++){
      for(int x=-2;x<248;x+=4+i*3){
       int height=(int)(Math.abs(x-120)*.21)+random.nextInt(14)+15-i*5;
       pine(x,48+i*6,height,i==0?far:i==1?mid:near);
      }
     }
     box(0,56,240,4,near);pine(33,60,56,near);pine(210,60,49,near);
     break;
    case WAVES:
     disk(157,26,16,sun);birds(50,12);box(0,28,240,32,far);
     for(int i=0;i<5;i++)for(int x=0;x<240;x++){
      int y=30+i*7+(int)((1+i*.7)*Math.sin(x*.16-i)+Math.cos(x*.28));
      box(x,y,1,5,i%2==0?mid:near);
      if(Math.abs(x-157)<random.nextInt(17)+i)box(x,y,1,2,sun);
      if((x+13*i)%37<6)box(x,y,1,1,sky);
     }
     box(62,13,1,20,near);
     for(int i=1;i<16;i++)box(61-i/2,13+i,i/2,1,near);
     for(int i=0;i<4;i++)box(51+i,31+i,23-2*i,1,near);
     break;
    case DUNES:
     disk(65,23,18,sun);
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
     disk(131,22,18,sun);ridge(36,3,far);ridge(47,1,mid);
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
     stars();disk(170,18,14,sun);disk(164,14,11,sky);
     ridge(46,1,far);
     for(int x=0;x<240;x++)box(x,34+(x-95)*(x-95)/1100,1,60,mid);
     for(int i=0;i<25;i++){
      int x=random.nextInt(240),y=36+(x-95)*(x-95)/1100+random.nextInt(20),w=3+random.nextInt(8);
      box(x-w,y,2*w,2,far);box(x-w+2,y+2,2*w-4,1,near);
     }
     box(83,17,1,22,near);box(84,17,12,7,glint);box(87,19,7,1,sky);
     break;
    case SYNTH:
     stars();disk(120,25,22,sun);
     for(int y=15;y<42;y+=4)box(96,y,48,y<23?1:2,sky);
     box(0,36,240,24,sky);
     for(int i=-12;i<=12;i++)line(120+i*6,36,120+i*28,59,mid);
     for(int y:new int[]{36,38,41,46,54})box(0,y,240,1,glint);
     for(int x=0;x<92;x++){
      int y=(int)(12+x*.28+Math.sin(x*.16)*4);
      if(y<36){box(x,y,1,36-y,far);box(239-x,y,1,36-y,far);box(x,y,1,1,glint);box(239-x,y,1,1,glint);}
     }
     break;
    case CASTLE:
     stars();disk(63,18,13,sun);ridge(34,1,far);ridge(49,5,mid);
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
