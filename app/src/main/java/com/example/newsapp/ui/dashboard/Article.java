package com.example.newsapp.ui.dashboard;

public class Article {
    private String id;
    private String title;
    private String link;
    private String pubDate;
    private String content;

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getPubDate() {
        return pubDate;
    }

    public void setPubDate(String pubDate) {
        this.pubDate = pubDate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "Article{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", link='" + link + '\'' +
                ", pubDate='" + pubDate + '\'' +
                ", content='" + content + '\'' +
                '}';
    }

    public Article(String id, String title, String link, String pubDate, String content) {
        this.id = id;
        this.title = title;
        this.link = link;
        this.pubDate = pubDate;
        this.content = content;
    }


}
