package com.example.newsapp;

public class SavedArticle {
    private String title;
    private String link;
    private String key; // dùng để xoá

    public SavedArticle() {
        // Firebase cần constructor rỗng
    }

    public SavedArticle(String title, String link) {
        this.title = title;
        this.link = link;
    }

    public SavedArticle(String title, String link, String key) {
        this.title = title;
        this.link = link;
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}

