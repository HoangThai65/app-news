package com.example.newsapp.ui.notifications;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.newsapp.DetailActivity;
import com.example.newsapp.R;
import com.example.newsapp.ReadHistoryItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReadHistoryAdapter extends RecyclerView.Adapter<ReadHistoryAdapter.ViewHolder> {

    private List<ReadHistoryItem> historyList;
    private Context context;

    public ReadHistoryAdapter(List<ReadHistoryItem> historyList, Context context) {
        this.historyList = historyList;
        this.context = context;
    }

    public void setData(List<ReadHistoryItem> newList) {
        this.historyList.clear();
        this.historyList.addAll(newList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_read_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReadHistoryItem item = historyList.get(position);
        holder.txtTitle.setText(item.title);

        String dateStr = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date(item.readAt));
        holder.txtDate.setText("Đã đọc: " + dateStr);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("url", item.url);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }
}
