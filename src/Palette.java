package app.zerohour.android;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

// KRNL's surface, type, accent, rule and corner values. Warning colors
// remain distinct for countdowns and ringing alerts.
enum Palette {
 EVA("EVA-UI",0xff090c0d,0xff141919,0xffffefcf,0xffa2aaa1,0xffff702e,0xff78ffce,
     0xffff4141,0xffffb43b,0xff283535,0xff172121,0xff455051,0,R.style.AlarmPanel,R.drawable.widget_frame,0),
 NOTHING("Nothing",0xff101010,0xff212121,0xfff6f6f6,0xffbcbcbc,0xffff493e,0xfff6f6f6,
     0xffff493e,0xffffbb79,0xff494949,0xff212121,0xff494949,24,R.style.NothingPanel,R.drawable.nothing_frame,R.style.NothingApp),
 PAPER("Paper",0xfff6f5ed,0xffeeeee4,0xff20221e,0xff5b5e54,0xff595e53,0xff20221e,
     0xff992c21,0xff815007,0xffb9bbb0,0xffe2e2d9,0xffb9bbb0,3,R.style.PaperPanel,R.drawable.paper_frame,R.style.PaperApp),
 FROST("Frost",0xfff0faff,0xffdbeef7,0xff153245,0xff41647b,0xff125d88,0xff006570,
     0xffa41b39,0xff8b4b06,0xffc2d0d8,0xffe0ebf1,0xffb3c2cb,12,R.style.FrostPanel,R.drawable.frost_frame,R.style.FrostApp),
 PHOSPHOR("Phosphor",0xff050a06,0xff0b2113,0xffb6ffca,0xff75cd94,0xff39ff70,0xff9effb8,
     0xffff9067,0xffb6ff70,0xff176b35,0xff121c15,0xff374f3d,1,R.style.PhosphorPanel,R.drawable.phosphor_frame,R.style.PhosphorApp),
 AMBER("Amber",0xff140d06,0xff2b1a0c,0xffffe8bb,0xffd3a469,0xffffb337,0xffffd583,
     0xffff7251,0xffffde85,0xff453b2c,0xff261d14,0xff564a39,4,R.style.AmberPanel,R.drawable.amber_frame,R.style.AmberApp),
 BLUEPRINT("Blueprint",0xff082b59,0xff103969,0xfff0faff,0xffa3cae9,0xff82d9ff,0xfff0faff,
     0xffff998b,0xffffd58d,0xff1769aa,0xff193b65,0xff496587,0,R.style.BlueprintPanel,R.drawable.blueprint_frame,R.style.BlueprintApp),
 SAKURA("Sakura",0xfffff4f4,0xfff8e3e8,0xff4d2038,0xff845168,0xff9b345a,0xff703556,
     0xff9f1825,0xff884714,0xffdac7cd,0xfff2e4e6,0xffcdb9bf,19,R.style.SakuraPanel,R.drawable.sakura_frame,R.style.SakuraApp),
 MIDNIGHT("Midnight",0xff101022,0xff252544,0xffe8e6ff,0xffb5b0d6,0xffac9cff,0xffcec8ff,
     0xffff8493,0xfff6d88c,0xff3d3d50,0xff202033,0xff4c4c60,16,R.style.MidnightPanel,R.drawable.midnight_frame,R.style.MidnightApp),
 MONOCHROME("Monochrome",0xff000000,0xff191919,0xffffffff,0xffbcbcbc,0xffffffff,0xffdcdcdc,
     0xffffffff,0xffdddddd,0xff363636,0xff131313,0xff474747,6,R.style.MonochromePanel,R.drawable.monochrome_frame,R.style.MonochromeApp),
 SOLARIS("Solaris",0xfffff1cf,0xfff5e2b3,0xff402717,0xff755039,0xffa93e0b,0xff805100,
     0xffa02311,0xff924600,0xffd7c7a8,0xfff1e2c1,0xffcab89b,10,R.style.SolarisPanel,R.drawable.solaris_frame,R.style.SolarisApp),
 INDUSTRIAL("Industrial",0xff161616,0xff303030,0xffeeeeee,0xffbbbbbb,0xffffd400,0xffeeeeee,
     0xffff7056,0xffffe588,0xff434343,0xff262626,0xff525252,0,R.style.IndustrialPanel,R.drawable.industrial_frame,R.style.IndustrialApp),
 OCEAN("Ocean",0xff051c29,0xff0b3243,0xffdbfff7,0xff95c8cc,0xff48ddd8,0xff9af4cb,
     0xffff8979,0xffffd486,0xff324c54,0xff152d38,0xff415c63,20,R.style.OceanPanel,R.drawable.ocean_frame,R.style.OceanApp),
 BONSAI("Bonsai",0xffecf0dd,0xffdfe8d2,0xff1a392d,0xff49614e,0xff336147,0xff284d40,
     0xff95312a,0xff775011,0xffc0cab8,0xffdce2d0,0xffb1bdac,9,R.style.BonsaiPanel,R.drawable.bonsai_frame,R.style.BonsaiApp),
 VAPOR("Vapor",0xff190c32,0xff30194e,0xfffff1ff,0xffd7b3ee,0xffff61ca,0xff57f4ff,
     0xffff7c85,0xffffda74,0xff493c5d,0xff2a1d41,0xff594c6b,7,R.style.VaporPanel,R.drawable.vapor_frame,R.style.VaporApp),
 OXIDE("Oxide",0xff241913,0xff3b2921,0xfff4dec0,0xffd3b292,0xffef905d,0xffe5c498,
     0xffff795e,0xffffc065,0xff504237,0xff342820,0xff5e5043,2,R.style.OxidePanel,R.drawable.oxide_frame,R.style.OxideApp),
 GAMEBOY("Gameboy",0xff9bbc0f,0xff8bac0f,0xff0f380f,0xff306230,0xff0f380f,0xff306230,
     0xff0f380f,0xff306230,0xff8bac0f,0xff9bbc0f,0xff8bac0f,0,R.style.GameboyPanel,R.drawable.gameboy_frame,R.style.GameboyApp),
 EVA_MODERN("EVA-UI Modern",0xff09090b,0xff18181b,0xfffafafa,0xff9f9fa9,0xffd5b465,0xff8f9bdc,
     0xffe8441f,0xffd5b465,0xff27272a,0xff18181b,0xff27272a,0,R.style.EvaModernPanel,R.drawable.eva_modern_frame,R.style.EvaModernApp),
 EVA_MONO("EVA-UI Mono",0xff0a0a0a,0xff171717,0xffffffff,0xffa1a1a1,0xffe9e9e9,0xffb4b4b4,
     0xffffffff,0xffe9e9e9,0xff262626,0xff171717,0xff262626,0,R.style.EvaMonoPanel,R.drawable.eva_mono_frame,R.style.EvaMonoApp),
 AERO("Frutiger Aero",0xffd9f7ff,0xffeffdff,0xff063458,0xff305873,0xff005b99,0xff29610e,
     0xffa5102c,0xff894100,0xff97c8db,0xffcce9f6,0xff97c8db,18,R.style.AeroPanel,R.drawable.aero_frame,R.style.AeroApp);

