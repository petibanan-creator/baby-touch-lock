package com.babytouchlock;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
 public void onCreate(Bundle b){
 super.onCreate(b);
 LinearLayout l=new LinearLayout(this);
 l.setOrientation(1);
 l.setPadding(32,48,32,32);
 setContentView(l);

 TextView t=new TextView(this);
 t.setText("Baby Touch Lock\n\nBuka YouTube dan mainkan video. Kembali ke app ini dan tekan Aktifkan. Tekan mangga terapung sekali untuk mengunci. Tekan 3 kali dan masukkan PIN untuk membuka.");
 t.setTextSize(20);
 l.addView(t);

 Button p=new Button(this);
 p.setText("Benarkan paparan atas aplikasi");
 l.addView(p);
 p.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));

 Button s=new Button(this);
 s.setText("Aktifkan");
 l.addView(s);
 s.setOnClickListener(v->{
 if(!Settings.canDrawOverlays(this)){
 Toast.makeText(this,"Benarkan paparan dahulu",0).show();
 return;
 }
 startForegroundService(new Intent(this,LockService.class));
 Intent y=getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
 if(y!=null)startActivity(y);
 else moveTaskToBack(true);
 });

 Button c=new Button(this);
 c.setText("Tukar PIN");
 l.addView(c);
 c.setOnClickListener(v->{
 LinearLayout f=new LinearLayout(this);
 f.setOrientation(1);
 EditText old=new EditText(this),n=new EditText(this);
 for(EditText e:new EditText[]{old,n}){
 e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
 f.addView(e);
 }
 old.setHint("PIN lama");
 n.setHint("PIN baru 4 digit");
 new AlertDialog.Builder(this)
 .setTitle("Tukar PIN")
 .setView(f)
 .setNegativeButton("Batal",null)
 .setPositiveButton("Simpan",(d,w)->{
 if(old.getText().toString().equals(getSharedPreferences("lock",0).getString("pin","1234"))&&n.getText().toString().matches("[0-9]{4}")){
 getSharedPreferences("lock",0).edit().putString("pin",n.getText().toString()).apply();
 Toast.makeText(this,"PIN disimpan",0).show();
 }else Toast.makeText(this,"PIN tidak sah",0).show();
 }).show();
 });
 }
}
