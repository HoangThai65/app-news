package com.example.newsapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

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
            Intent intent = new Intent(context, ReadOfflineArticleActivity.class);
            intent.putExtra("htmlContent", article.getContent());
            context.startActivity(intent);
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