 final String label;
 final int bg,panel,fg,muted,accent,secondary,alert,warning,line,grid,trace,radius,dialog,frame,app;
 Palette(String label,int bg,int panel,int fg,int muted,int accent,int secondary,int alert,
         int warning,int line,int grid,int trace,int radius,int dialog,int frame,int app){
  this.label=label;this.bg=bg;this.panel=panel;this.fg=fg;this.muted=muted;
  this.accent=accent;this.secondary=secondary;this.alert=alert;this.warning=warning;
  this.line=line;this.grid=grid;this.trace=trace;this.radius=radius;this.dialog=dialog;this.frame=frame;this.app=app;
 }
 android.graphics.Typeface font(){return this==AERO?android.graphics.Typeface.SANS_SERIF:android.graphics.Typeface.MONOSPACE;}
 boolean flatEva(){return this==EVA_MODERN||this==EVA_MONO;}
 boolean light(){return android.graphics.Color.luminance(bg)>.35f;}
 static Palette current(Context c){
  android.content.SharedPreferences p=Signal.prefs(c);
  if(p.getBoolean(KrnlThemeReceiver.FOLLOW,false)){
   String shared=p.getString(KrnlThemeReceiver.PRESET,null);
   for(Palette theme:values())if(theme.name().equals(shared))return theme;
  }
  return local(c);
 }
 static Palette device(Context c){
  int mode=c.getResources().getConfiguration().uiMode;
  return (mode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES?MONOCHROME:PAPER;
 }
 static Palette local(Context c){
  String key=Signal.prefs(c).getString("theme",null);
  if(key==null)return device(c);
  for(Palette theme:values())if(theme.name().equals(key))return theme;
  return EVA;
 }
 void surface(View v,int color){
  if(this==AERO){Aero.surface(v,color);return;}
  if(radius==0){v.setBackgroundColor(color);return;}
  GradientDrawable shape=new GradientDrawable();
  shape.setColor(color);shape.setCornerRadius(radius*v.getResources().getDisplayMetrics().density);
  v.setBackground(shape);
 }
}
