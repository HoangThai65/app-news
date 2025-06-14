package com.example.newsapp;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ReadOfflineArticleActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_read_offline);

        webView = findViewById(R.id.webViewOffline);

        String htmlContent = getIntent().getStringExtra("htmlContent");

        if (htmlContent == null || htmlContent.trim().isEmpty()) {
            Toast.makeText(this, "Không có nội dung để hiển thị", Toast.LENGTH_LONG).show();
            finish(); // Quay lại nếu không có dữ liệu
            return;
        }

        // Thiết lập WebView an toàn và tốt hơn
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);  // nếu bạn cần xử lý JS
        webSettings.setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }
}