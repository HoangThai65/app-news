package com.example.newsapp;


import com.google.firebase.database.Exclude;

public class SavedArticle {
    private String title;
    private String link;

    @Exclude
    private String key; // Không lưu vào Firebase

    public SavedArticle() {}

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

    @Exclude
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}