package it.premium.app;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MainActivity extends Activity {
  private static final String HOME = "file:///android_asset/home.html";
  private final Set<String> ads = ConcurrentHashMap.newKeySet();
  private WebView web;
  private FrameLayout root;
  private View full;
  private WebChromeClient.CustomViewCallback fullDone;
  private boolean onlyIta;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    loadAds();
    root = new FrameLayout(this);
    LinearLayout column = new LinearLayout(this);
    column.setOrientation(LinearLayout.VERTICAL);
    column.setFitsSystemWindows(true);
    column.setBackgroundColor(Color.rgb(10, 16, 32));
    LinearLayout bar = new LinearLayout(this);
    Button home = new Button(this);
    home.setText("Home");
    home.setOnClickListener(v -> web.loadUrl(HOME));
    Button ita = new Button(this);
    ita.setText("Solo ITA: no");
    ita.setOnClickListener(v -> {
      onlyIta = !onlyIta;
      ita.setText("Solo ITA: " + (onlyIta ? "sì" : "no"));
      web.reload();
    });
    bar.addView(home);
    bar.addView(ita);
    web = new WebView(this);
    column.addView(bar);
    column.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
    root.addView(column);
    setContentView(root);

    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        if (!isAd(r.getUrl().getHost())) return null;
        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        String s = r.getUrl().getScheme();
        boolean webPage = "http".equals(s) || "https".equals(s) || r.getUrl().toString().equals(HOME);
        return !webPage || isAd(r.getUrl().getHost());
      }
      @Override public void onPageFinished(WebView v, String url) {
        if (!url.startsWith("http")) return;
        v.evaluateJavascript(asset("theme.js"), null);
        if (onlyIta) v.evaluateJavascript(asset("ita.js"), null);
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public void onShowCustomView(View view, CustomViewCallback done) {
        full = view;
        fullDone = done;
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        view.setBackgroundColor(Color.BLACK);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
      }
      @Override public void onHideCustomView() {
        if (full == null) return;
        root.removeView(full);
        full = null;
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        getWindow().getDecorView().setSystemUiVisibility(0);
        fullDone.onCustomViewHidden();
      }
    });
    web.loadUrl(HOME);
  }

  // elenco pubblico di domini pubblicitari, scaricato all'avvio
  private void loadAds() {
    new Thread(() -> {
      try (BufferedReader in = new BufferedReader(new InputStreamReader(new URL(
          "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts").openStream()))) {
        for (String line; (line = in.readLine()) != null; )
          if (line.startsWith("0.0.0.0 ")) ads.add(line.substring(8).trim());
      } catch (IOException ignored) { }
    }).start();
  }

  private boolean isAd(String host) {
    while (host != null && host.contains(".")) {
      if (ads.contains(host)) return true;
      host = host.substring(host.indexOf('.') + 1);
    }
    return false;
  }

  private String asset(String name) {
    try (InputStream in = getAssets().open(name)) {
      return new Scanner(in, "UTF-8").useDelimiter("\\A").next();
    } catch (IOException e) { return ""; }
  }

  @Override public void onBackPressed() {
    if (full != null) web.getWebChromeClient().onHideCustomView();
    else if (web.canGoBack()) web.goBack();
    else super.onBackPressed();
  }
}
