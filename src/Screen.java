package app.zerohour.android;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Build;
import android.view.*;
import android.widget.*;

final class Screen {
 static final int API=Build.VERSION.SDK_INT;
 static boolean darkIcons(int background){
  // Black beats white at this relative luminance (WCAG contrast).
  return Color.luminance(background)>.179f;
 }
 static void edge(Window w,View root,Palette colors){
  boolean aero=colors==Palette.AERO;
  if(aero)root.setBackground(new Aero.Sky());else root.setBackgroundColor(colors.bg);
  boolean top=darkIcons(aero?Aero.Sky.TOP:colors.bg);
  boolean bottom=darkIcons(aero?Aero.Sky.BOTTOM:colors.bg);
  w.setStatusBarColor(Color.TRANSPARENT);
  w.setNavigationBarColor(Color.TRANSPARENT);
  if(API>=28){
   WindowManager.LayoutParams p=w.getAttributes();
   p.layoutInDisplayCutoutMode=API>=30?WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS:
     WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
   w.setAttributes(p);
   w.setNavigationBarDividerColor(Color.TRANSPARENT);
  }
  if(API>=29){
   w.setStatusBarContrastEnforced(false);
   w.setNavigationBarContrastEnforced(false);
  }
  if(API>=30){
   w.setDecorFitsSystemWindows(false);
   int status=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
   int nav=WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
   WindowInsetsController control=w.getInsetsController();
   if(control!=null)control.setSystemBarsAppearance((top?status:0)|(bottom?nav:0),status|nav);
  }else{
   w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
   w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|
    (top?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR:0)|(bottom?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
  }
  root.setOnApplyWindowInsetsListener((v,i)->{
   if(API>=30){
    android.graphics.Insets safe=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|
     WindowInsets.Type.mandatorySystemGestures()|WindowInsets.Type.ime());
    v.setPadding(safe.left,safe.top,safe.right,safe.bottom);
   }else{
    int l=i.getSystemWindowInsetLeft(),t=i.getSystemWindowInsetTop();
    int r=i.getSystemWindowInsetRight(),b=i.getSystemWindowInsetBottom();
    if(API>=28&&i.getDisplayCutout()!=null){
     DisplayCutout cut=i.getDisplayCutout();
     l=Math.max(l,cut.getSafeInsetLeft());t=Math.max(t,cut.getSafeInsetTop());
     r=Math.max(r,cut.getSafeInsetRight());b=Math.max(b,cut.getSafeInsetBottom());
    }
    v.setPadding(l,t,r,b);
   }
   return i;
  });
 }
 // Floating windows stay inside the OS safe frame, including the keyboard.
 static void popup(Main h,Dialog d,View panel,int width){
  Window w=d.getWindow();
  w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  if(h.colors==Palette.AERO){
   w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
   Aero.glass(panel,Aero.GLASS,18);
  }
  d.setContentView(panel);
  d.show();
  w.setLayout(h.dp(Math.min(width,h.width()-16)),ViewGroup.LayoutParams.WRAP_CONTENT);
 }
 static void secondary(Main h,TextView button){
  if(h.colors==Palette.AERO){
   Aero.glass(button,Aero.AQUA,18);
   button.setTextColor(0xff002443);
  }
 }
 static void wheels(Main h,View v){
  if(v instanceof NumberPicker){
   NumberPicker n=(NumberPicker)v;
   if(API>=29)n.setTextColor(h.colors.fg);
   h.colors.surface(n,h.colors.panel);
  }
  if(v instanceof EditText){
   EditText e=(EditText)v;
   e.setTextColor(h.colors.accent);
   e.setTypeface(h.colors.font(),1);
   e.setImeOptions(e.getImeOptions()|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
  }
  if(v instanceof ViewGroup){
   ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++)wheels(h,g.getChildAt(i));
  }
 }
}
