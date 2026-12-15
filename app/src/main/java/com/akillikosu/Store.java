package com.akillikosu;
import android.content.*;import org.json.*;import java.time.*;
final class Store {
 static SharedPreferences p(Context c){return c.getSharedPreferences("local",0);}
 static JSONObject day(Context c,LocalDate d){try{return new JSONObject(p(c).getString("day_"+d,"{}"));}catch(Exception e){throw new IllegalStateException(e);}}
 static void save(Context c,LocalDate d,JSONObject j){p(c).edit().putString("day_"+d,j.toString()).apply();}
 static JSONObject obj(Object... a){JSONObject j=new JSONObject();try{for(int i=0;i<a.length;i+=2)j.put((String)a[i],a[i+1]);}catch(JSONException e){throw new IllegalArgumentException(e);}return j;}
 static LocalDate last(Context c){LocalDate last=null;for(String k:p(c).getAll().keySet())if(k.startsWith("day_")){LocalDate d=LocalDate.parse(k.substring(4));if(day(c,d).optString("status").equals("Tamamlandı")&&!day(c,d).optString("kind").equals("Dinlenme")&&(last==null||d.isAfter(last)))last=d;}return last;}
}
