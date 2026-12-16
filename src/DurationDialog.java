package app.zerohour.android;

import android.app.Dialog;
import android.widget.*;

final class DurationDialog extends Dialog {
 final NumberPicker[] fields=new NumberPicker[3];
 DurationDialog(Main h,long seconds){
  super(h,h.colors.dialog);
  LinearLayout panel=h.column(),row=h.row(),actions=h.row();
  panel.setPadding(h.dp(12),h.dp(8),h.dp(12),h.dp(12));
  h.fill(panel,h.label("TIMER   /   DURATION",21,h.colors.accent),42);
  ScrollView scroll=new ScrollView(h);
  scroll.addView(row);
  panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
  String[] units={"Hours","Minutes","Seconds"};
  for(int i=0;i<3;i++){
   LinearLayout column=h.column();
   NumberPicker n=fields[i]=new NumberPicker(getContext());
   n.setMaxValue(i==0?99:59);
   n.setValue((int)(i==0?seconds/3600:i==1?seconds/60%60:seconds%60));
   n.setId(android.view.View.generateViewId());
   TextView label=h.label(units[i],15,h.colors.accent);
   label.setLabelFor(n.getId());
   h.fill(column,label,32);
   column.addView(n,-1,-2);
   column.setPadding(h.dp(3),0,h.dp(3),h.dp(6));
   row.addView(column,new LinearLayout.LayoutParams(0,-2,1));
  }
  Screen.wheels(h,row);
  TextView cancel=h.button("Cancel",false,this::cancel);
  Screen.secondary(h,cancel);h.flex(actions,cancel);
  h.flex(actions,h.button("Set",true,()->{h.duration(seconds()*1000L);dismiss();}));
  h.fill(panel,actions,52);
  setOnDismissListener(d->{if(h.durationDialog==this)h.durationDialog=null;});
  Screen.popup(h,this,panel,420);
 }
 long seconds(){
  for(NumberPicker n:fields)n.clearFocus();
  return fields[0].getValue()*3600L+fields[1].getValue()*60+fields[2].getValue();
 }
}
