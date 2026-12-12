package app.zerohour.android;

import android.graphics.*;

final class ThemedDigits {
 private static final int[][] GLYPHS={
  {14,17,17,17,17,17,14},{4,12,4,4,4,4,14},{14,17,1,2,4,8,31},
  {30,1,1,14,1,1,30},{2,6,10,18,31,2,2},{31,16,16,30,1,1,30},
  {14,16,16,30,17,17,14},{31,1,2,4,8,8,8},{14,17,17,14,17,17,14},
  {14,17,17,15,1,1,14}
 };
 static void draw(Canvas canvas,String value,float cy,int color,Palette theme,boolean glow){
  Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(color);
  if(glow)paint.setShadowLayer(5,0,0,(color&0xffffff)|0x55000000);
  if(theme==Palette.PAPER){
   paint.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
   paint.setTextSize(90);paint.setTextAlign(Paint.Align.CENTER);
   paint.setTextSize(Math.min(92,90*328/paint.measureText(value)));
   canvas.drawText(value,170,cy-(paint.ascent()+paint.descent())/2,paint);
   return;
  }
  int units=0;
  for(int i=0;i<value.length();i++)units+=Character.isDigit(value.charAt(i))?6:2;
  float spacing=Math.min(14,328f/(units-1)),x=170-(units-2)*spacing/2;
  for(int i=0;i<value.length();i++){
   char ch=value.charAt(i);
   if(ch==':'||ch=='.'){
    paint.setColor(theme.accent);
    if(ch==':')canvas.drawCircle(x,cy-1.5f*spacing,.46f*spacing,paint);
    canvas.drawCircle(x,cy+(ch==':'?1.5f:3)*spacing,.46f*spacing,paint);
    x+=spacing*2;
   }else{
    paint.setColor(color);
    int[] glyph=GLYPHS[ch-'0'];
    for(int row=0;row<7;row++)for(int col=0;col<5;col++)
     if((glyph[row]&(16>>col))!=0)canvas.drawCircle(x+col*spacing,cy+(row-3)*spacing,.411f*spacing,paint);
    x+=spacing*6;
   }
  }
 }
}
