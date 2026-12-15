package com.neo.launcher;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    WebView webView;

    String neoJs = "(function(){"
    + "if(document.getElementById('neo-menu')) return;"
    + "var box=document.createElement('div');"
    + "box.id='neo-menu';"
    + "box.style.cssText='position:fixed;top:10px;right:10px;z-index:9999999;background:#111827;color:#fff;padding:12px;border-radius:12px;width:220px;font-family:sans-serif;font-size:13px;box-shadow:0 0 12px #000;';"
    + "box.innerHTML='<b>NEO MENU</b><br><span style=\"font-size:11px;color:#9ca3af\">Fix Launcher - No DevTools</span><br><br>'"
    + "+'<button id=\"neo-cari\" style=\"width:100%;padding:9px;background:#f59e0b;color:#000;border:none;border-radius:8px;font-weight:bold;\">1. CARI PLAYER ASLI</button><br><br>'"
    + "+'<button id=\"neo-geser\" style=\"width:100%;padding:9px;background:#22c55e;color:#fff;border:none;border-radius:8px;font-weight:bold;\">2. TES GESER +20</button><br><br>'"
    + "+'<button id=\"neo-fly\" style=\"width:100%;padding:9px;background:#3b82f6;color:#fff;border:none;border-radius:8px;font-weight:bold;\">3. FLY: OFF</button><br><br>'"
    + "+'<div id=\"neo-log\" style=\"font-size:11px;line-height:1.4;background:#000;padding:8px;border-radius:8px;color:#a7f3d0;min-height:60px;\">Siap.<br>Masuk KIMARCADE dulu, keluar dari pintu.</div>';"
    + "document.body.appendChild(box);"
    + "function neoLog(t){document.getElementById('neo-log').innerHTML=t;}"
    + "function neoScan(){"
    + "var c=document.querySelector('canvas[aria-label=\"Game world\"]');"
    + "if(!c) return null;"
    + "var k=Object.keys(c).find(x=>x.indexOf('__reactFiber')===0);"
    + "if(!k) return null;"
    + "var f=c[k]; var res=[]; var seen=new Set();"
    + "function scan(o,d){if(!o||d>6||seen.has(o))return; if(typeof o!=='object')return; seen.add(o);"
    + "try{var ks=Object.keys(o); if(ks.indexOf('pos')>=0&&ks.indexOf('vel')>=0){res.push(o);} for(var i=0;i<ks.length;i++){if(ks[i]==='return'||ks[i]==='alternate'||ks[i]==='_owner')continue; scan(o[ks[i]],d+1);}}catch(e){}}"
    + "scan(f.memoizedProps,0); scan(f.memoizedState,0);"
    + "var n=f; var cnt=0; while(n&&cnt<100){scan(n.memoizedProps,0); scan(n.memoizedState,0); n=n.return; cnt++;}"
    + "return res;"
    + "}"
    // TOMBOL 1 - CARI PLAYER ASLI
    + "document.getElementById('neo-cari').onclick=function(){"
    + "try{"
    + "var r1=neoScan(); if(!r1){neoLog('Canvas ga ketemu.<br>Masuk KIMARCADE dulu!');return;}"
    + "window._NEO_AWAL=r1.map(function(o){return o.pos.x+','+o.pos.y;});"
    + "neoLog('AWAL ke-rekam: '+r1.length+' objek.<br><br><b>SEKARANG JALAN 3-4 LANGKAH KE KANAN!</b><br>Terus pencet tombol 2.');"
    + "}catch(e){neoLog('Error cari: '+e.message);}"
    + "};"
    // TOMBOL 2 - TES GESER
    + "document.getElementById('neo-geser').onclick=function(){"
    + "try{"
    + "var r2=neoScan(); if(!r2){neoLog('Canvas ga ketemu.');return;}"
    + "var baru=r2.map(function(o){return o.pos.x+','+o.pos.y;});"
    + "var idx=-1; for(var i=0;i<baru.length;i++){if(window._NEO_AWAL&&window._NEO_AWAL[i]!==baru[i]){idx=i;break;}}"
    + "if(idx===-1){neoLog('Ga ada yang berubah.<br>Lu belum jalan ya? Pencet tombol 1, jalan dulu, baru tombol 2.');return;}"
    + "window._NEO_TARGET=r2[idx];"
    + "var ox=window._NEO_TARGET.pos.x; window._NEO_TARGET.pos.x=ox+20;"
    + "neoLog('KETEMU! Player index '+idx+'<br>Pos: '+ox+','+window._NEO_TARGET.pos.y+'<br>GESER +20! Liat karakter lu!');"
    + "setTimeout(function(){window._NEO_TARGET.pos.x=ox; neoLog('KETEMU! Index '+idx+'<br>Udah dibalikin ke '+ox+'<br>Kalau tadi karakter lu geser, berarti BERHASIL!');},1000);"
    + "}catch(e){neoLog('Error geser: '+e.message);}"
    + "};"
    // TOMBOL 3 - FLY (baru aktif kalau tes geser berhasil)
    + "var flyOn=false;"
    + "document.getElementById('neo-fly').onclick=function(){"
    + "if(!window._NEO_TARGET){neoLog('Cari player dulu!<br>Pencet tombol 1, jalan, pencet tombol 2.');return;}"
    + "flyOn=!flyOn; this.innerText='3. FLY: '+(flyOn?'ON':'OFF');"
    + "if(flyOn){neoLog('FLY ON (tes)<br>Player di-lock di Y.<br>Coba jalan, harusnya melayang.');"
    + "window._NEO_FLY=setInterval(function(){try{if(window._NEO_TARGET){window._.loadUrl("https://playneotopia.com/");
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
