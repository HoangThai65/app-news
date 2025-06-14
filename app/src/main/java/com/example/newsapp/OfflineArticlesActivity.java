package com.example.newsapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class OfflineArticlesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView txtEmpty;
    private List<OfflineArticle> articleList = new ArrayList<>();
    private OfflineArticleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_articles);

        recyclerView = findViewById(R.id.recyclerViewOffline);
        txtEmpty = findViewById(R.id.txtEmptyOffline);
        adapter = new OfflineArticleAdapter(articleList, this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadOfflineArticles();
    }

    private void loadOfflineArticles() {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(Utils.getCurrentUserUid())
                .child("offlineArticles");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                articleList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String key = child.getKey();
                    String title = child.child("key").getValue(String.class);
                    String content = child.child("content").getValue(String.class);
                    if (title != null && content != null) {
                        articleList.add(new OfflineArticle(key, title, content));
                    }
                }
                adapter.notifyDataSetChanged();
                txtEmpty.setText(articleList.isEmpty() ? "Không có bài viết nào được lưu" : "");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
