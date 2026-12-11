package app.pulseclock.android;

import java.time.*;
import java.util.StringJoiner;

final class Repeat {
 // Monday is bit 0, Sunday is bit 6. Zero means once.
 static final String[] DAYS={"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
 static String label(int days){
  if(days==0)return "ONCE";
  if(days==127)return "EVERY DAY";
  if(days==31)return "WEEKDAYS";
  if(days==96)return "WEEKENDS";
  StringJoiner result=new StringJoiner(" ");
  for(int i=0;i<7;i++)if((days&(1<<i))!=0)result.add(DAYS[i].substring(0,3));
  return result.toString().toUpperCase(java.util.Locale.US);
 }
 static long next(int minute,int days,ZonedDateTime now){
  LocalTime time=LocalTime.of(minute/60,minute%60);
  for(int offset=0;offset<=7;offset++){
   LocalDate date=now.toLocalDate().plusDays(offset);
   int bit=1<<(date.getDayOfWeek().getValue()-1);
   if(days!=0&&(days&bit)==0)continue;
   ZonedDateTime at=date.atTime(time).atZone(now.getZone());
   if(at.isAfter(now))return at.toInstant().toEpochMilli();
  }
  throw new IllegalArgumentException("Invalid repeat days");
 }
 static long restore(int minute,int days,long due,boolean snoozed,boolean zoneChanged,ZonedDateTime now){
  if(due==0)return 0;
  if(!snoozed&&(zoneChanged||days!=0))return next(minute,days,now);
  if(due>now.toInstant().toEpochMilli())return due;
  return days==0?0:next(minute,days,now);
 }
}
