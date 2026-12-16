package app.zerohour.android;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import static app.zerohour.android.Signal.*;

public class Main extends Activity {
 Palette colors;
 final String[] names={"CLOCK","ALARM","STOPWATCH","TIMER"};
 SharedPreferences p;
 LinearLayout body,nav;
 TextView digits,date,status,indicator,mode,nextAlarm;
 static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("EEE   /   dd MMM yyyy",Locale.US);
 static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("HH:mm:ss");
 static final DateTimeFormatter OFFSET=DateTimeFormatter.ofPattern("OOOO",Locale.US);
 ZonedDateTime lastClock;
 boolean alarmChanged;
 Console scope;
 DisplayPanel settings;
 int tab;
 Handler handler=new Handler(Looper.getMainLooper());
 int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 int width(){return getResources().getConfiguration().screenWidthDp;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(17);return l;}
 LinearLayout column(){LinearLayout l=row();l.setOrientation(1);return l;}
 void fill(LinearLayout l,View v,int height){l.addView(v,-1,dp(height));}
 void flex(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(l.getOrientation()==1?-1:0,l.getOrientation()==1?0:-1,1));}
 TextView label(String text,float size,int color){
  TextView v=new TextView(this);v.setGravity(17);v.setTypeface(colors.font(),1);v.setTextSize(size);
  v.setTextColor(color);v.setText(text);v.setSingleLine();v.setHorizontallyScrolling(false);v.setIncludeFontPadding(false);
  v.setAutoSizeTextTypeUniformWithConfiguration(8,(int)size,1,2);return v;
 }
 TextView button(String title,boolean hot,Runnable run){
  TextView v=label(title,16,hot?colors.bg:colors.fg);colors.surface(v,hot?colors.accent:colors.panel);
  v.setSoundEffectsEnabled(p.getBoolean("effects",false));v.setOnClickListener(x->run.run());v.setFocusable(true);return v;
 }
 void controls(String a,Runnable first,String b,Runnable second){
  LinearLayout bar=row();flex(bar,button(a,false,first));bar.addView(new View(this),dp(8),1);
  flex(bar,button(b,true,second));fill(body,bar,54);
 }
 protected void onCreate(Bundle state){
  colors=Palette.current(this);
  if(colors.app!=0)setTheme(colors.app);
  super.onCreate(state);p=prefs(this);channel(this);
  if(state!=null)tab=state.getInt("tab");
  else if("alarms".equals(getIntent().getAction()))tab=1;
  else if("timers".equals(getIntent().getAction()))tab=3;
  LinearLayout root=column();if(colors==Palette.AERO)root.setBackground(new Aero.Sky());else root.setBackgroundColor(colors.bg);
  root.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
  });
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|
   (colors.light()?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
  LinearLayout header=column();header.setPadding(dp(18),dp(8),dp(18),0);
  LinearLayout head=row();
  TextView name=label("ZEROHOUR /",21,colors.accent);
  name.setAutoSizeTextTypeUniformWithConfiguration(dp(8),dp(21),1,0);
  name.setHorizontallyScrolling(false);name.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
  flex(head,name);
  indicator=new TextView(this);
  indicator.setTypeface(colors.font(),Typeface.BOLD);
  indicator.setTextColor(colors.accent);
  indicator.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
   Math.min(dp(26),android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,21,getResources().getDisplayMetrics())));
  indicator.setMaxLines(1);indicator.setHorizontallyScrolling(false);
  indicator.setGravity(Gravity.CENTER);indicator.setPadding(dp(5),0,dp(5),0);
  int reserve=(int)Math.ceil(indicator.getPaint().measureText("00"))+dp(12);
  head.addView(indicator,reserve,dp(43));
  TextView gear=button("⚙",false,()->settings=new DisplayPanel(this));
  gear.setTextColor(colors.accent);gear.setBackgroundColor(colors.bg);gear.setContentDescription("Display settings");
  if(colors==Palette.AERO){Aero.glass(gear,Aero.AQUA,24);gear.setTextColor(colors.fg);}
  gear.setAutoSizeTextTypeUniformWithConfiguration(14,25,1,1);
  head.addView(gear,dp(48),dp(48));
  mode=label("",14,colors.accent);mode.setGravity(21);
  mode.setAutoSizeTextTypeUniformWithConfiguration(dp(8),dp(16),1,0);
  mode.setHorizontallyScrolling(false);flex(head,mode);
  if(colors==Palette.AERO)head.setPadding(dp(4),0,dp(4),0);
  fill(header,head,48);View line=new View(this);line.setBackgroundColor(colors.flatEva()?colors.line:colors.accent);if(colors!=Palette.AERO)fill(header,line,colors.flatEva()?1:2);
  fill(root,header,58);
  body=column();body.setPadding(dp(18),0,dp(18),dp(12));
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(body);
  flex(root,scroll);nav=row();fill(root,nav,70);setContentView(root);show();
  if(state!=null&&state.containsKey("minute"))
   editor=new AlarmEditor(this,state.getInt("minute"),state.getBoolean("first"),state);
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("tab",tab);if(editor!=null)editor.store(b);}
 protected void onDestroy(){if(settings!=null)settings.dismiss();if(editor!=null){if(editor.sounds!=null)editor.sounds.dismiss();editor.dialog.dismiss();}super.onDestroy();}
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request==AlarmEditor.PICK&&result==RESULT_OK&&data!=null&&editor!=null&&!editor.choosingTime)
   editor.result(data);
 }
 @Override protected void onNewIntent(Intent i){
  super.onNewIntent(i);
  if("alarms".equals(i.getAction())){tab=1;show();}
  else if("timers".equals(i.getAction())){tab=3;show();}
 }
 final SharedPreferences.OnSharedPreferenceChangeListener change=(prefs,key)->{
  if(KrnlThemeReceiver.PRESET.equals(key)||KrnlLandscapeReceiver.SCENE.equals(key))
   handler.post(this::refreshSharedAppearance);
  if(key==null||key.startsWith("due")||"alarms".equals(key))alarmChanged=true;
  if("alertEvent".equals(key)){
   int id=prefs.getInt("alertId",0);
   if(Signal.ringing(this,id))startActivity(Signal.screen(this,id));
   if(tab==1)handler.post(this::show);
  }
  if(key!=null&&(key.startsWith("due")||key.equals("dismissEvent"))&&tab==1)handler.post(this::show);
 };
 // Wait for open editors to finish before recreating the activity with a new palette.
 Landscape displayedScene;
 void refreshSharedAppearance(){
  if(isFinishing()||isDestroyed()||!hasWindowFocus())return;
  if(Palette.current(this)!=colors)recreate();
  else if(tab==0&&Landscape.current(this)!=displayedScene)show();
 }
 @Override public void onWindowFocusChanged(boolean focused){
  super.onWindowFocusChanged(focused);
  if(focused&&p!=null)refreshSharedAppearance();
 }
 protected void onResume(){super.onResume();p.registerOnSharedPreferenceChangeListener(change);show();handler.post(tick);}
 protected void onPause(){if(settings!=null&&settings.sunPanel!=null)settings.sunPanel.stop();p.unregisterOnSharedPreferenceChangeListener(change);handler.removeCallbacks(tick);if(editor!=null&&editor.sounds!=null)editor.sounds.stopPreview();super.onPause();}
 boolean ready(){
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED){
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return false;
  }
  if(!notes(this).areNotificationsEnabled()||notes(this).getNotificationChannel(CHANNEL).getImportance()==0){
   startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,CHANNEL));return false;
  }
  if(Build.VERSION.SDK_INT>=31&&!manager(this).canScheduleExactAlarms()){
   startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,android.net.Uri.parse("package:"+getPackageName())));return false;
  }
  return true;
 }
 public void onRequestPermissionsResult(int code,String[] permissions,int[] results){
  super.onRequestPermissionsResult(code,permissions,results);
  if(code==SunPanel.REQUEST){
   if(settings!=null&&settings.sunPanel!=null&&settings.sunPanel.isShowing()){
    if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)settings.sunPanel.locate();
    else settings.sunPanel.failed("Permission denied. Enter coordinates.");
   }
   return;
  }
  Toast.makeText(this,results.length>0&&results[0]==0?"Alerts enabled. Tap again to schedule.":"Enable notifications in Settings for alarms and timers.",Toast.LENGTH_LONG).show();
 }
 void show(){
  body.removeAllViews();nav.removeAllViews();scope=null;
  lastClock=null;
  digits=status=nextAlarm=null;
  indicator.setText("0"+(tab+1));
  mode.setText(names[tab]);
  if(tab==0)((ScrollView)body.getParent()).scrollTo(0,0);
  for(int i=0;i<4;i++){
   int k=i;boolean on=i==tab;LinearLayout item=column();colors.surface(item,on?colors.accent:colors.panel);
   int color=on?colors.bg:colors.muted;
   if(colors==Palette.AERO)color=on?Aero.GREEN:colors.fg;
   fill(item,new Mark(this,i,color),34);fill(item,label(names[i],12,color),20);
   item.setSoundEffectsEnabled(p.getBoolean("effects",false));item.setSelected(on);item.setFocusable(true);item.setOnClickListener(v->{tab=k;show();((ScrollView)body.getParent()).scrollTo(0,0);});flex(nav,item);
   if((colors.flatEva()||colors==Palette.AERO)&&i>0)((LinearLayout.LayoutParams)item.getLayoutParams()).setMarginStart(dp(4));
  }
  if(colors==Palette.AERO)nav.setPadding(dp(5),dp(4),dp(5),dp(4));
  date=label("",16,colors==Palette.AERO?colors.fg:colors.secondary);fill(body,date,48);
  if(tab==0){
   Landscape scene=displayedScene=Landscape.current(this);
   if(scene!=Landscape.NONE){
    Landscape.Banner banner=new Landscape.Banner(this,scene,colors);
    int height=Math.min(102,(width()-36)/4);
    if(colors==Palette.AERO&&scene==Landscape.MOUNTAINS&&width()>444)
     body.addView(banner,dp(height*4),dp(height));
    else fill(body,banner,height);
   }
  }
  if(tab==1)alarmScreen();
  else{
   scope=new Console(this);
   flex(body,scope);
   if(tab==2){
    digits=label("",110,colors.fg);
    if(colors.flatEva()||colors==Palette.AERO)ThemedDigits.styleTime(digits);
    else digits.setTypeface(Typeface.create("sans-serif-condensed",1));
    if(colors==Palette.AERO)digits.setTextColor(Aero.CLOCK);
    fill(body,digits,Math.min(104,width()/4));
   }
   status=label("",14,colors.accent);
   fill(body,status,40);
   if(tab==0){
    nextAlarm=button("",false,()->{tab=1;show();});nextAlarm.setTextColor(colors.secondary);
    fill(body,nextAlarm,50);
   }else if(tab==2)watchScreen();
   else timerScreen();
  }
  update();
 }
 long get(String key){return p.getLong(key,0);}
 long now(){return SystemClock.elapsedRealtime();}
 long elapsed(){return get("saved")+(get("since")==0?0:Math.max(0,now()-get("since")));}
 long remaining(){return get("due1")==0?p.getLong("left",p.getLong("duration",300000)):Math.max(0,get("due1")-now());}
 String fmt(long ms){
  long s=ms/1000;return String.format(Locale.US,"%02d:%02d:%02d",s/3600,s/60%60,s%60);
 }
 String lap(long ms){return fmt(ms)+String.format(Locale.US,".%02d",ms/10%100);}
 void watchScreen(){
  boolean running=get("since")!=0;
  String laps=p.getString("laps","");
  if(!laps.isEmpty()){
   ScrollView list=new ScrollView(this);TextView v=new TextView(this);v.setTypeface(colors.font());v.setTextColor(colors.secondary);v.setGravity(17);StringBuilder splits=new StringBuilder();
   long[] values=scope.laps.values;
   for(int j=values.length-1;j>=0;j--)splits.append("#").append(j+1).append("   ").append(lap(values[j])).append(String.format(Locale.US,"   %+.2fs%n",(values[j]-scope.laps.mean)/1000));
   v.setText(splits);list.addView(v);fill(body,list,88);
  }
  controls(running?"LAP":"RESET",()->{
   if(running)p.edit().putString("laps","#"+(get("count")+1)+"   "+lap(elapsed())+"\n"+laps).putLong("count",get("count")+1).apply();
   else p.edit().remove("laps").remove("count").remove("saved").apply();
   show();
  },running?"PAUSE":elapsed()>0?"RESUME":"START",()->{
   if(running)p.edit().putLong("saved",elapsed()).remove("since").apply();
   else p.edit().putLong("since",now()).apply();show();
  });
 }
 void duration(long ms){
  if(ms<=0)return;
  p.edit().putLong("duration",ms).remove("left").apply();show();
 }
 void timerScreen(){
  boolean running=get("due1")!=0;
  if(!running){
   LinearLayout presets=row();
   for(int m:new int[]{1,5,15,30})flex(presets,button(m+" MIN",false,()->duration(m*60000)));
   fill(body,presets,48);fill(body,new View(this),8);
   scope.setOnClickListener(v->chooseDuration());
  }
  controls(running||p.contains("left")?"RESET":"SET TIME",()->{
   if(!running&&!p.contains("left"))chooseDuration();
   else{schedule(this,1,0);p.edit().remove("left").remove("end").apply();show();}
  },running?"PAUSE":p.contains("left")?"RESUME":"START",()->{
   long left=remaining();
   if(running){
    schedule(this,1,0);p.edit().putLong("left",Math.max(1000,left)).remove("end").apply();
   }else{
    if(!ready())return;
    startTimer(this,left,false);
   }
   show();
  });
 }
 void chooseDuration(){
  LinearLayout l=row();NumberPicker[] fields=new NumberPicker[3];
  long value=remaining()/1000;
  for(int i=0;i<3;i++){
   NumberPicker n=fields[i]=new NumberPicker(this);n.setMaxValue(i==0?99:59);
   n.setValue((int)(i==0?value/3600:i==1?value/60%60:value%60));l.addView(n);
   l.addView(label(new String[]{" h "," m "," s "}[i],16,colors.accent));
  }
  new AlertDialog.Builder(this).setTitle("Timer duration").setView(l).setNegativeButton("Cancel",null)
   .setPositiveButton("Set",(dialog,w)->{l.clearFocus();duration(1000L*(fields[0].getValue()*3600+fields[1].getValue()*60+fields[2].getValue()));}).show();
 }
 AlarmEditor editor;
 void repeatDialog(int minute){editor=new AlarmEditor(this,minute,false,null);}
 void saveAlarm(int minute,int mask,String tone){
  int id=minute+10;
  Set<String> keys=alarms(this);
  keys.add(String.format(Locale.US,"%04d",minute));
  p.edit().putStringSet("alarms",keys).putInt("days"+id,mask).putString(AlarmTone.key(minute),tone).apply();
  notes(this).cancel(id);
  arm(this,id,true);
  show();
 }
 LocalDate listDate;
 void alarmScreen(){
  listDate=LocalDate.now();
  Set<String> keys=alarms(this);
  java.util.Set<Integer> live=new HashSet<>();
  for(android.service.notification.StatusBarNotification n:notes(this).getActiveNotifications())live.add(n.getId());
  date.setText("FIELD MONITOR   /   "+keys.size()+(p.getBoolean("jp",true)?"   絶対領域":""));
  LinearLayout list=column();list.setGravity(48);
  if(keys.isEmpty()){
   fill(list,new Mark(this,1,colors.accent),130);fill(list,label("NO ALARMS SET",22,colors.fg),50);
   fill(list,label("Set once or repeat on selected days",14,colors.muted),36);
  }
  for(String key:keys){
   int minute=Integer.parseInt(key),id=minute+10;long due=get("due"+id);
   boolean ringing=live.contains(id);
   LinearLayout r=new HexField(this,id,ringing);TextView time=label(LocalTime.of(minute/60,minute%60).toString(),42,due>0?colors.fg:colors.muted);
   if(colors.flatEva()||colors==Palette.AERO)ThemedDigits.styleTime(time);
   LinearLayout edit=column();
   String repeat=Repeat.label(days(this,id));
   fill(edit,time,48);
   fill(edit,label(repeat,13,due>0?colors.secondary:colors.muted),20);
   edit.setContentDescription("Edit sound and repeat days for "+time.getText()+", "+repeat);
   edit.setFocusable(true);
   edit.setOnClickListener(v->{if(ready())repeatDialog(minute);});
   flex(r,edit);
   r.addView(button(ringing?"RINGING":due==0?"OFF":p.getBoolean("snooze"+id,false)?"SNOOZED":when(due),due>0,()->{
    if(ringing){startActivity(Signal.screen(this,id));return;}
    if(due==0&&!ready())return;
    notes(this).cancel(id);arm(this,id,due==0);show();
   }),dp(106),dp(48));
   r.addView(button("×",false,()->{
    arm(this,id,false);notes(this).cancel(id);keys.remove(key);
    p.edit().remove("days"+id).remove(AlarmTone.key(minute)).putStringSet("alarms",keys).apply();show();
   }),dp(48),dp(48));r.getChildAt(2).setContentDescription("Delete "+time.getText());
   if(ringing||p.getBoolean("snooze"+id,false))colors.surface(r.getChildAt(1),ringing?colors.alert:colors.secondary);
   if(colors==Palette.AERO)colors.surface(r,colors.panel);
   fill(list,r,96);
  }
  ScrollView sc=new ScrollView(this);sc.addView(list);sc.setMinimumHeight(dp(240));flex(body,sc);
  if(!keys.isEmpty())fill(body,label("Tap a time for sound and repeat days",13,colors.muted),34);
  fill(body,button("+  ADD ALARM",true,()->{
   if(!ready())return;
   LocalTime t=LocalTime.now().plusMinutes(1);
   editor=new AlarmEditor(this,t.getHour()*60+t.getMinute(),true,null);
  }),54);
 }
 ZonedDateTime local(long t){return Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault());}
 String when(long t){
  LocalDate d=local(t).toLocalDate(),today=LocalDate.now();
  if(d.equals(today))return "TODAY";
  if(d.equals(today.plusDays(1)))return "TOMORROW";
  return d.format(DateTimeFormatter.ofPattern("EEE d",Locale.US)).toUpperCase(Locale.US);
 }
 boolean active;

 Runnable tick=new Runnable(){public void run(){
  if((tab==1&&!LocalDate.now().equals(listDate))||active!=(get("due1")>0))show();
  else update();
  boolean fast=tab==2&&get("since")>0||tab==3&&active&&remaining()<60000&&p.getBoolean("hundredths",true);
  handler.postDelayed(this,fast?32:tab==0&&scope.motion&&scope.face!=2?90:250);
 }};
 void updateClock(){
  ZonedDateTime now=ZonedDateTime.now();
  boolean calendarChanged=lastClock==null||!now.toLocalDate().equals(lastClock.toLocalDate())
      ||!now.getZone().equals(lastClock.getZone())||!now.getOffset().equals(lastClock.getOffset());
  if(calendarChanged){
   date.setText(now.format(DATE).toUpperCase(Locale.US));
   status.setText("LOCAL   //   "+now.format(OFFSET));
  }
  if(calendarChanged||alarmChanged){
   int id=nearestAlarm(p);
   long due=get("due"+id);
   nextAlarm.setText(id==0?"NO ALARMS  /  + ADD":
      "NEXT ALARM   "+when(due)+"   "+local(due).format(DateTimeFormatter.ofPattern("HH:mm")));
   alarmChanged=false;
  }
  if(calendarChanged||now.toEpochSecond()!=lastClock.toEpochSecond())
   scope.setContentDescription(now.format(TIME));
  lastClock=now;
 }
 void update(){
  active=get("due1")>0;
  if(tab==1)return;
  if(tab==0){
   updateClock();
  }else if(tab==2){
   date.setText(get("since")!=0?"●  RUNNING":elapsed()>0?"PAUSED":"READY");
   digits.setText(lap(elapsed()));status.setText("LAPS   /   "+get("count"));
  }else{
   date.setText(active?"●  COUNTDOWN":p.contains("left")?"PAUSED":"DURATION");
   scope.setContentDescription("Timer "+fmt(remaining()+999));status.setText(active?"ENDS   /   "+local(get("end")).format(TIME):remaining()>3599000?"HRS     MIN     SEC":"MIN     SEC");
  }
  scope.invalidate();
 }
 static class Mark extends View{
  int kind,color;Mark(Context c,int k,int col){super(c);kind=k;color=col;}
  protected void onDraw(Canvas c){
   float unit=Math.min(getWidth()/60f,getHeight()/32f);
   if(kind<4)unit=getHeight()/34f;
   c.translate(getWidth()/2f,getHeight()/2f);c.scale(unit,unit);
   Paint b=new Paint(1);b.setColor(color);b.setStrokeWidth(2);b.setStyle(Paint.Style.STROKE);
   if(kind==4){b.setStrokeWidth(5);for(int i=-24;i<24;i+=9)c.drawLine(i-4,8,i+4,-8,b);return;}
   if(kind==3){c.drawLines(new float[]{-9,-10,9,-10,-9,10,9,10,-7,-10,-7,-6,7,-10,7,-6,-7,10,-7,6,7,10,7,6,-7,-6,7,6,7,-6,-7,6},b);return;}
   if(kind==1)c.drawLines(new float[]{-12,-6,-7,-11,12,-6,7,-11,-5,9,-8,12,5,9,8,12},b);
   if(kind==2){c.drawLine(-4,-12,4,-12,b);c.drawLine(0,-12,0,-8,b);c.drawLine(7,-5,10,-8,b);}
   c.translate(0,kind==0?0:2);c.drawCircle(0,0,kind==0?10:9,b);c.drawLine(0,-6,0,0,b);c.drawLine(0,0,5,2,b);
  }
 }
}
