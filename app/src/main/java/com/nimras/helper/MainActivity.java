package com.nimras.helper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_PICKER_REQUEST = 41;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences("nimras_helper", MODE_PRIVATE);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFFF7F5FF);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.addJavascriptInterface(new AppBridge(), "NimraApp");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/pdf");
                startActivityForResult(intent, FILE_PICKER_REQUEST);
                return true;
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private class AppBridge {
        @JavascriptInterface
        public String getBackendUrl() {
            return preferences.getString("backend_url", "");
        }

        @JavascriptInterface
        public void configureBackend() {
            runOnUiThread(MainActivity.this::showBackendDialog);
        }
    }

    private void showBackendDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("https://your-app.vercel.app");
        input.setText(preferences.getString("backend_url", ""));
        new AlertDialog.Builder(this)
            .setTitle("Connect the AI tutor")
            .setMessage("Enter the HTTPS address of your deployed backend.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, which) -> {
                String value = input.getText().toString().trim().replaceAll("/+$", "");
                if (!value.isEmpty() && !value.startsWith("https://")) {
                    Toast.makeText(this, "Use a secure https:// address", Toast.LENGTH_LONG).show();
                    return;
                }
                preferences.edit().putString("backend_url", value).apply();
                webView.evaluateJavascript("window.backendChanged && window.backendChanged()", null);
                Toast.makeText(this, value.isEmpty() ? "Backend removed" : "Backend saved", Toast.LENGTH_SHORT).show();
            }).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_PICKER_REQUEST && fileCallback != null) {
            Uri[] result = resultCode == RESULT_OK && data != null && data.getData() != null
                ? new Uri[]{data.getData()} : null;
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
