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
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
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
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private final Runnable clock = new Runnable() {
        @Override public void run() {
            TextView time = findViewById(1001);
            TextView date = findViewById(1002);
            Date now = new Date();
            if (time != null) time.setText(new SimpleDateFormat("HH:mm", Locale.CHINA).format(now));
            if (date != null) date.setText(new SimpleDateFormat("EEEE  ·  yyyy年MM月dd日", Locale.CHINA).format(now));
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

    private GradientDrawable shape(int[] colors, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        if (stroke > 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(text); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private void buildUI() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(58), dp(34), dp(58), dp(28));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF071426, 0xFF102B4B, 0xFF09101E, 0xFF050914}));
        setContentView(root);

        TextView brand = label("叶  ·  极简TV", 30, Color.WHITE, true);
        root.addView(brand);

        TextView tagline = label("YOUR TV. YOUR SPACE.", 11, 0xFF79B9E8, true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.topMargin = dp(5);
        root.addView(tagline, tp);

        LinearLayout info = new LinearLayout(this);
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
        ip.topMargin = dp(23);
        root.addView(info, ip);

        TextView time = label("--:--", 44, Color.WHITE, true);
        time.setId(1001);
        info.addView(time);

        TextView date = label("正在获取日期", 16, 0xFFB8C9DD, false);
        date.setId(1002);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-2, -2);
        dp.leftMargin = dp(22);
        info.addView(date, dp);

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams secp = new LinearLayout.LayoutParams(-1, -2);
        secp.topMargin = dp(34);
        secp.bottomMargin = dp(15);
        root.addView(section, secp);

        TextView heading = label("我的应用", 23, Color.WHITE, true);
        section.addView(heading);
        TextView hint = label("  ·  按 OK 键打开", 13, 0xFF91A9C4, false);
        section.addView(hint);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, dp(205)));

        row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, -1));

        TextView footer = label("简洁 · 清晰 · 专注观影", 12, 0xFF7188A4, false);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-2, -2);
        fp.topMargin = dp(20);
        root.addView(footer, fp);
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Intent leanback = new Intent(Intent.ACTION_MAIN);
        leanback.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(leanback, 0);
        if (list == null || list.isEmpty()) {
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            list = pm.queryIntentActivities(launch, 0);
        }

        for (ResolveInfo ri : list) {
            if (ri.activityInfo == null || ri.activityInfo.packageName.equals(getPackageName())) continue;
            apps.add(ri);
            if (apps.size() >= 12) break;
        }

        if (apps.isEmpty()) {
            TextView empty = label("暂未发现可启动的应用", 17, 0xFFB9C7D8, false);
            row.addView(empty);
            return;
        }

        for (int i = 0; i < apps.size(); i++) {
            final ResolveInfo app = apps.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setFocusable(true);
            card.setFocusableInTouchMode(true);
            card.setPadding(dp(12), dp(13), dp(12), dp(12));
            card.setBackground(shape(new int[]{0xCC203B5A, 0xCC122840}, 22, 0x554E83B5));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(174), dp(174));
            cp.rightMargin = dp(17);
            row.addView(card, cp);

            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(app.loadIcon(pm)); } catch (Exception ignored) {}
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(icon, new LinearLayout.LayoutParams(dp(72), dp(72)));

            TextView name = label(String.valueOf(app.loadLabel(pm)), 15, Color.WHITE, true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
            np.topMargin = dp(12);
            card.addView(name, np);

            card.setOnFocusChangeListener((v, focused) -> {
                v.animate().scaleX(focused ? 1.07f : 1f).scaleY(focused ? 1.07f : 1f).setDuration(140).start();
                v.setElevation(focused ? dp(15) : dp(2));
                v.setBackground(focused
                        ? shape(new int[]{0xFF347CC0, 0xFF1D4F80}, 22, 0xFF9BD5FF)
                        : shape(new int[]{0xCC203B5A, 0xCC122840}, 22, 0x554E83B5));
            });

            card.setOnClickListener(v -> {
                try {
                    Intent launch = new Intent(Intent.ACTION_MAIN);
                    launch.addCategory(Intent.CATEGORY_LAUNCHER);
                    launch.setClassName(app.activityInfo.packageName, app.activityInfo.name);
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                } catch (Exception ignored) {
                    try { startActivity(pm.getLaunchIntentForPackage(app.activityInfo.packageName)); }
                    catch (Exception ignoredAgain) {}
                }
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
