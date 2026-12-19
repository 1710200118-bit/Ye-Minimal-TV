package com.ye.minimaltv;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, row;
    private TextView weather;
    private final Handler handler = new Handler();
    private final List<ResolveInfo> apps = new ArrayList<>();
    private int wallpaperIndex = -1;
    private final String[] wallpapers = {
        "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=1920&q=85",
        "https://images.unsplash.com/photo-1470252649378-9c29740c9fa8?w=1920&q=85",
        "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1920&q=85",
        "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=1920&q=85",
        "https://images.unsplash.com/photo-1518837695005-2083093ee35b?w=1920&q=85",
        "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=1920&q=85"
    };
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private final Runnable clock = new Runnable() {
        @Override public void run() {
            TextView time = findViewById(1001), date = findViewById(1002);
            Date now = new Date();
            if (time != null) time.setText(new SimpleDateFormat("HH:mm", Locale.CHINA).format(now));
            if (date != null) date.setText(new SimpleDateFormat("EEEE  ·  yyyy年MM月dd日", Locale.CHINA).format(now));
            handler.postDelayed(this, 1000);
        }
    };
    private final Runnable autoWallpaper = new Runnable() {
        @Override public void run() { changeWallpaper(); handler.postDelayed(this, 30L * 60L * 1000L); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        buildUI();
        loadApps();
        handler.post(clock);
        changeWallpaper();
        handler.postDelayed(autoWallpaper, 30L * 60L * 1000L);
        String city = prefs().getString("city", "");
        if (city.isEmpty()) weather.setText("天气未设置 · 点击设置城市");
        else loadWeather(city);
    }

    private SharedPreferences prefs() { return getSharedPreferences("launcher", MODE_PRIVATE); }

    private GradientDrawable shape(int[] colors, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        if (stroke > 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }
    private TextView action(String s) {
        TextView v = label(s, 14, Color.WHITE, true);
        v.setGravity(Gravity.CENTER); v.setPadding(dp(16), dp(10), dp(16), dp(10));
        v.setFocusable(true); v.setBackground(shape(new int[]{0xCC25496B,0xCC142B45},18,0x667DB7E8));
        v.setOnFocusChangeListener((view, f) -> {
            view.setBackground(shape(f ? new int[]{0xFF347CC0,0xFF1D4F80} : new int[]{0xCC25496B,0xCC142B45},18,f?0xFFB9E2FF:0x667DB7E8));
            view.setScaleX(f?1.05f:1f); view.setScaleY(f?1.05f:1f);
        });
        return v;
    }

    private void buildUI() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(58), dp(28), dp(58), dp(24));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF071426,0xFF102B4B,0xFF09101E,0xFF050914}));
        setContentView(root);

        root.addView(label("叶  ·  极简TV",30,Color.WHITE,true));
        TextView tagline = label("YOUR TV. YOUR SPACE.",11,0xFF9ACDF4,true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2,-2); tp.topMargin=dp(3); root.addView(tagline,tp);

        LinearLayout info = new LinearLayout(this); info.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1,-2); ip.topMargin=dp(12); root.addView(info,ip);
        TextView time=label("--:--",42,Color.WHITE,true); time.setId(1001); info.addView(time);
        TextView date=label("正在获取日期",15,0xFFD0DDEC,false); date.setId(1002);
        LinearLayout.LayoutParams datep=new LinearLayout.LayoutParams(-2,-2); datep.leftMargin=dp(20); info.addView(date,datep);

        weather = label("天气加载中…",16,0xFFFFFFFF,true);
        LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,-2); wp.topMargin=dp(10); root.addView(weather,wp);
        weather.setFocusable(true);
        weather.setOnClickListener(v -> askCity());
        weather.setOnFocusChangeListener((v,f)->((TextView)v).setTextColor(f?0xFF8ED0FF:Color.WHITE));

        LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=dp(13); ap.bottomMargin=dp(4); root.addView(actions,ap);
        TextView change=action("更换壁纸"); actions.addView(change);
        change.setOnClickListener(v -> changeWallpaper());
        TextView city=action("设置天气城市"); LinearLayout.LayoutParams cityp=new LinearLayout.LayoutParams(-2,-2); cityp.leftMargin=dp(12); actions.addView(city,cityp);
        city.setOnClickListener(v -> askCity());

        LinearLayout section=new LinearLayout(this); section.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams secp=new LinearLayout.LayoutParams(-1,-2); secp.topMargin=dp(23); secp.bottomMargin=dp(10); root.addView(section,secp);
        section.addView(label("我的应用",22,Color.WHITE,true));
        section.addView(label("  ·  按 OK 键打开",13,0xFFB5C8DD,false));

        HorizontalScrollView scroll=new HorizontalScrollView(this); scroll.setHorizontalScrollBarEnabled(false); scroll.setClipToPadding(false);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(190)));
        row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(row,new HorizontalScrollView.LayoutParams(-2,-1));
        TextView footer=label("网络壁纸自动轮换 · 天气数据由 Open-Meteo 提供",11,0xFFB5C8DD,false);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-2,-2); fp.topMargin=dp(12); root.addView(footer,fp);
    }

    private void askCity() {
        EditText input=new EditText(this); input.setSingleLine(true);
        input.setHint("输入城市，例如：东京、上海、北京");
        input.setText(prefs().getString("city",""));
        new AlertDialog.Builder(this).setTitle("设置天气城市").setMessage("输入城市名称，天气将自动更新")
            .setView(input).setNegativeButton("取消",null).setPositiveButton("确定",(d,w)->{
                String c=input.getText().toString().trim();
                if(!c.isEmpty()){ prefs().edit().putString("city",c).apply(); loadWeather(c); }
            }).show();
    }

    private void changeWallpaper() {
        wallpaperIndex=(wallpaperIndex+1)%wallpapers.length;
        final String url=wallpapers[wallpaperIndex];
        new Thread(() -> {
            HttpURLConnection c=null;
            try {
                c=(HttpURLConnection)new URL(url).openConnection(); c.setConnectTimeout(12000); c.setReadTimeout(15000); c.setInstanceFollowRedirects(true);
                try(InputStream in=c.getInputStream()) {
                    Bitmap b=BitmapFactory.decodeStream(in);
                    if(b!=null) runOnUiThread(()->root.setBackground(new BitmapDrawable(getResources(),b)));
                }
            } catch(Exception ignored) { runOnUiThread(()->{ if(wallpaperIndex==0) root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF071426,0xFF102B4B,0xFF050914})); }); }
            finally { if(c!=null)c.disconnect(); }
        }).start();
    }

    private String get(String u) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();
        c.setConnectTimeout(10000); c.setReadTimeout(10000); c.setRequestProperty("User-Agent","YeMinimalTV/3.0");
        try(InputStream in=c.getInputStream()) {
            java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n;
            while((n=in.read(buf))!=-1) out.write(buf,0,n);
            return new String(out.toByteArray(),"UTF-8");
        } finally { c.disconnect(); }
    }
    private void loadWeather(String city) {
        weather.setText(city+" · 天气获取中…");
        new Thread(() -> {
            try {
                String geo=get("https://geocoding-api.open-meteo.com/v1/search?name="+URLEncoder.encode(city,"UTF-8")+"&count=1&language=zh&format=json");
                JSONObject first=new JSONObject(geo).optJSONArray("results").optJSONObject(0);
                if(first==null) throw new Exception("找不到城市");
                double lat=first.getDouble("latitude"), lon=first.getDouble("longitude");
                String name=first.optString("name",city);
                String raw=get("https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&current=temperature_2m,relative_humidity_2m,weather_code&timezone=auto");
                JSONObject current=new JSONObject(raw).getJSONObject("current");
                double temp=current.getDouble("temperature_2m"); int code=current.getInt("weather_code");
                int humidity=current.optInt("relative_humidity_2m");
                String desc=weatherText(code);
                String result=name+"  "+Math.round(temp)+"°C  "+desc+"  湿度"+humidity+"%";
                runOnUiThread(()->weather.setText(result));
            } catch(Exception e) { runOnUiThread(()->weather.setText(city+" · 天气获取失败，检查网络或城市名称")); }
        }).start();
    }
    private String weatherText(int c) {
        if(c==0)return "晴"; if(c<=3)return "多云"; if(c==45||c==48)return "有雾";
        if(c>=51&&c<=67)return "小雨"; if(c>=71&&c<=77)return "降雪";
        if(c>=80&&c<=82)return "阵雨"; if(c>=95)return "雷雨"; return "阴";
    }

    private void loadApps() {
        PackageManager pm=getPackageManager();
        java.util.LinkedHashMap<String, ResolveInfo> available=new java.util.LinkedHashMap<>();
        Intent q=new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> tv=pm.queryIntentActivities(q,0);
        if(tv!=null) for(ResolveInfo ri:tv) if(ri.activityInfo!=null&&!ri.activityInfo.packageName.equals(getPackageName())) available.putIfAbsent(ri.activityInfo.packageName,ri);
        q=new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> phone=pm.queryIntentActivities(q,0);
        if(phone!=null) for(ResolveInfo ri:phone) if(ri.activityInfo!=null&&!ri.activityInfo.packageName.equals(getPackageName())) available.putIfAbsent(ri.activityInfo.packageName,ri);

        apps.clear(); row.removeAllViews();
        for(ResolveInfo ri:available.values()) { if(apps.size()>=12) break; apps.add(ri); }
        java.util.Set<String> custom=prefs().getStringSet("custom_apps",new java.util.HashSet<>());
        for(String pkg:custom) {
            ResolveInfo ri=available.get(pkg);
            if(ri!=null&&!containsPackage(pkg)) apps.add(ri);
        }
        for(int i=0;i<apps.size();i++) addAppCard(apps.get(i),i==0);
        addAddAppCard();
    }

    private boolean containsPackage(String pkg) {
        for(ResolveInfo ri:apps) if(ri.activityInfo!=null&&ri.activityInfo.packageName.equals(pkg)) return true;
        return false;
    }

    private void addAppCard(ResolveInfo app, boolean requestInitialFocus) {
        PackageManager pm=getPackageManager();
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
        card.setFocusable(true); card.setFocusableInTouchMode(true); card.setPadding(dp(12),dp(13),dp(12),dp(12));
        card.setBackground(shape(new int[]{0xAA294867,0xAA142B45},22,0x667DB7E8));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(174),dp(170)); cp.rightMargin=dp(17); row.addView(card,cp);
        ImageView icon=new ImageView(this); try{icon.setImageDrawable(app.loadIcon(pm));}catch(Exception ignored){}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER); card.addView(icon,new LinearLayout.LayoutParams(dp(72),dp(72)));
        TextView name=label(String.valueOf(app.loadLabel(pm)),15,Color.WHITE,true); name.setGravity(Gravity.CENTER); name.setMaxLines(2);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(10); card.addView(name,np);
        card.setOnFocusChangeListener((v,f)->{v.animate().scaleX(f?1.07f:1f).scaleY(f?1.07f:1f).setDuration(140).start();v.setElevation(f?dp(15):dp(2));v.setBackground(shape(f?new int[]{0xFF347CC0,0xFF1D4F80}:new int[]{0xAA294867,0xAA142B45},22,f?0xFFB9E2FF:0x667DB7E8));});
        card.setOnClickListener(v->{try{Intent launch=new Intent(Intent.ACTION_MAIN);launch.addCategory(Intent.CATEGORY_LAUNCHER);launch.setClassName(app.activityInfo.packageName,app.activityInfo.name);launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(launch);}catch(Exception e){try{Intent fallback=pm.getLaunchIntentForPackage(app.activityInfo.packageName);if(fallback!=null)startActivity(fallback);}catch(Exception ignored){}}});
        if(requestInitialFocus) card.requestFocus();
    }

    private void addAddAppCard() {
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
        card.setFocusable(true); card.setFocusableInTouchMode(true); card.setPadding(dp(12),dp(13),dp(12),dp(12));
        card.setBackground(shape(new int[]{0x553D6487,0x55203958},22,0x887DB7E8));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(174),dp(170)); cp.rightMargin=dp(17); row.addView(card,cp);
        TextView plus=label("＋",46,0xFFB9E2FF,true); plus.setGravity(Gravity.CENTER); card.addView(plus,new LinearLayout.LayoutParams(-1,dp(82)));
        TextView title=label("添加应用",16,Color.WHITE,true); title.setGravity(Gravity.CENTER); card.addView(title);
        card.setOnFocusChangeListener((v,f)->{v.setScaleX(f?1.06f:1f);v.setScaleY(f?1.06f:1f);v.setBackground(shape(f?new int[]{0xFF347CC0,0xFF1D4F80}:new int[]{0x553D6487,0x55203958},22,f?0xFFB9E2FF:0x887DB7E8));});
        card.setOnClickListener(v->showAddAppDialog());
        if(apps.isEmpty()) card.requestFocus();
    }

    private void showAddAppDialog() {
        PackageManager pm=getPackageManager();
        java.util.LinkedHashMap<String, ResolveInfo> available=new java.util.LinkedHashMap<>();
        Intent q=new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> tv=pm.queryIntentActivities(q,0);
        if(tv!=null) for(ResolveInfo ri:tv) if(ri.activityInfo!=null&&!ri.activityInfo.packageName.equals(getPackageName())) available.putIfAbsent(ri.activityInfo.packageName,ri);
        q=new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> phone=pm.queryIntentActivities(q,0);
        if(phone!=null) for(ResolveInfo ri:phone) if(ri.activityInfo!=null&&!ri.activityInfo.packageName.equals(getPackageName())) available.putIfAbsent(ri.activityInfo.packageName,ri);
        java.util.ArrayList<ResolveInfo> choices=new java.util.ArrayList<>();
        java.util.ArrayList<String> labels=new java.util.ArrayList<>();
        for(ResolveInfo ri:available.values()) if(!containsPackage(ri.activityInfo.packageName)) {
            choices.add(ri); labels.add(String.valueOf(ri.loadLabel(pm)));
        }
        if(choices.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("添加应用").setMessage("没有发现其他可添加的应用。").setPositiveButton("知道了",null).show();
            return;
        }
        String[] names=labels.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("选择要添加的应用").setItems(names,(dialog,which)->{
            String pkg=choices.get(which).activityInfo.packageName;
            java.util.Set<String> saved=new java.util.HashSet<>(prefs().getStringSet("custom_apps",new java.util.HashSet<>()));
            saved.add(pkg); prefs().edit().putStringSet("custom_apps",saved).apply();
            loadApps();
        }).setNegativeButton("取消",null).show();
    }

    @Override public boolean onKeyDown(int keyCode,KeyEvent event){
        if(keyCode==KeyEvent.KEYCODE_DPAD_CENTER||keyCode==KeyEvent.KEYCODE_ENTER){View v=getCurrentFocus();if(v!=null){v.performClick();return true;}}
        return super.onKeyDown(keyCode,event);
    }
    @Override protected void onDestroy(){handler.removeCallbacks(clock);handler.removeCallbacks(autoWallpaper);super.onDestroy();}
}