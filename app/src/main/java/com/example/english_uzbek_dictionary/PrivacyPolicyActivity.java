package com.example.english_uzbek_dictionary;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class PrivacyPolicyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Privacy Policy");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationContentDescription(R.string.navigation_up);
        toolbar.setNavigationOnClickListener(v -> finish());

        // WebView
        WebView webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);

        // JavaScript interfeys – linkni nusxalash va brauzerga yuborish
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void copyLink(String url) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    ClipData clip = ClipData.newPlainText("Copied Link", url);
                    clipboard.setPrimaryClip(clip);
                }

                runOnUiThread(() ->
                        Toast.makeText(PrivacyPolicyActivity.this,
                                "Link copied! Opening in browser...", Toast.LENGTH_SHORT).show()
                );

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            }
        }, "Android");

        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/policy_privacy.html");
    }
}