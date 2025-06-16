package com.example.newsapp;

public class ReadHistoryItem {
    public String title;
    public String url;
    public long readAt;
    public String id;

    public ReadHistoryItem() {
        // Constructor rỗng cho Firebase
    }

    public ReadHistoryItem(String title, String url, long readAt, String id) {
        this.title = title;
        this.url = url;
        this.readAt = readAt;
        this.id = id;
    }
}
