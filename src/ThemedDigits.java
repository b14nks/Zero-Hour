package app.zerohour.android;

import android.graphics.*;

final class ThemedDigits {
 private static final int[][] GLYPHS={
  {14,17,17,17,17,17,14},{4,12,4,4,4,4,14},{14,17,1,2,4,8,31},
  {30,1,1,14,1,1,30},{2,6,10,18,31,2,2},{31,16,16,30,1,1,30},
  {14,16,16,30,17,17,14},{31,1,2,4,8,8,8},{14,17,17,14,17,17,14},
  {14,17,17,15,1,1,14}
 };
 static void styleTime(android.widget.TextView view){
  view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  view.setFontFeatureSettings("tnum");
  view.setLetterSpacing(-.022f);
 }
 static void draw(Canvas canvas,String value,float cy,int color,Palette theme,boolean glow){
  Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setColor(color);
  if(glow)paint.setShadowLayer(5,0,0,(color&0xffffff)|0x55000000);
  boolean pixel=theme==Palette.GAMEBOY||theme==Palette.PHOSPHOR||theme==Palette.AMBER;
  if(theme!=Palette.NOTHING&&!pixel){
   boolean stencil=theme==Palette.BLUEPRINT||theme==Palette.INDUSTRIAL;
   boolean serif=theme==Palette.SAKURA||theme==Palette.BONSAI||theme==Palette.OXIDE;
   boolean heavy=theme==Palette.SOLARIS||theme==Palette.INDUSTRIAL||theme==Palette.OXIDE;
   String family=serif?"serif":heavy?"sans-serif-condensed":theme==Palette.MONOCHROME||theme==Palette.FROST?"sans-serif-light":"sans-serif";
   paint.setTypeface(Typeface.create(family,heavy?Typeface.BOLD:Typeface.NORMAL));
   if(theme==Palette.AERO&&color==theme.fg){
    paint.setColor(Aero.CLOCK);
    paint.setShadowLayer(2,0,1.5f,0xaaffffff);
   }
   if(theme.flatEva()||theme==Palette.AERO){
    paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
    paint.setFontFeatureSettings("tnum");
    paint.setLetterSpacing(-.022f);
   }
   paint.setTextSize(90);paint.setTextAlign(Paint.Align.CENTER);
   if(stencil)paint.setLetterSpacing(.045f);
   paint.setTextSize(Math.min(92,90*324/paint.measureText(value)));
   float baseline=cy-(paint.ascent()+paint.descent())/2;
   if(theme==Palette.BLUEPRINT){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.6f);}
   if(theme==Palette.VAPOR){
    paint.setColor(theme.accent);canvas.drawText(value,173,baseline+3,paint);
    paint.setColor(theme.secondary);canvas.drawText(value,167,baseline-2,paint);paint.setColor(color);
   }
   canvas.drawText(value,170,baseline,paint);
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
     if((glyph[row]&(16>>col))!=0){
      float cx=x+col*spacing,y=cy+(row-3)*spacing,r=.445f*spacing;
      if(pixel)canvas.drawRect(cx-r,y-r,cx+r,y+r,paint);
      else canvas.drawCircle(cx,y,.411f*spacing,paint);
     }
    x+=spacing*6;
   }
  }
 }
}
