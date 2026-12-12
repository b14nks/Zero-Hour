package app.pulseclock.android;

final class LapStats {
 final long[] values;
 final double mean,sync,range;
 LapStats(String history){
  String[] lines=history.isEmpty()?new String[0]:history.trim().split("\n");
  values=new long[lines.length];
  long last=0;
  for(int j=0;j<values.length;j++){
   String row=lines[lines.length-1-j];
   String[] t=row.substring(row.lastIndexOf(' ')+1).split("[:.]");
   long total=((Long.parseLong(t[0])*60+Long.parseLong(t[1]))*60+Long.parseLong(t[2]))*1000+Long.parseLong(t[3])*10;
   values[j]=total-last;last=total;
  }
  mean=last/(double)Math.max(1,values.length);
  double max=1,sum=0;
  for(long lap:values){max=Math.max(max,Math.abs(lap-mean));sum+=Math.abs(lap-mean);}
  range=max;sync=last==0?0:100*Math.max(0,1-sum/last);
 }
 float offset(int i){return (float)((values[i]-mean)/range);}
}
