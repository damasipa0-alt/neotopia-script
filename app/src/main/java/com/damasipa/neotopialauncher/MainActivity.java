package com.damasipa.neotopialauncher;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    WebView webView;

    String neoJs = """
    (function(){
    if(document.getElementById('neo-menu')) return;
    var m=document.createElement('div');
    m.id='neo-menu';
    m.style.cssText='position:fixed;top:10px;right:10px;z-index:999999;background:#111827;color:white;padding:10px;border-radius:12px;font-size:13px;width:200px;';
    m.innerHTML='<b>NEO MENU</b><br><br>'
    +'<button id="neo-cari" style="width:100%;padding:9px;background:#f59e0b;color:white;border:none;border-radius:8px;margin-bottom:6px;">CARI PLAYER ASLI</button>'
    +'<button id="neo-tes" style="width:100%;padding:9px;background:#22c55e;color:white;border:none;border-radius:8px;margin-bottom:6px;">TES GESER +20</button>'
    +'<button id="neo-fly" style="width:100%;padding:9px;background:#3b82f6;color:white;border:none;border-radius:8px;">FLY: OFF</button><br><br>'
    +'<div id="neo-log" style="font-size:11px;color:#a7f3d0;">Siap. Masuk KIMARCADE dulu.</div>';
    document.body.appendChild(m);
    function neoScan(){
    var c=document.querySelector('canvas[aria-label="Game world"]');
    if(!c) return null;
    var k=Object.keys(c).find(x=>x.startsWith('__reactFiber'));
    var f=c[k]; var res=[]; var seen=new Set();
    function scan(o,d){
    if(!o||d>6||seen.has(o)) return;
    if(typeof o!=='object') return;
    seen.add(o);
    try{
    var keys=Object.keys(o);
    if(keys.includes('pos')&&keys.includes('vel')){res.push(o);}
    for(var i=0;i<keys.length;i++){
    if(keys[i]==='return'||keys[i]==='alternate'||keys[i]==='_owner') continue;
    scan(o[keys[i]],d+1);
    }
    }catch(e){}
    }
    scan(f.memoizedProps,0);
    scan(f.memoizedState,0);
    var node=f; var cnt=0;
    while(node&&cnt<100){
    scan(node.memoizedProps,0);
    scan(node.memoizedState,0);
    node=node.return; cnt++;
    }
    return res;
    }
    document.getElementById('neo-cari').onclick=function(){
    var log=document.getElementById('neo-log');
    if(window._neoNungguJalan){
    var baru=neoScan();
    if(!baru){log.innerText='Scan gagal'; return;}
    var berubah=[];
    for(var i=0;i<baru.length;i++){
    if(window._neoAwal[i]!==baru[i].pos.x+','+baru[i].pos.y){berubah.push(baru[i]);}
    }
    if(berubah.length===0){log.innerText='Ga ada yg berubah. Jalan dulu 3 langkah, pencet lagi.'; return;}
    window._NEO_TARGET=berubah[0];
    window._neoNungguJalan=false;
    log.innerText='KETEMU! Berubah:'+berubah.length+' Player x:'+window._NEO_TARGET.pos.x+' y:'+window._NEO_TARGET.pos.y;
    return;
    }
    var awal=neoScan();
    if(!awal){log.innerText='Canvas ga ketemu. Masuk KIMARCADE dulu.'; return;}
    window._neoAwal=awal.map(function(o){return o.pos.x+','+o.pos.y;});
    window._neoNungguJalan=true;
    log.innerText='KECATAT '+awal.length+' objek. JALAN 3 LANGKAH! Terus pencet CARI lagi.';
    };
    document.getElementById('neo-tes').onclick=function(){
    var log=document.getElementById('neo-log');
    var t=window._NEO_TARGET;
    if(!t){log.innerText='Cari player dulu!'; return;}
    var ox=t.pos.x; t.pos.x=ox+20;
    log.innerText='GESER +20 dari '+ox+' ke '+t.pos.x;
    setTimeout(function(){t.pos.x=ox; log.innerText='Balik ke '+ox+'. Kalau tadi gerak = KETEMU!';},1000);
    };
    var flyOn=false; var flyTimer=null;
    document.getElementById('neo-fly').onclick=function(){
    var log=document.getElementById('neo-log');
    var t=window._NEO_TARGET;
    if(!t){log.innerText='Cari player dulu sebelum FLY!'; return;}
    flyOn=!flyOn;
    this.innerText='FLY: '+(flyOn?'ON':'OFF');
    if(flyOn){
    log.innerText='FLY ON';
    flyTimer=setInterval(function(){try{if(t.vel){t.vel.y=-2; t.pos.y-=3;}}catch(e){}},50);
    }else{clearInterval(flyTimer); log.innerText='FLY OFF';}
    };
    })();
    """;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        view.evaluateJavascript(neoJs, null);
                    }
                }, 2500);
            }
        });
        webView.loadUrl("https://playneotopia.com");
    }
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
