package com.example.newsapp;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class OfflineArticleAdapter extends RecyclerView.Adapter<OfflineArticleAdapter.ViewHolder> {
    private final List<OfflineArticle> articles;
    private final Context context;

    public OfflineArticleAdapter(List<OfflineArticle> articles, Context context) {
        this.articles = articles;
        this.context = context;
    }

    @NonNull
    @Override
    public OfflineArticleAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_offline_article, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OfflineArticleAdapter.ViewHolder holder, int position) {
        OfflineArticle article = articles.get(position);
        holder.txtTitle.setText(article.getTitle());

        holder.itemView.setOnClickListener(v -> {
            try {
                File tempFile = new File(context.getCacheDir(), "temp_article.html");
                FileOutputStream fos = new FileOutputStream(tempFile);
                fos.write(article.getHtmlContent().getBytes(StandardCharsets.UTF_8));
                fos.close();

                Intent intent = new Intent(context, ReadOfflineArticleActivity.class);
                intent.putExtra("filePath", tempFile.getAbsolutePath());
                context.startActivity(intent);
            } catch (IOException e) {
                Toast.makeText(context, "Lỗi khi chuẩn bị bài viết", Toast.LENGTH_SHORT).show();
                Log.e("OfflineAdapter", "File error", e);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            FirebaseDatabase.getInstance().getReference("users")
                    .child(Utils.getCurrentUserUid())
                    .child("offlineArticles")
                    .child(article.getKey())
                    .removeValue();
            articles.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle;
        Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtOfflineTitle);
            btnDelete = itemView.findViewById(R.id.btnOfflineDelete);
        }
    }
}