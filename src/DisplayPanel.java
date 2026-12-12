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
 DisplayPanel(Main h){
  super(h,h.colors.dialog);colors=h.colors;
  LinearLayout panel=h.column(),items=h.column();
  panel.setPadding(h.dp(14),h.dp(10),h.dp(14),h.dp(12));
  h.fill(panel,h.label("DISPLAY  /  SETTINGS",20,colors.accent),44);
  ScrollView scroll=new ScrollView(h);scroll.addView(items);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
  h.fill(items,h.label("THEME",15,colors.secondary),34);
  RadioGroup themes=new RadioGroup(getContext());
  themes.setOrientation(LinearLayout.HORIZONTAL);
  for(Palette choice:Palette.values()){
   RadioButton chip=new RadioButton(getContext());
   chip.setId(200+choice.ordinal());chip.setButtonDrawable(null);chip.setGravity(17);
   chip.setText(choice.label);chip.setTextColor(choice.fg);chip.setTypeface(Typeface.MONOSPACE,1);
   chip.setPadding(0,0,0,0);chip.setMaxLines(1);
   chip.setAutoSizeTextTypeUniformWithConfiguration(9,14,1,2);
   android.graphics.drawable.GradientDrawable sample=new android.graphics.drawable.GradientDrawable();
   sample.setColor(choice.panel);sample.setCornerRadius(h.dp(choice.radius));
   sample.setStroke(h.dp(2),choice.accent);
   android.graphics.drawable.GradientDrawable idle=new android.graphics.drawable.GradientDrawable();
   idle.setColor(choice.panel);idle.setCornerRadius(h.dp(choice.radius));idle.setStroke(h.dp(1),choice.line);
   android.graphics.drawable.StateListDrawable state=new android.graphics.drawable.StateListDrawable();
   state.addState(new int[]{android.R.attr.state_checked},sample);
   state.addState(new int[]{},idle);chip.setBackground(state);
   RadioGroup.LayoutParams lp=new RadioGroup.LayoutParams(0,-1,1);lp.setMargins(h.dp(2),0,h.dp(2),0);
   themes.addView(chip,lp);
  }
  themes.check(200+colors.ordinal());
  h.fill(items,themes,50);
  h.fill(items,h.label("CLOCK FACE",15,colors.secondary),34);
  RadioGroup group=new RadioGroup(getContext());
  for(int i=0;i<FACES.length;i++){
   RadioButton r=new RadioButton(getContext());r.setId(100+i);
   r.setText(FACES[i]);r.setTypeface(Typeface.MONOSPACE);r.setTextColor(colors.fg);
   group.addView(r,-1,h.dp(48));
  }
  group.check(100+h.p.getInt("face",0));items.addView(group,-1,-2);
  h.fill(items,h.label("EFFECTS  /  READOUT",15,colors.secondary),40);
  Switch[] toggles=new Switch[KEYS.length];
  for(int i=0;i<KEYS.length;i++){
   Switch sw=toggles[i]=new Switch(getContext());sw.setText(LABELS[i]);
   sw.setTypeface(Typeface.MONOSPACE);sw.setTextColor(colors.fg);
   sw.setChecked(h.p.getBoolean(KEYS[i],i==0||i==4||i==6));h.fill(items,sw,52);
  }
  if(Build.VERSION.SDK_INT>=34){
   h.fill(items,h.button("FULL-SCREEN ALARM ACCESS",false,()->{
    try{h.startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,Uri.parse("package:"+h.getPackageName())));}
    catch(ActivityNotFoundException e){Toast.makeText(h,"Check special app access in Settings",Toast.LENGTH_LONG).show();}
   }),52);
  }
  LinearLayout bar=h.row();h.flex(bar,h.button("CANCEL",false,this::cancel));
  h.flex(bar,h.button("APPLY",true,()->{
   SharedPreferences.Editor e=h.p.edit().putInt("face",group.getCheckedRadioButtonId()-100);
   for(int i=0;i<KEYS.length;i++)e.putBoolean(KEYS[i],toggles[i].isChecked());
   Palette chosen=Palette.values()[themes.getCheckedRadioButtonId()-200];
   e.putString("theme",chosen.name()).apply();dismiss();
   if(chosen==colors){h.show();return;}
   ClockWidget.refresh(h);AlarmWidget.refresh(h);
   h.recreate();
  }));
  h.fill(panel,bar,54);setContentView(panel);show();getWindow().setLayout(h.dp(Math.min(430,h.width()-16)),-2);
 }
}
