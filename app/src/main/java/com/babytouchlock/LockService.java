package com.babytouchlock;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.view.*;
import android.widget.*;
import android.text.InputType;

public class LockService extends Service {
 WindowManager wm;
 View overlay;
 boolean locked=false;
 int taps=0;
 long last=0;
 boolean pinOpen=false;

 public IBinder onBind(Intent i){
 return null;
 }

 public void onCreate(){
 super.onCreate();
 wm=(WindowManager)getSystemService(WINDOW_SERVICE);
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("lock","Baby Touch Lock",NotificationManager.IMPORTANCE_LOW));
 startForeground(1,new Notification.Builder(this,"lock")
 .setSmallIcon(android.R.drawable.ic_lock_lock)
 .setContentTitle("Baby Touch Lock aktif")
 .setContentText("Tekan mangga 3 kali untuk buka kunci")
 .build());
 show(false);
 }

 WindowManager.LayoutParams params(int w,int h,int flags){
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);
 p.gravity=Gravity.TOP|Gravity.RIGHT;
 return p;
 }

 void remove(){
 if(overlay!=null){
 wm.removeView(overlay);
 overlay=null;
 }
 }

 void show(boolean state){
 remove();
 locked=state;
 pinOpen=false;
 taps=0;

 FrameLayout root=new FrameLayout(this);
 Button b=new Button(this);
 b.setText(state?"🔒":"🔓");
 b.setContentDescription(state?"Buka kunci":"Kunci skrin");

 FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(dp(56),dp(56),Gravity.TOP|Gravity.RIGHT);
 root.addView(b,bp);
 root.setOnTouchListener((v,e)->true);

 b.setOnClickListener(v->{
 if(!locked){
 show(true);
 return;
 }
 long now=SystemClock.elapsedRealtime();
 taps=now-last>1000?1:taps+1;
 last=now;
 if(taps>=3&&!pinOpen)askPin(root);
 });

 overlay=root;
 wm.addView(root,params(state?-1:dp(56),state?-1:dp(56),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE));
 }

 int dp(int n){
 return (int)(n*getResources().getDisplayMetrics().density+.5f);
 }

 void askPin(FrameLayout root){
 pinOpen=true;
 taps=0;

 LinearLayout panel=new LinearLayout(this);
 panel.setOrientation(1);
 panel.setPadding(dp(20),dp(20),dp(20),dp(20));
 panel.setBackgroundColor(0xffeeeeee);

 TextView label=new TextView(this);
 label.setText("Masukkan PIN 4 digit");
 panel.addView(label);

 EditText e=new EditText(this);
 e.setSingleLine(true);
 e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
 e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});
 panel.addView(e);

 Button ok=new Button(this);
 ok.setText("Buka kunci");
 panel.addView(ok);

 Button cancel=new Button(this);
 cancel.setText("Batal");
 panel.addView(cancel);

 root.addView(panel,new FrameLayout.LayoutParams(dp(280),-2,Gravity.CENTER));

 WindowManager.LayoutParams p=params(-1,-1,0);
 p.softInputMode=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
 wm.updateViewLayout(root,p);

 ok.setOnClickListener(v->{
 if(e.getText().toString().equals(getSharedPreferences("lock",0).getString("pin","1234"))){
 stopSelf();
 }else{
 label.setText("PIN salah. Cuba lagi.");
 e.setText("");
 }
 });

 cancel.setOnClickListener(v->show(true));
 }

 public void onDestroy(){
 remove();
 super.onDestroy();
 }
}
