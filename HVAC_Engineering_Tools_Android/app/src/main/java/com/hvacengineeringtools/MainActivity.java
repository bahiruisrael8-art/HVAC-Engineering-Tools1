package com.hvacengineeringtools;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;
import android.text.InputType;
import android.view.ViewGroup;
import android.graphics.Color;
import android.net.Uri;

public class MainActivity extends Activity {
    private WebView webView;
    private static final String HOME = "file:///android_asset/index.html";
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("hvac_app", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(16,42,67));
        getWindow().setNavigationBarColor(Color.rgb(16,42,67));
        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        webView.setBackgroundColor(Color.rgb(246,249,252));
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AppBridge(), "HVACApp");
        setContentView(webView);
        webView.loadUrl(HOME);
    }

    private class AppBridge {
        @JavascriptInterface public void openOffline() {
            runOnUiThread(() -> webView.loadUrl(HOME));
        }
        @JavascriptInterface public void configureOnline() {
            runOnUiThread(() -> showOnlineDialog());
        }
        @JavascriptInterface public String savedOnlineUrl() {
            return prefs.getString("online_url", "");
        }
    }

    private void showOnlineDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint("https://your-hvac-site.example.com");
        input.setText(prefs.getString("online_url", ""));
        new AlertDialog.Builder(this)
            .setTitle("Connect your online Flask website")
            .setMessage("Paste the HTTPS address where you deploy your Flask project.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Clear", (d, w) -> prefs.edit().remove("online_url").apply())
            .setPositiveButton("Connect", (d, w) -> {
                String url = input.getText().toString().trim();
                Uri uri = Uri.parse(url);
                if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                    Toast.makeText(this, "Please enter a valid HTTPS website URL.", Toast.LENGTH_LONG).show();
                    return;
                }
                prefs.edit().putString("online_url", url).apply();
                webView.loadUrl(url);
            }).show();
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else if (webView != null && !HOME.equals(webView.getUrl())) webView.loadUrl(HOME);
        else super.onBackPressed();
    }
}
