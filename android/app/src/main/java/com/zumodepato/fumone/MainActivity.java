package com.zumodepato.fumone;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Envoltorio a pantalla completa del juego web (assets/www/index.html). */
public class MainActivity extends Activity {
    private WebView web;
    private long lastCheck = 0;
    private static final long CHECK_EVERY_MS = 15 * 60 * 1000;

    /** Puente con el juego: versión instalada y abrir la descarga en el navegador. */
    public class Bridge {
        @JavascriptInterface public int build() { return BuildConfig.VERSION_CODE; }
        @JavascriptInterface public String name() { return BuildConfig.VERSION_NAME; }
        @JavascriptInterface public void openUrl(String url) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) { }
        }
        @JavascriptInterface public void checkUpdate() { runOnUiThread(() -> MainActivity.this.checkUpdate(true)); }
    }

    /** Igual que StreakNote: lee {latest, latest_name, min, apk_url} y se lo pasa al juego. Cada 15 min como mucho. */
    private void checkUpdate(boolean force) {
        final String src = BuildConfig.VERSION_URL;
        if (src == null || src.isEmpty()) return;
        long now = System.currentTimeMillis();
        if (!force && now - lastCheck < CHECK_EVERY_MS) return;
        lastCheck = now;
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(src + (src.contains("?") ? "&" : "?") + "t=" + now).openConnection();
                c.setInstanceFollowRedirects(true);
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.setUseCaches(false);
                int code = c.getResponseCode();
                if (code >= 300 && code < 400) { // redirección entre dominios de Google
                    String loc = c.getHeaderField("Location");
                    c.disconnect();
                    c = (HttpURLConnection) new URL(loc).openConnection();
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                    String line; while ((line = r.readLine()) != null) sb.append(line);
                }
                final String body = sb.toString().trim();
                new JSONObject(body); // si no es JSON válido, no se avisa
                runOnUiThread(() -> { if (web != null) web.evaluateJavascript("window.onUpdateInfo&&onUpdateInfo(" + JSONObject.quote(body) + ")", null); });
            } catch (Exception e) {
                lastCheck = 0; // sin red: se reintenta al volver a la app
            }
        }).start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);
        }

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String url) { checkUpdate(true); }
        });
        web.setWebChromeClient(new WebChromeClient());
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setContentView(web);
        hideBars();
        web.loadUrl("file:///android_asset/www/index.html");
    }

    @SuppressWarnings("deprecation")
    private void hideBars() {
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) {
            web.evaluateJavascript("try{if(mode==='play')pause()}catch(e){}", null);
            web.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        hideBars();
        checkUpdate(false);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        // Atrás: en partida pausa, con una hoja abierta la cierra, en el menú sale.
        web.evaluateJavascript(
            "(function(){try{" +
            "var sh=document.querySelector('.sheet.on');if(sh){sh.classList.remove('on');return 'ok'}" +
            "if(mode==='play'){pause();return 'ok'}" +
            "if(mode==='pause'){resume();return 'ok'}" +
            "if(mode==='over'||mode==='up'){return mode==='over'?(toMenu(),'ok'):'ok'}" +
            "return 'exit'}catch(e){return 'exit'}})()",
            v -> { if (v != null && v.contains("exit")) finish(); });
    }

    @Override
    protected void onDestroy() {
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }
}
