package com.example.newsapp;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ReadOfflineArticleActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read_offline);

        webView = findViewById(R.id.webViewOffline);

        String filePath = getIntent().getStringExtra("filePath");

        if (filePath == null || filePath.trim().isEmpty()) {
            Toast.makeText(this, "Không có nội dung để hiển thị", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String htmlContent = "";

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                htmlContent = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Không thể đọc nội dung", Toast.LENGTH_LONG).show();
            Log.e("ReadArticle", "Lỗi đọc file", e);
            finish();
            return;
        }

        // Cài đặt WebView
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        try {
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi hiển thị bài viết", Toast.LENGTH_SHORT).show();
            Log.e("WebViewError", "Lỗi load bài viết offline", e);
            finish();
        }
    }
}
