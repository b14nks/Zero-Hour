package app.pulseclock.android;

public final class LapStatsTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  check(new LapStats("").values.length==0);
  LapStats equal=new LapStats("#2   00:00:20.00\n#1   00:00:10.00\n");
  check(equal.sync==100&&equal.offset(1)==0);
  LapStats different=new LapStats("#3   00:01:00.00\n#2   00:00:40.00\n#1   00:00:15.00\n");
  check(different.values[1]==25000&&different.mean==20000);
  check(different.offset(0)==-1&&different.offset(1)==1&&different.offset(2)==0);
  check(Math.abs(different.sync-83.33333)<0.001);
  check(new LapStats("#1   01:00:00.01").values[0]==3600010);
  check(Double.isFinite(new LapStats("#1   00:00:00.00").sync));
  System.out.println("Lap duration, phase and consistency tests passed");
 }
}
