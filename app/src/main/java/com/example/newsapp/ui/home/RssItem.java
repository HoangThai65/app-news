package com.example.newsapp.ui.home;

public class RssItem {
    private final String title;
    private final String link;
    private final String imageUrl;

    public RssItem(String title, String link, String imageUrl) {
        this.title = title;
        this.link = link;
        this.imageUrl = imageUrl;
    }

    public String getTitle() { return title; }
    public String getLink() { return link; }
    public String getImageUrl() { return imageUrl; }
}
