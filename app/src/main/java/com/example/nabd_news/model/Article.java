package com.example.nabd_news.model;

import java.io.Serializable;

/**
 * TODO: verify these field names against the real JSON returned by
 * badrchoukri/Moroccan-News-Insight-Backend's articles endpoint, and
 * rename them (or add @SerializedName("...")) if the backend uses
 * different keys — e.g. "urlToImage" instead of "imageUrl", or
 * "created_at" instead of "publishedAt".
 *
 * Implements Serializable so a full Article object can be passed as an
 * Intent extra when we build the explicit-Intent navigation to
 * ArticleDetailActivity in the next phase.
 */
public class Article implements Serializable {
    private int id;
    private String title;
    private String description;
    private String content;
    private String imageUrl;
    private String publishedAt;
    private String sourceName;
    private String url;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
    public String getPublishedAt() { return publishedAt; }
    public String getSourceName() { return sourceName; }
    public String getUrl() { return url; }
}
