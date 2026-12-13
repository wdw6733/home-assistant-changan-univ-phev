package com.wdw6733.unizpanel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String DEFAULT_URL = "http://192.168.124.251:18099";
    private WebView web;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("panel", MODE_PRIVATE);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, int code, String desc, String url) {
                Toast.makeText(MainActivity.this, "面板连不上，长按可改地址", Toast.LENGTH_LONG).show();
            }
        });
        web.setOnLongClickListener(v -> { showUrlDialog(); return true; });
        setContentView(web);
        web.loadUrl(prefs.getString("url", DEFAULT_URL));
    }

    private void showUrlDialog() {
        EditText input = new EditText(this);
        input.setText(prefs.getString("url", DEFAULT_URL));
        input.setSingleLine(true);
        new AlertDialog.Builder(this)
            .setTitle("面板地址")
            .setView(input)
            .setPositiveButton("保存并打开", (d, w) -> {
                String url = input.getText().toString().trim();
                if (!url.startsWith("http")) url = "http://" + url;
                prefs.edit().putString("url", url).apply();
                web.loadUrl(url);
            })
            .setNeutralButton("刷新", (d, w) -> web.reload())
            .setNegativeButton("取消", null)
            .show();
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
