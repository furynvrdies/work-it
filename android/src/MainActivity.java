package com.furynvrdies.workit;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final String HOME="https://appassets.androidplatform.net/workit/";
    private static final int OPEN=10, SAVE=11, SPEAK=12;
    private WebView web;
    private Updates updates;
    private volatile int statusInset;
    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        if(focused && Build.VERSION.SDK_INT>=30){
            WindowInsetsController c=getWindow().getInsetsController();
            if(c!=null)c.show(WindowInsets.Type.systemBars());
        }
    }
    private FrameLayout host;
    private String html, export;
    private ValueCallback<Uri[]> picker;

    private String pendingOwner, firstBackup;
    private final java.util.concurrent.ExecutorService writer=java.util.concurrent.Executors.newSingleThreadExecutor();
    private void writeVault(String payload,String owner,Uri uri,boolean first){
        writer.execute(()->{
            boolean success=false;
            try{
                if(uri==null||!"content".equals(uri.getScheme())||payload.length()>5000000)throw new IOException();
                if(first)getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                    if(out==null)throw new IOException();
                    out.write(payload.getBytes(StandardCharsets.UTF_8));
                }
                if(first)getPreferences(0).edit().putString("vault:"+owner,uri.toString()).apply();
                success=true;
            }catch(Exception ignored){}
            String js=(first?"backupLinked":"backupWritten")+"("+success+")";
            runOnUiThread(()->{if(web!=null)web.evaluateJavascript(js,null);});
        });
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);updates=new Updates(this);
        host=new FrameLayout(this);
        host.setBackgroundColor(Color.rgb(9,9,10));
        setContentView(host);
        if(Build.VERSION.SDK_INT>=30) setupInsets();
        web=new WebView(this);
        web.setBackgroundColor(Color.rgb(9,9,10));
        web.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(false);
        settings.setSafeBrowsingEnabled(true);
        WebView.setWebContentsDebuggingEnabled(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setGeolocationEnabled(false);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        if(Build.VERSION.SDK_INT>=33) settings.setAlgorithmicDarkeningAllowed(false);
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){
                if(!req.isForMainFrame() && "https://workit-fury-sync.onwardmile512.chatgpt.site/v1".equals(req.getUrl().toString()) && ("POST".equals(req.getMethod()) || "OPTIONS".equals(req.getMethod())))return null;
                return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){
                String url=req.getUrl().toString();
                if(req.isForMainFrame() && req.hasGesture() &&
                   (url.equals("mailto:workfury.net@gmail.com") || url.equals("mailto:workfury.net@gmail.com?subject=Unsubscribe"))){
                    try{startActivity(new Intent(Intent.ACTION_SENDTO,req.getUrl()));}
                    catch(ActivityNotFoundException e){notifyUser("Email workfury.net@gmail.com");}
                }
                return true;
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail detail){
                host.removeView(v);v.destroy();web=null;recreate();return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params){
                if(picker!=null)picker.onReceiveValue(null);
                picker=cb;
                boolean photo=false;
                for(String type:params.getAcceptTypes())if(type.startsWith("image/"))photo=true;
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(photo?"image/*":"*/*");
                try{startActivityForResult(intent,OPEN);}catch(ActivityNotFoundException ex){picker.onReceiveValue(null);picker=null;}
                return true;
            }
        });
        web.addJavascriptInterface(new Phone(),"WorkItPhone");
        host.addView(web,new FrameLayout.LayoutParams(-1,-1));
        try(InputStream in=getAssets().open("index.html");ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];
            for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);
            html=out.toString("UTF-8");
        }catch(IOException e){throw new IllegalStateException("Missing interface",e);}
        loadHome();
        if(Build.VERSION.SDK_INT>=33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
    }

    private void setupInsets(){
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        host.setOnApplyWindowInsetsListener((view,windowInsets)->{
            Insets i=windowInsets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
            view.setPadding(i.left,0,i.right,i.bottom);
            int top=Math.round(i.top/getResources().getDisplayMetrics().density);
            if(statusInset!=top){
                statusInset=top;
                if(web!=null)web.evaluateJavascript("document.documentElement.style.setProperty('--statusInset','"+top+"px')",null);
            }
            return WindowInsets.CONSUMED;
        });
        host.requestApplyInsets();
    }

    private void loadHome(){
        if(web!=null)web.loadDataWithBaseURL(HOME,html,"text/html","UTF-8",HOME);
    }

    private void back(){
        if(web==null){finish();return;}
        web.evaluateJavascript("window.mobileBack ? window.mobileBack() : false",handled->{
            if(!"true".equals(handled))moveTaskToBack(true);
        });
    }
    @Override public void onBackPressed(){back();}

    private void speechResult(String text,String msg){
        if(web!=null)web.evaluateJavascript("window.phoneTranscript("+JSONObject.quote(text)+","+JSONObject.quote(msg)+")",null);
    }
    private void notifyUser(String text){runOnUiThread(()->Toast.makeText(this,text,Toast.LENGTH_LONG).show());}
    private final class Phone {
        @JavascriptInterface public int topInset(){return statusInset;}
        @JavascriptInterface public void reloadApp(){runOnUiThread(MainActivity.this::loadHome);}
        @JavascriptInterface public void tap(){runOnUiThread(()->{
            if(web==null)return;
            if(web.performHapticFeedback(Build.VERSION.SDK_INT>=30?HapticFeedbackConstants.CONFIRM:HapticFeedbackConstants.VIRTUAL_KEY))return;
            if(android.provider.Settings.System.getInt(getContentResolver(),android.provider.Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
            android.os.Vibrator v=getSystemService(android.os.Vibrator.class);
            if(v!=null&&v.hasVibrator())v.vibrate(android.os.VibrationEffect.createOneShot(19,140));
        });}
        @JavascriptInterface public void light(boolean light){
            runOnUiThread(()->{
                host.setBackgroundColor(light?Color.rgb(243,243,244):Color.rgb(9,9,10));
                if(Build.VERSION.SDK_INT>=30){
                    int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    WindowInsetsController c=getWindow().getInsetsController();
                    if(c!=null)c.setSystemBarsAppearance(light?mask:0,mask);
                }
            });
        }
        @JavascriptInterface public void dictate(String lang){
            runOnUiThread(()->{
                Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN".equals(lang)?"en-IN":"hi-IN")
                    .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,3)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT,"Fury AI · Speak your routine");
                try{startActivityForResult(intent,SPEAK);}
                catch(RuntimeException e){speechResult("","Voice service unavailable. Use keyboard dictation or type your routine.");}
            });
        }
        @JavascriptInterface public void linkBackup(String payload,String owner){
            runOnUiThread(()->{
                pendingOwner=owner;firstBackup=payload;
                Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json")
                    .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"Work-It-Encrypted.json")
                    .addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                try{startActivityForResult(intent,14);}catch(Exception e){notifyUser("No file picker available.");}
            });
        }
        @JavascriptInterface public void writeBackup(String payload,String owner){
            String uri=getPreferences(0).getString("vault:"+owner,null);
            writeVault(payload,owner,uri==null?null:Uri.parse(uri),false);
        }
        @JavascriptInterface public void unlinkBackup(String owner){
            String uri=getPreferences(0).getString("vault:"+owner,null);
            getPreferences(0).edit().remove("vault:"+owner).apply();
            if(uri!=null)try{getContentResolver().releasePersistableUriPermission(Uri.parse(uri),Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){}
        }
        @JavascriptInterface public void saveBackup(String payload,String date){
            if(payload==null||payload.getBytes(StandardCharsets.UTF_8).length>5000000){notifyUser("Backup exceeds the 5 MB restore limit.");return;}
            runOnUiThread(()->{
                export=payload;
                try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE,"Work-It-"+date+".json"),SAVE);}
                catch(RuntimeException e){export=null;notifyUser("No file picker available.");}
            });
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        boolean ok=result==RESULT_OK&&data!=null;
        if(request==SPEAK){
            ArrayList<String> options=ok?data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS):null;
            if(options!=null&&!options.isEmpty())speechResult(options.get(0),"");
            else speechResult("","Nothing added. Tap Record to try again.");
            return;
        }
        Uri uri=ok?data.getData():null;
        if(uri!=null&&!"content".equals(uri.getScheme()))uri=null;
        if(request==14){
            writeVault(firstBackup,pendingOwner,uri,true);pendingOwner=null;firstBackup=null;return;
        }
        if(request==OPEN&&picker!=null){
            picker.onReceiveValue(uri==null?null:new Uri[]{uri});picker=null;
        }else if(request==SAVE){
            final String json=export;export=null;
            final Uri target=uri;
            if(json==null||target==null)return;
            new Thread(()->{
                try(OutputStream out=getContentResolver().openOutputStream(target,"wt")){
                    if(out==null)throw new IOException();
                    out.write(json.getBytes(StandardCharsets.UTF_8));
                }catch(Exception e){notifyUser("Could not save the backup.");return;}
                notifyUser("Backup saved");
            }).start();
        }
    }
    @Override protected void onPause(){updates.pause();if(web!=null)web.onPause();super.onPause();}
    @Override protected void onResume(){super.onResume();updates.resume();if(web!=null){web.onResume();web.evaluateJavascript("if(typeof tick==='function')tick()",null);}}
    @Override protected void onDestroy(){
        if(picker!=null)picker.onReceiveValue(null);
        if(web!=null){host.removeView(web);web.removeJavascriptInterface("WorkItPhone");web.destroy();web=null;}
        writer.shutdown();super.onDestroy();
    }
}
