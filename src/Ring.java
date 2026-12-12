package app.zerohour.android;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import java.time.*;
import java.time.format.DateTimeFormatter;

public final class Ring extends Activity {
 Palette colors;
 int id;
 TextView time;
 final Handler handler=new Handler(Looper.getMainLooper());
 final Runnable tick=new Runnable(){
  public void run(){
   if(!Signal.ringing(Ring.this,id)){finish();return;}
   time.setText(id==1?"00:00:00":LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
   handler.postDelayed(this,500);
  }
 };
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setGravity(17);v.setTextColor(color);
  v.setTypeface(Typeface.MONOSPACE,1);v.setMaxLines(1);
  v.setAutoSizeTextTypeUniformWithConfiguration(9,size,1,2);return v;
 }
 void control(LinearLayout panel,String name,String action,int bg){
  TextView v=label(name,18,bg==colors.alert?colors.bg:colors.fg);colors.surface(v,bg);
  v.setFocusable(true);v.setOnClickListener(x->{
   if(Signal.ringing(this,id))sendBroadcast(new android.content.Intent(this,Signal.class).setAction(action).putExtra("id",id));
   finish();
  });
  panel.addView(v,-1,dp(60));panel.addView(new View(this),1,dp(10));
 }
 @Override protected void onCreate(Bundle state){
  colors=Palette.current(this);
  if(colors==Palette.PAPER)setTheme(R.style.PaperApp);
  else if(colors==Palette.NOTHING)setTheme(R.style.NothingApp);
  super.onCreate(state);id=getIntent().getIntExtra("id",0);
  if(id==0){finish();return;}
  if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);}
  else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);
  sc.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  HexField panel=new HexField(this,id,true);
  panel.setOrientation(1);panel.setPadding(dp(22),dp(18),dp(22),dp(18));panel.setBackgroundColor(colors.bg);
  panel.addView(new Main.Mark(this,4,colors.alert),-1,dp(48));
  panel.addView(label(id==1?"TIMER COMPLETE":"ALARM ACTIVE",36,colors.alert),-1,dp(66));
  if(Signal.prefs(this).getBoolean("jp",true))panel.addView(label(id==1?"時間切れ":"警 報",22,colors.fg),-1,dp(38));
  time=label("",76,colors.fg);panel.addView(time,-1,dp(128));
  if(id!=1)control(panel,"SNOOZE   /   05:00","snooze",colors.panel);
  control(panel,"DISMISS","dismiss",colors.alert);
  panel.addView(new Main.Mark(this,4,colors.alert),-1,dp(48));
  sc.addView(panel);setContentView(sc);
 }
 @Override protected void onResume(){super.onResume();if(id!=0)handler.post(tick);}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
}
