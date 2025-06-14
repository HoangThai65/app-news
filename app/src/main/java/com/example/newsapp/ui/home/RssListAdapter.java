package com.example.newsapp.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.newsapp.R;
import java.util.List;

public class RssListAdapter extends RecyclerView.Adapter<RssListAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(RssItem item);
    }

    private List<RssItem> rssItems;
    private  OnItemClickListener listener;

    public RssListAdapter(List<RssItem> items, OnItemClickListener listener) {
        this.rssItems = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rss, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RssItem item = rssItems.get(position);
        holder.title.setText(item.getTitle());
        Glide.with(holder.imageView.getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.imageView);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return rssItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            imageView = itemView.findViewById(R.id.imgThumb);
        }
    }
    // Thêm method này để cập nhật dữ liệu
    public void updateItems(List<RssItem> newItems) {
        this.rssItems.clear();
        this.rssItems.addAll(newItems);
        notifyDataSetChanged();
    }
}