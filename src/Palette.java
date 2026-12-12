package app.zerohour.android;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

// KRNL's surface, type, accent, rule and corner values. Warning colors
// remain distinct for countdowns and ringing alerts.
enum Palette {
 EVA("EVA-UI",0xff090c0d,0xff141919,0xffffefcf,0xffa2aaa1,0xffff702e,0xff78ffce,
     0xffff4141,0xffffb43b,0xff283535,0xff172121,0xff455051,0,R.style.AlarmPanel,R.drawable.widget_frame),
 NOTHING("Nothing",0xff101010,0xff212121,0xfff6f6f6,0xffbcbcbc,0xffff493e,0xfff6f6f6,
     0xffff493e,0xffffbb79,0xff494949,0xff212121,0xff494949,24,R.style.NothingPanel,R.drawable.nothing_frame),
 PAPER("Paper",0xfff6f5ed,0xffeeeee4,0xff20221e,0xff5b5e54,0xff595e53,0xff20221e,
     0xff992c21,0xff815007,0xffb9bbb0,0xffe2e2d9,0xffb9bbb0,3,R.style.PaperPanel,R.drawable.paper_frame);

 final String label;
 final int bg,panel,fg,muted,accent,secondary,alert,warning,line,grid,trace,radius,dialog,frame;
 Palette(String label,int bg,int panel,int fg,int muted,int accent,int secondary,int alert,
         int warning,int line,int grid,int trace,int radius,int dialog,int frame){
  this.label=label;this.bg=bg;this.panel=panel;this.fg=fg;this.muted=muted;
  this.accent=accent;this.secondary=secondary;this.alert=alert;this.warning=warning;
  this.line=line;this.grid=grid;this.trace=trace;this.radius=radius;this.dialog=dialog;this.frame=frame;
 }
 static Palette current(Context c){
  String key=Signal.prefs(c).getString("theme","EVA");
  for(Palette theme:values())if(theme.name().equals(key))return theme;
  return EVA;
 }
 void surface(View v,int color){
  if(radius==0){v.setBackgroundColor(color);return;}
  GradientDrawable shape=new GradientDrawable();
  shape.setColor(color);shape.setCornerRadius(radius*v.getResources().getDisplayMetrics().density);
  v.setBackground(shape);
 }
}
