package app.zerohour.android;

import android.app.Dialog;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import android.text.InputType;
import android.widget.*;

final class SunPanel extends Dialog implements LocationListener {
 static final int REQUEST=42;
 static final String COARSE=android.Manifest.permission.ACCESS_COARSE_LOCATION;
 final Main h;
 final DisplayPanel owner;
 final EditText lat,lon,query;
 final TextView find;
 int generation;
 final TextView status;
 final LocationManager manager;
 final Runnable timeout=()->failed("No fix. Try again or enter coordinates.");
 boolean waiting;

 SunPanel(DisplayPanel parent){
  super(parent.host,parent.colors.dialog);
  owner=parent;h=parent.host;
  manager=h.getSystemService(LocationManager.class);
  LinearLayout page=h.column();
  page.setPadding(h.dp(14),h.dp(10),h.dp(14),h.dp(12));
  h.fill(page,h.label("SUNRISE  /  SUNSET",19,h.colors.accent),44);
  h.fill(page,h.label("U.S. CITY + STATE  /  ZIP CODE",14,h.colors.secondary),30);
  LinearLayout search=h.row();
  query=new EditText(h);query.setSingleLine(true);
  query.setTextColor(h.colors.fg);query.setHintTextColor(h.colors.muted);
  query.setHint("Boston, MA or 02108");query.setTextSize(15);
  query.setContentDescription("US city and state or ZIP code");
  query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
  query.setOnEditorActionListener((v,action,event)->{lookup();return true;});
  h.flex(search,query);
  find=h.button("FIND",true,this::lookup);
  search.addView(find,h.dp(74),h.dp(48));
  h.fill(page,search,56);
  h.fill(page,h.label("Offline postal data • GeoNames CC BY 4.0",12,h.colors.muted),24);
  status=h.label("Coordinates rounded to 0.01°",14,h.colors.secondary);
  h.fill(page,status,36);
  h.fill(page,h.button("USE APPROXIMATE LOCATION",false,this::locate),52);
  h.fill(page,h.label("LATITUDE / LONGITUDE  •  − for S or W",13,h.colors.secondary),34);
  LinearLayout coords=h.row();
  lat=field(coords,"Latitude");lon=field(coords,"Longitude");
  h.fill(page,coords,54);
  h.fill(page,h.label("Saved on device • Update after travel",13,h.colors.muted),32);
  if(parent.sun!=null)showPoint(parent.sun);
  h.fill(page,h.button("RESET TO FIXED HOURS",false,()->finish(null)),50);
  LinearLayout bar=h.row();
  h.flex(bar,h.button("CANCEL",false,this::cancel));
  h.flex(bar,h.button("SET",true,this::submit));
  h.fill(page,bar,54);
  ScrollView scroll=new ScrollView(h);scroll.addView(page);
  setContentView(scroll);show();getWindow().setLayout(h.dp(Math.min(410,h.width()-16)),-2);
 }
 EditText field(LinearLayout page,String name){
  EditText e=new EditText(h);
  e.setHint(name);e.setContentDescription(name);
  e.setTextColor(h.colors.fg);e.setHintTextColor(h.colors.muted);
  e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
  h.flex(page,e);
  return e;
 }
 void showPoint(Solar s){
  lat.setText(Double.toString(s.lat));lon.setText(Double.toString(s.lon));
 }
 void lookup(){
  String text=query.getText().toString().trim();
  if(text.isEmpty()){status.setText("Enter a U.S. city and state or ZIP");return;}
  stop();
  int request=generation;
  find.setEnabled(false);status.setText("Searching offline…");
  new Thread(()->{
   try{
    Place place=Place.find(h.getResources().openRawResource(R.raw.places),text);
    h.handler.post(()->{
     if(request!=generation||!isShowing())return;
     find.setEnabled(true);
     if(!text.equals(query.getText().toString().trim())){
      status.setText("Tap Find to search again");return;
     }
     if(place==null){status.setText("No match • Try a five-digit ZIP or city, ST");return;}
     query.setText("");showPoint(place.point);
     status.setText(place.label+"  •  Tap Set");
    });
   }catch(java.io.IOException|android.content.res.Resources.NotFoundException e){
    h.handler.post(()->{if(request==generation)failed("Directory unavailable. Enter coordinates.");});
   }
  },"Postal lookup").start();
 }
 void submit(){
  if(!query.getText().toString().trim().isEmpty()){lookup();return;}
  try{
   finish(new Solar(Double.parseDouble(lat.getText().toString().replace(',','.')),
                    Double.parseDouble(lon.getText().toString().replace(',','.'))));
  }catch(IllegalArgumentException e){failed("Latitude ±90° • Longitude ±180°");}
 }
 void finish(Solar point){
  owner.sun=point;owner.refreshPreview();dismiss();
 }
 void locate(){
  stop();query.setText("");
  if(h.checkSelfPermission(COARSE)!=PackageManager.PERMISSION_GRANTED){
   h.requestPermissions(new String[]{COARSE},REQUEST);return;
  }
  try{
   String provider=Build.VERSION.SDK_INT>=31&&manager.isProviderEnabled("fused")?"fused":"network";
   if(!manager.isProviderEnabled(provider)){failed("Enable location or enter coordinates.");return;}
   status.setText("Finding approximate location…");
   waiting=true;
   manager.requestLocationUpdates(provider,0,0,this,Looper.getMainLooper());
   h.handler.postDelayed(timeout,20000);
  }catch(SecurityException|IllegalArgumentException e){failed("Unavailable. Enter coordinates below.");}
 }
 public void onLocationChanged(Location location){
  if(!waiting)return;
  stop();showPoint(new Solar(location.getLatitude(),location.getLongitude()));
  status.setText("Location found • Tap Set, then Apply");
 }
 public void onProviderEnabled(String provider){}
 public void onProviderDisabled(String provider){failed("Location disabled. Enter coordinates.");}
 public void onStatusChanged(String provider,int state,Bundle extras){}
 void failed(String message){stop();status.setText(message);}
 void stop(){
  generation++;find.setEnabled(true);
  h.handler.removeCallbacks(timeout);
  if(waiting){
   waiting=false;
   try{manager.removeUpdates(this);}catch(SecurityException ignored){}
  }
 }
 @Override protected void onStop(){stop();super.onStop();}
}
