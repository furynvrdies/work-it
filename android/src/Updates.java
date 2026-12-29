package com.furynvrdies.workit;
import android.app.*;
import android.content.*;

import android.net.Uri;
import android.os.*;

import android.widget.Toast;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;
import java.io.*;


import org.json.JSONObject;

public final class Updates {
 private static final String BASE="https://furynvrdies.github.io/work-it/";
 private Activity activity;
 private boolean busy,active;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable poll=()->check();


 Updates(Activity a){activity=a;}
 void pause(){active=false;handler.removeCallbacks(poll);}
 void resume(){
  active=true;
  check();
 }
 private void check(){
  handler.removeCallbacks(poll);
  handler.postDelayed(poll,900000);
  if(busy)return;
  busy=true;
  new Thread(()->{
   try{
    ByteArrayOutputStream body=new ByteArrayOutputStream();
    fetch("fury-version.json",body,4096);
    JSONObject data=new JSONObject(body.toString("UTF-8"));
    int code=data.getInt("code");
    int current=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionCode;
    if(code<=current||!data.getString("version").matches("[0-9]+\\.[0-9]+\\.[0-9]+")||
      activity.getPreferences(0).getLong("later"+code,0)>System.currentTimeMillis())throw new IOException();
    handler.post(()->{
     if(!active||activity.isFinishing()){busy=false;return;}

     new AlertDialog.Builder(activity).setTitle("Update available")
       .setMessage("Work It "+data.optString("version")+" is ready. Open the signed APK in your browser, then review the Android installation prompt.")
       .setPositiveButton("Download update",(d,i)->download(data.optString("version"),code))
       .setNegativeButton("Later",(d,i)->later(code)).setOnCancelListener(d->later(code)).show();
    });
   }catch(Exception e){handler.post(()->busy=false);}
  }).start();
 }
 private void later(int code){
  activity.getPreferences(0).edit().putLong("later"+code,System.currentTimeMillis()+86400000L).apply();
  busy=false;
 }
 private void fail(String message){
  busy=false;
  Toast.makeText(activity,message,Toast.LENGTH_LONG).show();
 }
 private static void fetch(String name,OutputStream dest,int limit)throws Exception{
  HttpsURLConnection conn=(HttpsURLConnection)new URL(BASE+name).openConnection();
  conn.setInstanceFollowRedirects(false);conn.setUseCaches(false);
  conn.setConnectTimeout(10000);conn.setReadTimeout(15000);
  try{
   if(conn.getResponseCode()!=200)throw new IOException();
   try(InputStream in=conn.getInputStream()){
    byte[] chunk=new byte[16384];
    for(int n;(n=in.read(chunk))!=-1;){
     if((limit-=n)<0)throw new IOException();
     dest.write(chunk,0,n);
    }
   }
  }finally{conn.disconnect();}
 }

 private void download(String version,int code){
  try{
   Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(BASE+"Work-It-Fury-"+version+".apk"));
   intent.addCategory(Intent.CATEGORY_BROWSABLE);
   activity.startActivity(intent);
   later(code);
  }catch(ActivityNotFoundException e){fail("No browser available to open the download.");}
 }
}
