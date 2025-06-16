package com.example.newsapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

public class DetailActivity extends AppCompatActivity {

    private WebView webView;
    private Button btnSave, btnDownload, btnShare;
    private String link;
    private ImageButton btnBack;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    private boolean isFirstLoaded = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        FloatingActionButton fabMenu = findViewById(R.id.fabMenu);
        LinearLayout bottomButtonLayout = findViewById(R.id.bottomButtonLayout);

        fabMenu.setOnClickListener(v -> {
            if (bottomButtonLayout.getVisibility() == View.GONE) {
                bottomButtonLayout.setVisibility(View.VISIBLE);
            } else {
                bottomButtonLayout.setVisibility(View.GONE);
            }
        });
        bottomButtonLayout.setAlpha(0f);
        bottomButtonLayout.setVisibility(View.VISIBLE);
        bottomButtonLayout.animate().alpha(1f).setDuration(300).start();
        // Ánh xạ View
        webView = findViewById(R.id.webtintuc);

        FloatingActionButton btnSave = findViewById(R.id.btnSave);
        FloatingActionButton btnDownload = findViewById(R.id.btnDownload);
        FloatingActionButton btnShare = findViewById(R.id.btnShare);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());
        // Firebase
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userRef = FirebaseDatabase.getInstance().getReference("users").child(mAuth.getUid());

        // Lấy link từ intent
        Intent intent = getIntent();
        link = intent.getStringExtra("url");
        if (link == null || link.isEmpty()) {
            Toast.makeText(this, "Link không hợp lệ!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load web
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl(link);

        // Nút Lưu bài viết
        btnSave.setOnClickListener(v -> {
            webView.evaluateJavascript(
                    "(function() { return document.title; })();",
                    value -> {
                        String title = value != null ? value.replaceAll("^\"|\"$", "") : "Bài viết";
                        String key = userRef.child("savedArticles").push().getKey();
                        if (key != null) {
                            SavedArticle article = new SavedArticle(title, link, key);
                            userRef.child("savedArticles").child(key).setValue(article)
                                    .addOnSuccessListener(unused ->
                                            Toast.makeText(this, "Đã lưu bài viết!", Toast.LENGTH_SHORT).show())
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Lỗi khi lưu bài viết!", Toast.LENGTH_SHORT).show());
                        }
                    }
            );
        });

        btnDownload.setOnClickListener(v -> {
            webView.evaluateJavascript(
                    "(function() { return JSON.stringify({title: document.title, content: document.documentElement.outerHTML}); })();",
                    raw -> {
                        try {
                            // Xử lý JSON string bị escape
                            String jsonString = raw.replaceAll("^\"|\"$", "")
                                    .replace("\\\\", "\\")
                                    .replace("\\\"", "\"");

                            JSONObject json = new JSONObject(jsonString);
                            String htmlTitle = json.getString("title");
                            String htmlContent = json.getString("content");

                            // Nếu userRef chưa gán, gán lại
                            if (userRef == null) {
                                FirebaseAuth mAuth = FirebaseAuth.getInstance();
                                userRef = FirebaseDatabase.getInstance().getReference("users").child(mAuth.getUid());
                            }

                            String key = userRef.child("offlineArticles").push().getKey();
                            if (key != null) {
                                OfflineArticle article = new OfflineArticle(htmlTitle, htmlContent, key);
                                userRef.child("offlineArticles").child(key).setValue(article)
                                        .addOnSuccessListener(unused ->
                                                Toast.makeText(this, "Đã tải offline!", Toast.LENGTH_SHORT).show())
                                        .addOnFailureListener(e ->
                                                Toast.makeText(this, "Tải offline thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                            } else {
                                Toast.makeText(this, "Lỗi tạo key!", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(this, "Lỗi xử lý HTML: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
            );
        });


        // Nút chia sẻ
        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, link);
            startActivity(Intent.createChooser(shareIntent, "Chia sẻ bài viết qua"));
        });
        // lUU LICH SU DOC TIN TUC
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                if (isFirstLoaded) {
                    isFirstLoaded = false;

                    userRef.child("readHistory").orderByChild("url").equalTo(link)
                            .get()
                            .addOnSuccessListener(snapshot -> {
                                if (snapshot.exists()) {
                                    // Bài đã tồn tại -> cập nhật thời gian đọc mới nhất
                                    for (DataSnapshot itemSnap : snapshot.getChildren()) {
                                        itemSnap.getRef().child("readAt").setValue(System.currentTimeMillis());
                                    }
                                } else {
                                    // Chưa tồn tại -> tạo mục mới
                                    webView.evaluateJavascript(
                                            "(function() { return document.title; })();",
                                            value -> {
                                                String title = value != null ? value.replaceAll("^\"|\"$", "") : "Bài viết";
                                                String key = userRef.child("readHistory").push().getKey();
                                                if (key != null) {
                                                    ReadHistoryItem historyItem = new ReadHistoryItem(title, link, System.currentTimeMillis(), key);
                                                    userRef.child("readHistory").child(key).setValue(historyItem);
                                                }
                                            }
                                    );
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(DetailActivity.this, "Lỗi kiểm tra lịch sử: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.e("FirebaseError", "Lỗi kiểm tra lịch sử", e);
                            });
                }
            }
        });

    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
