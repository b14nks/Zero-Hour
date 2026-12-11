package app.pulseclock.android;
import java.time.*;
public class RepeatTest {
 static final ZoneId NY=ZoneId.of("America/New_York");
 static ZonedDateTime at(String time){return LocalDateTime.parse(time).atZone(NY);}
 static long ms(String time){return at(time).toInstant().toEpochMilli();}
 static void check(long actual,long expected){
  if(actual!=expected)throw new AssertionError(actual+" != "+expected);
 }
 public static void main(String[] args){
  ZonedDateTime fri=at("2026-12-11T07:00");
  long monday=ms("2026-12-14T07:00");
  check(Repeat.next(420,0,fri),ms("2026-12-12T07:00"));
  check(Repeat.next(421,16,fri),ms("2026-12-11T07:01"));
  check(Repeat.next(420,16,fri),ms("2026-12-18T07:00"));
  check(Repeat.next(420,31,fri),monday);
  check(Repeat.next(420,96,fri),ms("2026-12-12T07:00"));
  check(Repeat.next(150,64,at("2026-03-07T12:00")),ms("2026-03-08T03:30"));
  check(Repeat.next(90,127,at("2026-11-01T01:30")),ms("2026-11-02T01:30"));
  check(Repeat.restore(420,31,0,false,true,fri),0);
  check(Repeat.restore(420,31,1,false,false,fri),monday);
  check(Repeat.restore(420,31,1,true,false,fri),monday);
  check(Repeat.restore(420,0,1,false,false,fri),0);
  long snooze=ms("2026-12-11T07:05");
  check(Repeat.restore(420,31,snooze,true,true,fri),snooze);
  check(Repeat.restore(420,31,snooze,false,true,fri),monday);
  for(int mask=1;mask<=127;mask++)for(int d=0;d<7;d++){
   ZonedDateTime now=fri.plusDays(d);
   int offset=1;
   while((mask & (1<<(now.plusDays(offset).getDayOfWeek().getValue()-1)))==0)offset++;
   check(Repeat.next(420,mask,now),now.plusDays(offset).toInstant().toEpochMilli());
  }
  System.out.println("All repeat schedules and restore checks passed");
 }
}
