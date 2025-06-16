package com.example.newsapp.ui.home;

public class RssItem {
    private final String title;
    private final String link;
    private final String imageUrl;
    private final String pubDate;

    public RssItem(String title, String link, String imageUrl, String pubDate) {
        this.title = title;
        this.link = link;
        this.imageUrl = imageUrl;
        this.pubDate = pubDate;
    }

    public String getTitle() { return title; }
    public String getLink() { return link; }
    public String getImageUrl() { return imageUrl; }
    public String getPubDate() { return pubDate; }
}