package com.workit.tracker.mobile;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.Toast;
import javax.net.ssl.HttpsURLConnection;
import java.net.URL;
import java.io.*;
import java.security.MessageDigest;
import java.util.Arrays;
import org.json.JSONObject;

public final class Updates extends BroadcastReceiver {
 private static final String BASE="https://furynvrdies.github.io/work-it/";
 private Activity activity;
 private boolean busy,active,permissionPending;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable poll=()->check();
 private JSONObject candidate;
 public Updates(){}
 Updates(Activity a){activity=a;}
 void pause(){active=false;handler.removeCallbacks(poll);}
 void resume(){
  active=true;
  if(permissionPending){
   permissionPending=false;
   if(activity.getPackageManager().canRequestPackageInstalls())install();
   else fail("Installation permission was declined.");
  }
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
    fetch("version.json",body,4096);
    JSONObject data=new JSONObject(body.toString("UTF-8"));
    int code=data.getInt("code");
    int current=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionCode;
    if(code<=current||!data.getString("version").matches("[0-9]+\\.[0-9]+\\.[0-9]+")||
      activity.getPreferences(0).getLong("later"+code,0)>System.currentTimeMillis())throw new IOException();
    handler.post(()->{
     if(!active||activity.isFinishing()){busy=false;return;}
     candidate=data;
     new AlertDialog.Builder(activity).setTitle("Update available")
       .setMessage("Work It "+data.optString("version")+" is ready. Your tasks and settings will stay on this device.")
       .setPositiveButton("Install now",(d,i)->install())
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
 private void install(){
  PackageManager pm=activity.getPackageManager();
  if(!pm.canRequestPackageInstalls()){
   try{
    permissionPending=true;
    activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+activity.getPackageName())));
   }catch(Exception e){permissionPending=false;fail("This device blocks app installations.");}
   return;
  }
  Toast.makeText(activity,"Downloading and verifying Work It…",Toast.LENGTH_LONG).show();
  new Thread(()->{
   File file=null;
   int id=-1;
   PackageInstaller installer=pm.getPackageInstaller();
   try{
    file=File.createTempFile("update",".apk",activity.getCacheDir());
    MessageDigest md=MessageDigest.getInstance("SHA-256");
    try(OutputStream out=new java.security.DigestOutputStream(new FileOutputStream(file),md)){
     fetch("Work-It-"+candidate.getString("version")+".apk",out,32000000);
    }
    StringBuilder hex=new StringBuilder();
    for(byte b:md.digest())hex.append(String.format("%02x",b&255));
    if(!hex.toString().equals(candidate.getString("sha256")))throw new IOException();
    PackageInfo next=pm.getPackageArchiveInfo(file.getPath(),PackageManager.GET_SIGNATURES);
    PackageInfo own=pm.getPackageInfo(activity.getPackageName(),PackageManager.GET_SIGNATURES);
    if(next==null||!own.packageName.equals(next.packageName)||next.versionCode<=own.versionCode||
      next.versionCode!=candidate.getInt("code")||own.signatures==null||!Arrays.equals(own.signatures,next.signatures))throw new IOException();
    PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
    params.setAppPackageName(own.packageName);
    id=installer.createSession(params);
    try(PackageInstaller.Session s=installer.openSession(id)){
     try(InputStream in=new FileInputStream(file);OutputStream out=s.openWrite("base.apk",0,file.length())){
      byte[] buf=new byte[16384];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);
      s.fsync(out);
     }
     Intent i=new Intent(activity,Updates.class);
     s.commit(PendingIntent.getBroadcast(activity,id,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0)).getIntentSender());
    }
    handler.post(()->busy=false);
   }catch(Exception e){
    if(id>=0)try{installer.abandonSession(id);}catch(Exception ignored){}
    handler.post(()->fail("Couldn’t verify or install the update. Reopen Work It to retry."));
   }finally{if(file!=null)file.delete();}
  }).start();
 }
 @Override public void onReceive(Context context,Intent intent){
  int status=intent.getIntExtra(PackageInstaller.EXTRA_STATUS,1);
  if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){
   Intent confirm=intent.getParcelableExtra(Intent.EXTRA_INTENT);
   if(confirm!=null)context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }else if(status!=PackageInstaller.STATUS_SUCCESS)Toast.makeText(context,"Update cancelled or blocked.",Toast.LENGTH_LONG).show();
 }
}
