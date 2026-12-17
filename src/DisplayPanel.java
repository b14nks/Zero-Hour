package app.zerohour.android;

import android.app.*;
import android.content.*;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.*;

final class DisplayPanel extends Dialog {
 final Palette colors;
 static final String[] KEYS={"animate","reduce","scan","glow","jp","effects","hundredths"};
 static final String[] LABELS={"Animations","Reduce motion","Scanlines","Subtle glow","Japanese labels","Interface sounds","Timer hundredths"};
 static final String[] FACES={"Digital + Synapse","Synapse only","Digital only"};
 final Main host;
 Palette chosen;
 Landscape scene,localScene;
 final Switch dynamic,follow,followScene,hideTimes;
 Palette localChoice;
 boolean deviceTheme;
 final TextView sharingHint;
 Switch glowSwitch;
 Solar sun;
 SunPanel sunPanel;
 final TextView sunButton;
 Dialog gallery;
 final LinearLayout preview;
 final TextView themeButton,sceneButton;

 void refreshPreview(){
  if(glowSwitch!=null)glowSwitch.setVisibility(chosen.flatEva()?android.view.View.GONE:android.view.View.VISIBLE);
  sunButton.setText(sun==null?"Sunrise / sunset   •   Set location  ›":"Sunrise / sunset   •   Local  ›");
  sunButton.setVisibility(dynamic.isChecked()?0:8);
  sharingHint.setVisibility((follow.isChecked()||followScene.isChecked())?android.view.View.VISIBLE:android.view.View.GONE);
  themeButton.setText((deviceTheme&&!follow.isChecked()?"Device":"Theme")+"   /   "+chosen.label+"   ›");
  sceneButton.setText("Landscape   /   "+scene.label+"   ›");
  preview.removeAllViews();preview.setBackgroundColor(chosen.bg);
  if(scene!=Landscape.NONE)host.fill(preview,new Landscape.Banner(host,scene,chosen,dynamic.isChecked(),true,sun),52);
  host.fill(preview,new Sample(host,chosen),48);
  preview.setContentDescription(chosen.label+", "+scene.label);
 }
 static final class Sample extends android.view.View{
  final Palette theme;
  Sample(Main h,Palette palette){super(h);theme=palette;setBackgroundColor(theme.bg);}
  @Override protected void onDraw(android.graphics.Canvas c){
   float scale=Math.min(getWidth()/340f,getHeight()/120f);
   c.translate((getWidth()-340*scale)/2,getHeight()/2f);c.scale(scale,scale);
   if(theme==Palette.EVA)Console.digital(c,"09:41",0,theme.fg,new android.graphics.Paint(1),new android.graphics.Path(),false);
   else ThemedDigits.draw(c,"09:41",0,theme.fg,theme,false);
  }
 }
 void choose(boolean themes){
  Main h=host;
  gallery=new Dialog(h,colors.dialog);
  LinearLayout page=h.column(),list=h.column();
  page.setPadding(h.dp(10),0,h.dp(10),h.dp(8));
  h.fill(page,h.label(themes?"THEME":"LANDSCAPE",18,colors.accent),50);
  if(themes){
   TextView device=h.button("Follow device   /   Paper + Monochrome",false,()->{
    deviceTheme=true;localChoice=Palette.device(h);follow.setChecked(false);chosen=localChoice;
    refreshPreview();gallery.dismiss();
   });
   device.setSelected(deviceTheme&&!follow.isChecked());
   device.setContentDescription("Follow device, Paper in light mode, Monochrome in dark mode");
   h.fill(page,device,56);
  }
  ScrollView sc=new ScrollView(h);sc.addView(list);
  page.addView(sc,new LinearLayout.LayoutParams(-1,-2,1));
  int count=themes?Palette.values().length:Landscape.values().length;
  for(int i=0;i<count;i++){
   Palette t=themes?Palette.values()[i]:chosen;
   Landscape l=themes?scene:Landscape.values()[i];
   boolean selected=themes?!deviceTheme&&!follow.isChecked()&&t==chosen:l==scene;
   String name=themes?t.label:l.label;
   LinearLayout row=h.row();
   if(t==Palette.AERO)row.setBackground(new Aero.Sky());else row.setBackgroundColor(t.bg);
   TextView label=h.label((selected?"✓ ":"")+name,15,t.fg);
   if(t==Palette.AERO)label.setTypeface(t.font(),Typeface.BOLD);
   label.setGravity(19);label.setPadding(h.dp(10),0,h.dp(4),0);
   h.flex(row,label);
   if(themes){
    h.flex(row,new Sample(h,t));
    row.addView(new android.view.View(h),h.dp(8),h.dp(32));
    row.getChildAt(2).setBackgroundColor(t.accent);
   }else if(l!=Landscape.NONE)h.flex(row,new Landscape.Banner(h,l,t,dynamic.isChecked(),false,sun));
   row.setSelected(selected);row.setFocusable(true);row.setContentDescription(name);
   row.setOnClickListener(v->{
    if(themes){deviceTheme=false;localChoice=t;follow.setChecked(false);chosen=t;}
    else{localScene=l;followScene.setChecked(false);scene=l;}
    refreshPreview();gallery.dismiss();
   });
   h.fill(list,row,themes?60:56);
   android.view.View line=new android.view.View(h);line.setBackgroundColor(colors.line);h.fill(list,line,1);
  }
  h.fill(page,h.button("CANCEL",false,gallery::cancel),50);
  Screen.popup(h,gallery,page,430);
  int selected=themes?chosen.ordinal():scene.ordinal();
  sc.post(()->sc.scrollTo(0,Math.max(0,list.getChildAt(2*selected).getTop()-h.dp(70))));
 }
 @Override protected void onStop(){if(gallery!=null)gallery.dismiss();if(sunPanel!=null)sunPanel.dismiss();super.onStop();}

