package app.zerohour.android;

import java.io.*;
import java.text.Normalizer;
import java.util.Locale;

final class Place {
 final String label;
 final Solar point;
 Place(String[] parts){
  label=parts[1];
  point=new Solar(Double.parseDouble(parts[2]),Double.parseDouble(parts[3]));
 }
 static Place find(InputStream data,String query)throws IOException{
  try(BufferedReader in=new BufferedReader(new InputStreamReader(data,"UTF-8"))){
   String value=query.trim().toLowerCase(Locale.US);
   if(value.matches("[0-9]{5}-[0-9]{4}"))value=value.substring(0,5);
   String key=Normalizer.normalize(value,Normalizer.Form.NFD).replaceAll("[^a-z0-9]","");
   if(key.isEmpty())return null;
   boolean mapped=false;
   String line;
   while((line=in.readLine())!=null){
    if(line.startsWith("@")){
     String[] state=line.substring(1).split(" ");
     if(!mapped&&key.endsWith(state[0])&&key.length()>state[0].length()){
      key=key.substring(0,key.length()-state[0].length())+state[1];
      mapped=true;
     }
     continue;
    }
    if(line.startsWith(key)&&line.charAt(key.length())=='\t')return new Place(line.split("\t"));
    if(line.compareTo(key)>0)break;
   }
  }
  return null;
 }
}
