package app.zerohour.android;

import java.time.*;

public class SolarTest {
 static boolean day(Solar s,long minute){
  int phase=s.phase(minute);
  if(phase<0||phase>=1440)throw new AssertionError(phase);
  return phase>=360&&phase<1080;
 }
 static void check(Solar s,String date,String zone,int rise,int set){
  ZonedDateTime midnight=LocalDate.parse(date).atStartOfDay(ZoneId.of(zone));
  int dawn=-1,dusk=-1;
  for(int m=0;m<1440;m++){
   long now=midnight.plusMinutes(m).toEpochSecond()/60;
   if(day(s,now)!=day(s,now-1)){
    int local=midnight.plusMinutes(m).toLocalTime().toSecondOfDay()/60;
    if(day(s,now))dawn=local;else dusk=local;
   }
  }
  System.out.println(zone+" "+date+" "+dawn+" "+dusk);
  if(Math.abs(dawn-rise)>3||Math.abs(dusk-set)>3)throw new AssertionError();
 }
 public static void main(String[] args){
  Solar ny=new Solar(40.71,-74.01);
  check(ny,"2026-06-21","America/New_York",325,1231);
  check(ny,"2026-12-21","America/New_York",436,992);
  check(new Solar(-33.87,151.21),"2026-12-21","Australia/Sydney",341,1206);
  Solar arctic=new Solar(78,15);
  for(int m=0;m<1440;m++){
   if(!day(arctic,Instant.parse("2026-06-21T00:00:00Z").getEpochSecond()/60+m)
     ||day(arctic,Instant.parse("2026-12-21T00:00:00Z").getEpochSecond()/60+m))throw new AssertionError();
  }
 }
}
