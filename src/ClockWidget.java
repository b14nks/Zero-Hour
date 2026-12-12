package app.pulseclock.android;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

public final class ClockWidget extends AppWidgetProvider {
 @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){
  RemoteViews clock=new RemoteViews(context.getPackageName(),R.layout.clock_widget);
  clock.setOnClickPendingIntent(R.id.widget_root,Signal.open(context));
  manager.updateAppWidget(ids,clock);
 }
}
