package com.pigroach.prank;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView status;
    private int roaches, pigs;
    private Switch sound;
    private final int pink = 0xfff6a4bc;
    private int dp(float x) { return (int)(getResources().getDisplayMetrics().density*x+.5f); }
    private TextView text(String s, int size, int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t; }
    private GradientDrawable bg(int color, int radius) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("settings",MODE_PRIVATE);
        roaches=prefs.getInt("roaches",6); pigs=prefs.getInt("pigs",2);
        getWindow().setStatusBarColor(0xff17191e); getWindow().setNavigationBarColor(0xff17191e);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xff17191e);
        LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(24),dp(40),dp(24),dp(40));
        scroll.addView(l); setContentView(scroll);
        TextView title=text("PIG / ROACH",34,pink); title.setTypeface(Typeface.DEFAULT,Typeface.BOLD); l.addView(title);
        TextView sub=text("Тараканы и свиньи на экране",17,0xffd0d2db); l.addView(sub);
        space(l,25);
        status=text("",15,0xffffffff); status.setPadding(dp(14),dp(14),dp(14),dp(14)); status.setBackground(bg(0xff292d36,14)); l.addView(status);
        space(l,20);
        addSlider(l,"Тараканы",12,roaches,true); addSlider(l,"Свиньи",5,pigs,false);
        sound=new Switch(this); sound.setText("Случайное хрюканье"); sound.setTextColor(Color.WHITE); sound.setTextSize(17); sound.setChecked(prefs.getBoolean("sound",true)); l.addView(sound);
        space(l,22);
        button(l,"РАЗРЕШИТЬ ПОКАЗ ПОВЕРХ ОКОН",0xff353a46,Color.WHITE,()-> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        button(l,"ЗАПУСТИТЬ ПРИКОЛ",pink,0xff241a22,this::startPrank);
        button(l,"ОСТАНОВИТЬ",0xff353a46,Color.WHITE,()->{stopService(new Intent(this,PrankService.class));status.setText("Эффект выключен");});
        space(l,16);
        l.addView(text("После запуска нажми «Домой» или открой другое приложение. Чтобы убрать животных и звук, смахни PigRoach из списка недавних приложений или нажми «Остановить» в уведомлении.",15,0xffb6b9c5));
        space(l,10); l.addView(text("Нажатия проходят сквозь анимацию. На защищённых системных экранах Android может скрывать животных. Звук использует обычную громкость мультимедиа.",13,0xff9ca0ae));
    }
    private void space(LinearLayout l,int n){View v=new View(this); l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    private void button(LinearLayout l,String label,int color,int fg,Runnable r){Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextColor(fg);b.setTextSize(14);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(bg(color,14)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.bottomMargin=dp(10);l.addView(b,p);b.setOnClickListener(v->r.run());}
    private void addSlider(LinearLayout l,String name,int max,int val,boolean isRoach){TextView label=text(name+": "+val,17,Color.WHITE);l.addView(label);SeekBar bar=new SeekBar(this);bar.setMax(max);bar.setProgress(val);l.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean user){if(isRoach)roaches=n;else pigs=n;label.setText(name+": "+n);}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});space(l,12);}
    private void startPrank(){
        if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Сначала разреши показ поверх окон",Toast.LENGTH_LONG).show();startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;}
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);return;}
        launch();
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==10){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)launch();else Toast.makeText(this,"Разреши уведомления, чтобы всегда была кнопка остановки",Toast.LENGTH_LONG).show();}}
    private void launch(){if(!Settings.canDrawOverlays(this))return; if(roaches==0&&pigs==0&&!sound.isChecked()){Toast.makeText(this,"Включи хотя бы один эффект",Toast.LENGTH_SHORT).show();return;}prefs.edit().putInt("roaches",roaches).putInt("pigs",pigs).putBoolean("sound",sound.isChecked()).apply();try{startForegroundService(new Intent(this,PrankService.class));status.setText("Эффект запущен");moveTaskToBack(true);}catch(RuntimeException e){Toast.makeText(this,"Не удалось запустить эффект: "+e.getClass().getSimpleName(),Toast.LENGTH_LONG).show();}}
    @Override protected void onResume(){super.onResume();if(status!=null)status.setText(PrankService.running?"Эффект работает":Settings.canDrawOverlays(this)?"Разрешение получено. Можно запускать.":"Нужно разрешение поверх других окон");}
    @Override public void onBackPressed(){moveTaskToBack(true);}
}