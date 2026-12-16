package app.zerohour.android;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

public final class ClockWidget extends AppWidgetProvider {
 static void refresh(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  if(m==null)return;
  int[] ids=m.getAppWidgetIds(new android.content.ComponentName(c,ClockWidget.class));
  if(ids.length>0)new ClockWidget().onUpdate(c,m,ids);
 }
 @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){
  Palette colors=Palette.current(context);
  RemoteViews clock=new RemoteViews(context.getPackageName(),(colors.flatEva()||colors==Palette.AERO)?R.layout.flat_clock_widget:R.layout.clock_widget);
  clock.setInt(R.id.widget_root,"setBackgroundResource",colors.frame);
  clock.setInt(R.id.widget_stripe,"setBackgroundColor",colors.accent);
  clock.setTextColor(R.id.widget_time,colors.fg);
  clock.setOnClickPendingIntent(R.id.widget_root,Signal.open(context));
  manager.updateAppWidget(ids,clock);
 }
}
