package com.damasipa.neotopialauncher;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    WebView webView;

    String neoJs = "(function(){"
        + "if(document.getElementById('neo-menu')) return;"
        + "var m=document.createElement('div');"
        + "m.id='neo-menu';"
        + "m.style.cssText='position:fixed;top:10px;right:10px;z-index:999999;background:#111827;color:white;padding:10px;border-radius:12px;font-family:sans-serif;font-size:13px;width:200px;box-shadow:0 0 12px black;';"
        + "m.innerHTML='<b>NEO MENU</b><br><br>"
        + "<button id=\"neo-cari\" style=\"width:100%;padding:9px;background:#f59e0b;color:white;border:none;border-radius:8px;margin-bottom:6px;\">CARI PLAYER ASLI</button>"
        + "<button id=\"neo-tes\" style=\"width:100%;padding:9px;background:#22c55e;color:white;border:none;border-radius:8px;margin-bottom:6px;\">TES GESER +20</button>"
        + "<button id=\"neo-fly\" style=\"width:100%;padding:9px;background:#3b82f6;color:white;border:none;border-radius:8px;\">FLY: OFF</button><br><br>"
        + "<div id=\"neo-log\" style=\"font-size:11px;color:#a7f3d0;white-space:pre-wrap;\">Siap. Masuk KIMARCADE dulu, jalan keluar dari pintu.</div>';"
        + "document.body.appendChild(m);"
        + "function neoScan(){"
        + "var c=document.querySelector('canvas[aria-label=\"Game world\"]');"
        + "if(!c) return null;"
        + "var k=Object.keys(c).find(x=>x.startsWith('__reactFiber'));"
        + "var f=c[k]; var res=[]; var seen=new Set();"
        + "function scan(o,d){if(!o||d>6||seen.has(o))return; if(typeof o!=='object')return; seen.add(o);"
        + "try{var keys=Object.keys(o); if(keys.includes('pos')&&keys.includes('vel')){res.push(o);} for(var i=0;i<keys.length;i++){if(keys[i]==='return'||keys[i]==='alternate'||keys[i]==='_owner')continue; scan(o[keys[i]],d+1);}}catch(e){}}"
        + "scan(f.memoizedProps,0); scan(f.memo
