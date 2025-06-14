package com.example.newsapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SavedArticlesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<SavedArticle> savedArticles = new ArrayList<>();
    private SavedArticleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_articles);

        recyclerView = findViewById(R.id.recyclerViewSaved);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        adapter = new SavedArticleAdapter(savedArticles, uid);
        recyclerView.setAdapter(adapter);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> finish());
        loadSavedArticles();
    }

    private void loadSavedArticles() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("savedArticles");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                TextView textNoSaved = findViewById(R.id.textNoSaved);

                savedArticles.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    SavedArticle article = child.getValue(SavedArticle.class);
                    if (article != null && article.getLink() != null) {
                        article.setKey(child.getKey());
                        savedArticles.add(article);
                    }
                }

// ✅ Hiển thị hoặc ẩn dòng "Không có bài viết nào"
                if (savedArticles.isEmpty()) {
                    textNoSaved.setVisibility(View.VISIBLE);
                } else {
                    textNoSaved.setVisibility(View.GONE);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SavedArticlesActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
