package com.ye.minimaltv;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, row;
    private final Handler handler = new Handler();
    private final List<ResolveInfo> apps = new ArrayList<>();
    private final Runnable clock = new Runnable() {
        @Override public void run() {
            TextView time = findViewById(1001);
            if (time != null) time.setText(new SimpleDateFormat("HH:mm  EEEE，MM月dd日", Locale.CHINA).format(new Date()));
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        buildUI();
        loadApps();
        handler.post(clock);
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private void buildUI() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(64, 38, 64, 36);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF101827, 0xFF172B42, 0xFF080D18}));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("叶·极简TV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("把常用应用，放在触手可及的地方");
        subtitle.setTextColor(0xFF9EADC0);
        subtitle.setTextSize(15);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
        sp.topMargin = 8; sp.bottomMargin = 22;
        root.addView(subtitle, sp);

        TextView time = new TextView(this);
        time.setId(1001); time.setTextColor(0xFFDCE8F7); time.setTextSize(16);
        root.addView(time);

        TextView heading = new TextView(this);
        heading.setText("我的应用");
        heading.setTextColor(Color.WHITE); heading.setTextSize(20);
        heading.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
        hp.topMargin = 34; hp.bottomMargin = 14; root.addView(heading, hp);

        row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row, new LinearLayout.LayoutParams(-1, 150));
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Intent leanback = new Intent(Intent.ACTION_MAIN); leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(leanback, 0);
        if (list == null || list.isEmpty()) {
            Intent launch = new Intent(Intent.ACTION_MAIN); launch.addCategory(Intent.CATEGORY_LAUNCHER);
            list = pm.queryIntentActivities(launch, 0);
        }
        for (ResolveInfo ri : list) {
            if (ri.activityInfo == null || ri.activityInfo.packageName.equals(getPackageName())) continue;
            apps.add(ri);
            if (apps.size() >= 8) break;
        }
        if (apps.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("暂未发现可启动的应用");
            empty.setTextColor(0xFFB9C7D8); empty.setTextSize(17);
            row.addView(empty);
            return;
        }
        for (int i = 0; i < apps.size(); i++) {
            final ResolveInfo app = apps.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setFocusable(true); card.setFocusableInTouchMode(true);
            card.setBackground(bg(0xFF26384D, 22));
            card.setPadding(12, 12, 12, 12);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(150, 132);
            cp.rightMargin = 16;
            row.addView(card, cp);

            TextView icon = new TextView(this);
            icon.setText("●"); icon.setTextSize(27); icon.setTextColor(0xFF8FC7FF);
            card.addView(icon);
            TextView name = new TextView(this);
            name.setText(app.loadLabel(pm)); name.setTextColor(Color.WHITE);
            name.setTextSize(15); name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            card.addView(name);
            card.setOnFocusChangeListener((v, focused) -> {
                v.setBackground(bg(focused ? 0xFF41678D : 0xFF26384D, 22));
                v.setScaleX(focused ? 1.06f : 1f); v.setScaleY(focused ? 1.06f : 1f);
            });
            card.setOnClickListener(v -> {
                try {
                    Intent launch = new Intent(Intent.ACTION_MAIN);
                    launch.addCategory(Intent.CATEGORY_LAUNCHER);
                    launch.setPackage(app.activityInfo.packageName);
                    launch.setClassName(app.activityInfo.packageName, app.activityInfo.name);
                    startActivity(launch);
                } catch (Exception ignored) {}
            });
            if (i == 0) card.requestFocus();
        }
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            View focused = getCurrentFocus();
            if (focused != null) { focused.performClick(); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(clock);
        super.onDestroy();
    }
}
