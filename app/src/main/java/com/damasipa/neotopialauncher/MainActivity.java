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
import android.net.Uri;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    WebView webView;
    FrameLayout root;
    LinearLayout panel;
    EditText name;
    EditText code;
    LinearLayout list;
    JSONArray scripts;
    String chromeUA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    View customView;
    WebChromeClient.CustomViewCallback customCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        scripts = new JSONArray();
        String saved = getSharedPreferences("neo", 0).getString("scripts", "[]");
        try { scripts = new JSONArray(saved); } catch (Exception e) {}

        root = new FrameLayout(this);
        setContentView(root);

        // ===== WEBVIEW =====
        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(false);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setSupportMultipleWindows(true);
        ws.setUserAgentString(chromeUA);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) { callback.onCustomViewHidden(); return; }
                customView = view;
                customCallback = callback;
                root.addView(customView, new FrameLayout.LayoutParams(-1, -1));
                webView.setVisibility(View.GONE);
            }
            @Override
            public void onHideCustomView() {
                if (customView == null) return;
                root.removeView(customView);
                customView = null;
                if (customCallback != null) customCallback.onCustomViewHidden();
                webView.setVisibility(View.VISIBLE);
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.contains("accounts.google.com") || url.contains("oauth") || url.contains("signin")) {
                    // FIX ERROR TADI: Ga pake CustomTabs lagi, pake Intent biasa
                    view.onPause();
                    view.loadUrl("about:blank");
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(i);
                    } catch (Exception e) {}
                    return true;
                }
                return false;
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url.equals("about:blank")) return;
                view.evaluateJavascript("Object.defineProperty(navigator, 'userAgent', {get: function(){ return '" + chromeUA + "'; }});", null);
                for (int i = 0; i < scripts.length(); i++) {
                    try { view.evaluateJavascript(scripts.getJSONObject(i).getString("code"), null); } catch (Exception e) {}
                }
            }
        });

        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        webView.loadUrl("https://playneotopia.com/");

        // ===== NEO MENU - BISA DI-SCROLL =====
        Button toggle = new Button(this);
        toggle.setText("NEO MENU");
        toggle.setBackgroundColor(Color.parseColor("#FF5722"));
        toggle.setTextColor(Color.WHITE);
        FrameLayout.LayoutParams toggleParams = new FrameLayout.LayoutParams(-2, -2);
        toggleParams.gravity = Gravity.TOP | Gravity.END;
        toggleParams.setMargins(0, 20, 20, 0);
        root.addView(toggle, toggleParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#CC111111"));
        scroll.setVisibility(View.GONE);
        FrameLayout.LayoutParams scrollParams = new FrameLayout.LayoutParams(850, -1);
        scrollParams.gravity = Gravity.END;
        root.addView(scroll, scrollParams);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(20, 20, 20, 20);
        scroll.addView(panel);

        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (scroll.getVisibility() == View.GONE) scroll.setVisibility(View.VISIBLE);
                else scroll.setVisibility(View.GONE);
            }
        });

        TextView title = new TextView(this);
        title.setText("NEO MENU");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        panel.addView(title);

        TextView label1 = new TextView(this);
        label1.setText("Nama Script");
        label1.setTextColor(Color.WHITE);
        panel.addView(label1);

        name = new EditText(this);
        name.setHint("Contoh: Auto Fishing");
        name.setHintTextColor(Color.GRAY);
        name.setTextColor(Color.WHITE);
        name.setBackgroundColor(Color.parseColor("#333333"));
        panel.addView(name);

        TextView label2 = new TextView(this);
        label2.setText("Script");
        label2.setTextColor(Color.WHITE);
        panel.addView(label2);

        code = new EditText(this);
        code.setHint("Tempel Kode JS Disini");
        code.setHintTextColor(Color.GRAY);
        code.setTextColor(Color.WHITE);
        code.setBackgroundColor(Color.parseColor("#333333"));
        code.setSingleLine(false);
        code.setMaxLines(10);
        code.setMinLines(5);
        panel.addView(code);

        Button add = new Button(this);
        add.setText("TAMBAH SCRIPT / SIMPAN");
        add.setBackgroundColor(Color.parseColor("#FF5722"));
        add.setTextColor(Color.WHITE);
        panel.addView(add);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        panel.addView(list);

        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String namaScript = name.getText().toString().trim();
                String jsCode = code.getText().toString().trim();
                if (namaScript.isEmpty()) { Toast.makeText(MainActivity.this, "Isi dulu Nama Script-nya!", Toast.LENGTH_SHORT).show(); return; }
                if (jsCode.isEmpty()) { Toast.makeText(MainActivity.this, "Script-nya masih kosong!", Toast.LENGTH_SHORT).show(); return; }
                try {
                    JSONObject o = new JSONObject();
                    o.put("name", namaScript);
                    o.put("code", jsCode);
                    scripts.put(o);
                    getSharedPreferences("neo", 0).edit().putString("scripts", scripts.toString()).apply();
                    refreshList();
                    Toast.makeText(MainActivity.this, "Berhasil disimpan: " + namaScript, Toast.LENGTH_SHORT).show();
                    name.setText("");
                    code.setText("");
                    webView.evaluateJavascript(jsCode, null);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Gagal simpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        refreshList();
        panel.setTag(scroll);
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
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
                row.addView(tv);
                Button run = new Button(this);
                run.setText("RUN");
                run.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try { webView.evaluateJavascript(scripts.getJSONObject(idx).getString("code"), null); } catch (Exception e) {}
                    }
                });
                row.addView(run);
                Button del = new Button(this);
                del.setText("X");
                del.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        scripts.remove(idx);
                        getSharedPreferences("neo", 0).edit().putString("scripts", scripts.toString()).apply();
                        refreshList();
                    }
                });
                row.addView(del);
                list.addView(row);
            } catch (Exception e) {}
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            String url = webView.getUrl();
            if (url == null || url.equals("about:blank")) webView.loadUrl("https://playneotopia.com/");
        }
    }

    @Override
    public void onBackPressed() {
        if (customView != null) return;
        View scroll = (View) panel.getTag();
        if (scroll != null && scroll.getVisibility() == View.VISIBLE) {
            scroll.setVisibility(View.GONE);
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else super.onBackPressed();
    }
}
}
                });
                row.addView(run);
                Button del = new Button(this);
                del.setText("X");
                del.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        scripts.remove(idx);
                        getSharedPreferences("neo", 0).edit().putString("scripts", scripts.toString()).apply();
                        refreshList();
                        Toast.makeText(MainActivity.this, "Dihapus", Toast.LENGTH_SHORT).show();
                    }
                });
                row.addView(del);
                list.addView(row);
            } catch (Exception e) {}
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            String url = webView.getUrl();
            if (url == null || url.equals("about:blank")) webView.loadUrl("https://playneotopia.com/");
        }
    }

    @Override
    public void onBackPressed() {
        if (customView != null) return;
        View scroll = (View) panel.getTag();
        if (scroll != null && scroll.getVisibility() == View.VISIBLE) {
            scroll.setVisibility(View.GONE);
        } else if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else super.onBackPressed();
    }
}
