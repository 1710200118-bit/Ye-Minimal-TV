package com.ye.music.tv;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String SEARCH_TAG = "YeMusicSearch";
    private WebView web;
    public class TVBridge {
        @JavascriptInterface public boolean matches(String text, String query) {
            try { return com.ye.music.tv.domain.search.PinyinMatcher.INSTANCE.matches(text, query); }
            catch (Exception ignored) { return text != null && query != null && text.toLowerCase().contains(query.toLowerCase()); }
        }
        @JavascriptInterface public void open(String url) {
            try {
                Uri uri = Uri.parse(url);
                String host = uri.getHost();
                if (host == null || !(host.equals("y.qq.com") || host.equals("music.163.com") ||
                    host.equals("www.kugou.com") || host.equals("www.kuwo.cn") ||
                    host.equals("music.migu.cn") || host.equals("music.91q.com"))) return;
                runOnUiThread(() -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                    catch (Exception e) { Toast.makeText(MainActivity.this, "电视未安装可打开网页的浏览器", Toast.LENGTH_SHORT).show(); }
                });
            } catch (Exception ignored) {}
        }
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        web.addJavascriptInterface(new TVBridge(), "TVBridge");
        web.setWebChromeClient(new WebChromeClient());
        web.setBackgroundColor(0xff10131b);
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (web != null && event.getAction() == KeyEvent.ACTION_DOWN) {
            web.evaluateJavascript("window.handleRemoteKey && window.handleRemoteKey(" + event.getKeyCode() + ")", null);
        }
        return super.dispatchKeyEvent(event);
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (web != null) { web.loadUrl("about:blank"); web.destroy(); }
        super.onDestroy();
    }
}