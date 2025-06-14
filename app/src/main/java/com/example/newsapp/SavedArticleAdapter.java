package com.example.newsapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class SavedArticleAdapter extends RecyclerView.Adapter<SavedArticleAdapter.ViewHolder> {

    private List<SavedArticle> articles;
    private String userId;

    public SavedArticleAdapter(List<SavedArticle> articles, String userId) {
        this.articles = articles;
        this.userId = userId;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView urlText;
        Button btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            urlText = itemView.findViewById(R.id.textViewUrl);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public SavedArticleAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_article, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedArticleAdapter.ViewHolder holder, int position) {
        SavedArticle article = articles.get(position);
        holder.urlText.setText(article.getTitle());

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("url", article.getLink()); // ✅ đúng key
            intent.putExtra("titleTinTuc", article.getTitle());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (article.getKey() == null || userId == null) {
                Toast.makeText(v.getContext(), "Không thể xoá: key hoặc userId rỗng", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseDatabase.getInstance()
                    .getReference("users")
                    .child(userId)
                    .child("savedArticles")
                    .child(article.getKey())
                    .removeValue()
                    .addOnSuccessListener(unused -> {
                        int currentPosition = holder.getAdapterPosition();
                        if (currentPosition != RecyclerView.NO_POSITION && currentPosition < articles.size()) {
                            articles.remove(currentPosition);
                            notifyItemRemoved(currentPosition);
                        }
                        Toast.makeText(v.getContext(), "Đã xoá bài viết", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(v.getContext(), "Lỗi khi xoá: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }
}
