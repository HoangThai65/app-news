package com.example.newsapp;

public class OfflineArticle {
    private String title;
    private String htmlContent;
    private String key;

    public OfflineArticle() {
        // Firebase cần constructor rỗng
    }

    public OfflineArticle(String title, String htmlContent, String key) {
        this.title = title;
        this.htmlContent = htmlContent;
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public String getKey() {
        return key;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }

    public void setKey(String key) {
        this.key = key;
    }
}
