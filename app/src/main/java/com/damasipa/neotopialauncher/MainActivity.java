package com.damasipa.neotopialauncher;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        scripts = new JSONArray();
        String saved = getPreferences(0).getString("scripts", "[]");
        try { scripts = new JSONArray(saved); } catch (Exception e) { scripts = new JSONArray(); }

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
        // Ini kuncinya biar ga mental ke Chrome
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Suntik semua script yang tersimpan
                for (int i = 0; i < scripts.length(); i++) {
                    try {
                        String js = scripts.getJSONObject(i).getString("code");
                        view.evaluateJavascript(js, null);
                    } catch (Exception e) {}
                }
            }
        });
        root.addView(webView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        // 2. TOMBOL NEO MENU - MELAYANG DI ATAS GAME
        Button menu = new Button(this);
        menu.setText("NEO MENU");
        menu.setBackgroundColor(Color.rgb(56, 189, 248));
        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT);
        menuParams.gravity = Gravity.BOTTOM | Gravity.END;
        menuParams.setMargins(0, 0, 20, 20);
        root.addView(menu, menuParams);

        // 3. PANEL SCRIPT - MUNCUL KALAU NEO MENU DIKLIK
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(20, 20, 20, 20);
        panel.setBackgroundColor(Color.rgb(15, 23, 42));
        panel.setVisibility(View.GONE);
        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT);
        panelParams.gravity = Gravity.BOTTOM;
        root.addView(panel, panelParams);

        name = new EditText(this);
        name.setHint("Nama script");
        name.setTextColor(Color.WHITE);
        name.setHintTextColor(Color.LTGRAY);
        panel.addView(name);

        code = new EditText(this);
        code.setHint("Tempel isi script");
        code.setTextColor(Color.WHITE);
        code.setHintTextColor(Color.LTGRAY);
        code.setMinLines(4);
        panel.addView(code);

        Button save = new Button(this);
        save.setText("SIMPAN SCRIPT");
        panel.addView(save);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        panel.addView(list);

        menu.setOnClickListener(v -> {
            if (panel.getVisibility() == View.GONE) {
                panel.setVisibility(View.VISIBLE);
                showScripts();
            } else {
                panel.setVisibility(View.GONE);
            }
        });

        save.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String c = code.getText().toString();
            if (n.isEmpty() || c.isEmpty()) {
                Toast.makeText(this, "Isi nama dan script dahulu", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                JSONObject item = new JSONObject();
                item.put("name", n);
                item.put("code", c);
                scripts.put(item);
                saveScripts();
                name.setText("");
                code.setText("");
                showScripts();
                Toast.makeText(this, "Script berhasil disimpan", Toast.LENGTH_SHORT).show();
                // Langsung suntik ke game yang lagi jalan
                webView.evaluateJavascript(c, null);
            } catch (Exception e) {
                Toast.makeText(this, "Gagal menyimpan script", Toast.LENGTH_SHORT).show();
            }
        });

        // LANGSUNG BUKA SERVER ASLI NEOTOPIA DI DALAM APP, GA KE CHROME
        webView.loadUrl("https://playneotopia.com/");
    }

    private void saveScripts() {
        getPreferences(0).edit().putString("scripts", scripts.toString()).apply();
    }

    private void showScripts() {
        list.removeAllViews();
        for (int i = 0; i < scripts.length(); i++) {
            final int index = i;
            try {
                JSONObject item = scripts.getJSONObject(i);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                TextView title = new TextView(this);
                title.setText(item.getString("name"));
                title.setTextColor(Color.WHITE);
                title.setTextSize(16);
                row.addView(title);
                Button delete = new Button(this);
                delete.setText("HAPUS");
                delete.setOnClickListener(v -> {
                    JSONArray updated = new JSONArray();
                    for (int j = 0; j < scripts.length(); j++) {
                        if (j != index) updated.put(scripts.opt(j));
                    }
                    scripts = updated;
                    saveScripts();
                    showScripts();
                });
                row.addView(delete);
                list.addView(row);
            } catch (Exception e) {}
        }
    }
                                }