 DisplayPanel(Main h){
  super(h,h.colors.dialog);colors=h.colors;
  LinearLayout panel=h.column(),items=h.column();
  panel.setPadding(h.dp(14),h.dp(10),h.dp(14),h.dp(12));
  h.fill(panel,h.label("DISPLAY  /  SETTINGS",20,colors.accent),44);
  ScrollView scroll=new ScrollView(h);scroll.addView(items);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
  host=h;chosen=colors;scene=Landscape.current(h);
  deviceTheme=!h.p.contains("theme");
  localChoice=Palette.local(h);
  localScene=Landscape.local(h);
  followScene=new Switch(h);
  followScene.setText("Follow KRNL landscape");
  followScene.setTextColor(colors.fg);followScene.setTypeface(colors.font());
  followScene.setChecked(h.p.getBoolean(KrnlLandscapeReceiver.FOLLOW,false));
  followScene.setOnCheckedChangeListener((button,on)->{
   scene=on&&h.p.getBoolean(KrnlLandscapeReceiver.FOLLOW,false)?Landscape.current(h):localScene;
   refreshPreview();
  });
  follow=new Switch(h);
  follow.setText("Follow KRNL theme");
  follow.setTextColor(colors.fg);follow.setTypeface(colors.font());
  follow.setChecked(h.p.getBoolean(KrnlThemeReceiver.FOLLOW,false));
  sharingHint=new TextView(h);
  sharingHint.setTextColor(colors.muted);
  sharingHint.setText("Tap Apply, then enable the matching switches in KRNL → App connections → Zero Hour. Choosing a local theme or landscape stops following that setting.");
  follow.setOnCheckedChangeListener((button,on)->{
   chosen=on?Palette.current(h):localChoice;
   refreshPreview();
  });
  preview=h.column();
  themeButton=h.button("",false,()->choose(true));
  sceneButton=h.button("",false,()->choose(false));
  sun=Landscape.savedSun(h);
  sunButton=h.button("",false,()->sunPanel=new SunPanel(this));
  dynamic=new Switch(h);
  dynamic.setText("Dynamic landscape");
  dynamic.setTypeface(colors.font());dynamic.setTextColor(colors.fg);
  dynamic.setChecked(h.p.getBoolean("dynamic",true));
  dynamic.setOnCheckedChangeListener((button,on)->refreshPreview());
  refreshPreview();
  h.fill(items,preview,104);
  LinearLayout themes=h.column();
  h.fill(themes,themeButton,50);
  h.fill(themes,follow,48);
  items.addView(themes,-1,-2);
  LinearLayout scenes=h.column();
  h.fill(scenes,sceneButton,50);
  h.fill(scenes,followScene,48);
  scenes.addView(sharingHint,-1,-2);
  items.addView(scenes,-1,-2);
  h.fill(items,dynamic,52);
  h.fill(items,sunButton,50);
  h.fill(items,h.label("CLOCK FACE",15,colors.secondary),34);
  RadioGroup group=new RadioGroup(getContext());
  for(int i=0;i<FACES.length;i++){
   RadioButton r=new RadioButton(getContext());r.setId(100+i);
   r.setText(FACES[i]);r.setTypeface(colors.font());r.setTextColor(colors.fg);
   group.addView(r,-1,h.dp(48));
  }
  group.check(100+h.p.getInt("face",0));items.addView(group,-1,-2);
  h.fill(items,h.label("EFFECTS  /  READOUT",15,colors.secondary),40);
  Switch[] toggles=new Switch[KEYS.length];
  for(int i=0;i<KEYS.length;i++){
   Switch sw=toggles[i]=new Switch(getContext());sw.setText(LABELS[i]);
   if("glow".equals(KEYS[i])){glowSwitch=sw;if(chosen.flatEva())sw.setVisibility(android.view.View.GONE);}
   sw.setTypeface(colors.font());sw.setTextColor(colors.fg);
   sw.setChecked(h.p.getBoolean(KEYS[i],i==0||i==4||i==6));h.fill(items,sw,52);
  }
  h.fill(items,h.label("PRIVACY",15,colors.secondary),40);
  hideTimes=new Switch(getContext());
  hideTimes.setText("Hide alarm times in notifications");
  hideTimes.setTextColor(colors.fg);hideTimes.setTypeface(colors.font());
  hideTimes.setChecked(h.p.getBoolean(Signal.HIDE_TIMES,false));
  hideTimes.setMinHeight(h.dp(52));items.addView(hideTimes,-1,-2);
  if(Build.VERSION.SDK_INT>=34){
   h.fill(items,h.button("FULL-SCREEN ALARM ACCESS",false,()->{
    try{h.startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:"+h.getPackageName())));}
    catch(ActivityNotFoundException e){Toast.makeText(h,"Check special app access in Settings",Toast.LENGTH_LONG).show();}
   }),52);
  }
  LinearLayout bar=h.row();TextView cancel=h.button("CANCEL",false,this::cancel);
  Screen.secondary(h,cancel);h.flex(bar,cancel);
  h.flex(bar,h.button("APPLY",true,()->{
   SharedPreferences.Editor e=h.p.edit().putInt("face",group.getCheckedRadioButtonId()-100);
   for(int i=0;i<KEYS.length;i++)e.putBoolean(KEYS[i],toggles[i].isChecked());
   e.putBoolean(Signal.HIDE_TIMES,hideTimes.isChecked());
   if(sun==null)e.remove("sunLat").remove("sunLon");
   else e.putFloat("sunLat",(float)sun.lat).putFloat("sunLon",(float)sun.lon);
   KrnlLandscapeReceiver.configure(h,e,followScene.isChecked());
   e.putString("landscape",localScene.name()).putBoolean("dynamic",dynamic.isChecked());
   KrnlThemeReceiver.configure(h,e,follow.isChecked());
   if(deviceTheme)e.remove("theme");else e.putString("theme",localChoice.name());
   e.apply();dismiss();
   if(Palette.current(h)==colors){h.show();return;}
   ClockWidget.refresh(h);AlarmWidget.refresh(h);
   h.recreate();
  }));
  h.fill(panel,bar,54);Screen.popup(h,this,panel,430);
 }
}
