package app.zerohour.android;

import static java.lang.Math.*;

final class Solar {
 final double lat,lon;
 Solar(double latitude,double longitude){
  if(!(abs(latitude)<=90 && abs(longitude)<=180))throw new IllegalArgumentException();
  lat=round(latitude*100)/100.0;
  lon=round(longitude*100)/100.0;
 }

 // US Naval Observatory solar coordinates, https://aa.usno.navy.mil/faq/sun_approx
 // Map physical daylight and darkness onto the artist's two 720-minute arcs.
 int phase(long epochMinute){
  double days=epochMinute/1440.0-10957.5;
  double g=toRadians(357.529+.98560028*days);
  double q=280.459+.98564736*days;
  double lambda=toRadians(q+1.915*sin(g)+.020*sin(2*g));
  double tilt=toRadians(23.439-.00000036*days);
  double ra=toDegrees(atan2(cos(tilt)*sin(lambda),cos(lambda)));
  double dec=asin(sin(tilt)*sin(lambda));
  double angle=IEEEremainder(floorMod(epochMinute,1440L)/4.0-180+lon+q-ra,360);
  // Standard apparent sunrise/sunset includes refraction and the solar radius.
  double phi=toRadians(lat);
  double limit=(sin(toRadians(-.833))-sin(phi)*sin(dec))/(cos(phi)*cos(dec));
  if(limit<=-1)return 720; // midnight sun
  if(limit>=1)return 0; // polar night
  double half=toDegrees(acos(limit));
  if(angle>=-half&&angle<half)
   return 360+min(719,(int)(360*(1+angle/half)));
  double fromMidnight=angle<0?angle+180:angle-180;
  return floorMod((int)floor(360*fromMidnight/(180-half)),1440);
 }
}
