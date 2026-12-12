package app.zerohour.android;

import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import java.time.*;
import java.time.format.DateTimeFormatter;

public final class AlarmWidget extends AppWidgetProvider {
 static void refresh(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  if(m==null)return;
  int[] ids=m.getAppWidgetIds(new ComponentName(c,AlarmWidget.class));
  if(ids.length>0)new AlarmWidget().onUpdate(c,m,ids);
 }
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){
  Palette colors=Palette.current(c);
  SharedPreferences p=Signal.prefs(c);long nearest=Long.MAX_VALUE;boolean snooze=false;
  for(String key:Signal.alarms(c)){
   int id=Integer.parseInt(key)+10;long due=p.getLong("due"+id,0);
   if(due>0&&due<nearest){nearest=due;snooze=p.getBoolean("snooze"+id,false);}
  }
  boolean armed=nearest!=Long.MAX_VALUE;
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.alarm_widget);
  v.setInt(R.id.alarm_root,"setBackgroundResource",colors.frame);
  v.setTextColor(R.id.next_time,colors.fg);
  v.setTextColor(R.id.state,colors.secondary);
  Bitmap image=Bitmap.createBitmap(480,160,Bitmap.Config.ARGB_8888);
  HexField.draw(new Canvas(image),480,160,24,armed?snooze?colors.secondary:colors.accent:colors.muted,armed?1:0,false,new Paint(1),new Path());
  v.setImageViewBitmap(R.id.field,image);
  v.setTextViewText(R.id.state,snooze?"SNOOZED":"NEXT ALARM");
  v.setTextViewText(R.id.next_time,armed?Instant.ofEpochMilli(nearest).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEE HH:mm")):"OFF");
  v.setOnClickPendingIntent(R.id.alarm_root,android.app.PendingIntent.getActivity(c,77,new Intent(c,Main.class).setAction("alarms"),Signal.FLAGS));
  m.updateAppWidget(ids,v);
 }
}
