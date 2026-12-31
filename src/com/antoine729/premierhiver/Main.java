package com.antoine729.premierhiver;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.FrameLayout;
import java.io.IOException;

/** Affiche le jeu en ligne (donc toujours à jour) ; sans réseau, sert la copie embarquée à la même adresse, pour garder la partie. */
public class Main extends Activity {
  static final String HOST = "antoine729.github.io", DIR = "/taupes-et-pepites/", URL = "https://" + HOST + DIR;
  FrameLayout box; WebView w; volatile boolean local;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    box = new FrameLayout(this);
    box.setBackgroundColor(Color.parseColor("#22322d"));
    box.setOnApplyWindowInsetsListener((v, i) -> {
      if (Build.VERSION.SDK_INT >= 30) {
        android.graphics.Insets n = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
        v.setPadding(n.left, n.top, n.right, n.bottom);
        return WindowInsets.CONSUMED;
      }
      v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(), i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
      return i.consumeSystemWindowInsets();
    });
    setContentView(box);
    open();
  }

  void open() {
    local = !online();
    w = new WebView(this);
    w.setBackgroundColor(Color.parseColor("#22322d"));
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setTextZoom(100);
    s.setAllowFileAccess(false);
    s.setAllowContentAccess(false);
    ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebResourceRequest r) { return serve(r); }
    });
    w.setWebChromeClient(new WebChromeClient());
    w.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return serve(r); }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (HOST.equals(u.getHost())) return false;
        if ("https".equals(u.getScheme()) || "mailto".equals(u.getScheme()))
          try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
        return true;
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame() && !local) { local = true; v.loadUrl(URL); }
      }
      @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
        box.removeView(v); v.destroy(); open(); return true;
      }
    });
    box.addView(w);
    w.loadUrl(URL);
  }

  boolean online() {
    ConnectivityManager c = getSystemService(ConnectivityManager.class);
    Network n = c.getActiveNetwork();
    NetworkCapabilities k = n == null ? null : c.getNetworkCapabilities(n);
    return k != null && k.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  }

  WebResourceResponse serve(WebResourceRequest r) {
    Uri u = r.getUrl();
    String p = u.getPath();
    if (!"GET".equals(r.getMethod()) || !HOST.equals(u.getHost()) || p == null || !p.startsWith(DIR)) return null;
    if (!local && online()) return null;
    p = p.substring(DIR.length());
    if (p.isEmpty()) p = "index.html";
    String t = p.endsWith(".html") ? "text/html" : p.endsWith(".js") ? "text/javascript" : p.endsWith(".png") ? "image/png" : "application/json";
    try { return new WebResourceResponse(t, t.equals("image/png") ? null : "utf-8", getAssets().open("jeu/" + p)); }
    catch (IOException e) { return null; }
  }

  @Override protected void onPause() { super.onPause(); w.onPause(); }
  @Override protected void onResume() { super.onResume(); w.onResume(); }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else moveTaskToBack(true); }
}
