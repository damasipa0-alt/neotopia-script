package com.damasipa.neotopialauncher;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.widget.*;
import android.view.Gravity;
import android.graphics.Color;
import android.view.View;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    WebView webView;
    LinearLayout panel;
    EditText name;
    EditText code;
    LinearLayout list;
    JSONArray scripts;
    String chromeUA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        scripts = new JSONArray();
        String saved = getPreferences(0).getString("scripts", "[]");
        try { scripts = new JSONArray(saved); } catch (Exception e) {}

        // LAYOUT UTAMA
        FrameLayout root = new FrameLayout(this);
        setContentView(root);

        // 1. WEBVIEW - INI GAME-NYA, LANGSUNG KEBUKA DI DALAM APP
        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(false);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setSupportMultipleWindows(true);

        // FIX - NYAMAR JADI CHROME ASLI BIAR GA KE-DETECT WEBVIEW
        ws.setUserAgentString(chromeUA);

        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Hapus tanda WebView dari dalam JS juga
                view.evaluateJavascript(
                    "Object.defineProperty(navigator, 'userAgent', {get: function(){ return '" + chromeUA + "'; }});",
                    null
                );
                // Jalanin semua script lu
                for (int i = 0; i < scripts.length(); i++) {
                    try {
                        String js = scripts.getJSONObject(i).getString("code");
                        view.evaluateJavascript(js, null);
                    } catch (Exception e) {}
                }
            }
        });

        FrameLayout.LayoutParams webParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        );
        root.addView(webView, webParams);
        webView.loadUrl("https://playneotopia.com/");

        // 2. PANEL SCRIPT - TOMBOL BUAT BUKA / TUTUP
        Button toggle = new Button(this);
        toggle.setText("NEO MENU");
        toggle.setBackgroundColor(Color.parseColor("#FF5722"));
        toggle.setTextColor(Color.WHITE);
        FrameLayout.LayoutParams toggleParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        );
        toggleParams.gravity = Gravity.TOP | Gravity.END;
        toggleParams.setMargins(0, 20, 20, 0);
        root.addView(toggle, toggleParams);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.parseColor("#CC111111"));
        panel.setPadding(20, 20, 20, 20);
        panel.setVisibility(View.GONE);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
            800,
            FrameLayout.LayoutParams.MATCH_PARENT
        );
        panelParams.gravity = Gravity.END;
        root.addView(panel, panelParams);

        toggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (panel.getVisibility() == View.GONE) panel.setVisibility(View.VISIBLE);
                else panel.setVisibility(View.GONE);
            }
        });

        TextView title = new TextView(this);
        title.setText("NEO MENU");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        panel.addView(title);

        name = new EditText(this);
        name.setHint("Nama Script");
        name.setHintTextColor(Color.GRAY);
        name.setTextColor(Color.WHITE);
        panel.addView(name);

        code = new EditText(this);
        code.setHint("Tempel Kode JS Disini");
        code.setHintTextColor(Color.GRAY);
        code.setTextColor(Color.WHITE);
        panel.addView(code);

        Button add = new Button(this);
        add.setText("TAMBAH SCRIPT");
        add.setBackgroundColor(Color.parseColor("#FF5722"));
        add.setTextColor(Color.WHITE);
        panel.addView(add);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        panel.addView(list);

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    JSONObject o = new JSONObject();
                    o.put("name", name.getText().toString());
                    o.put("code", code.getText().toString());
                    scripts.put(o);
                    getPreferences(0).edit().putString("scripts", scripts.toString()).apply();
                    refreshList();
                    name.setText("");
                    code.setText("");
                    webView.evaluateJavascript(code.getText().toString(), null);
                } catch (Exception e) {}
            }
        });

        refreshList();
    }

    void refreshList() {
        list.removeAllViews();
        for (int i = 0; i < scripts.length(); i++) {
            try {
                final int idx = i;
                JSONObject o = scripts.getJSONObject(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);

                TextView tv = new TextView(this);
                tv.setText(o.getString("name"));
                tv.setTextColor(Color.WHITE);
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                row.addView(tv);

                Button run = new Button(this);
                run.setText("RUN");
                run.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try { webView.evaluateJavascript(scripts.getJSONObject(idx).getString("code"), null); } catch (Exception e) {}
                    }
                });
                row.addView(run);

                Button del = new Button(this);
                del.setText("X");
                del.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        scripts.remove(idx);
                        getPreferences(0).edit().putString("scripts", scripts.toString()).apply();
                        refreshList();
                    }
                });
                row.addView(del);

                list.addView(row);
            } catch (Exception e) {}
        }
    }

    @Override
    public void onBackPressed() {
        if (panel != null && panel.getVisibility() == View.VISIBLE) {
            panel.setVisibility(View.GONE);
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
