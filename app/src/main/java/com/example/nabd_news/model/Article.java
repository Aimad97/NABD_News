package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * Matches ArticleRow from the Moroccan News Discovery API (/api/v1/articles).
 */
public class Article implements Serializable {
    private int id;

    @SerializedName("cluster_id")
    private Integer clusterId;

    private String title;
    private String source;
    private String url;

    @SerializedName("published_date")
    private String publishedDate;

    @SerializedName("scraped_at")
    private String scrapedAt;

    @SerializedName("run_at")
    private String runAt;

    // Optional fields kept for UI compatibility if populated later
    private String description;
    private String content;
    private String imageUrl;

    public int getId() { return id; }
    public Integer getClusterId() { return clusterId; }
    public String getTitle() { return title; }
    public String getSourceName() { return source; }
    public String getUrl() { return url; }
    public String getPublishedAt() { return publishedDate != null ? publishedDate : scrapedAt; }
    public String getScrapedAt() { return scrapedAt; }
    public String getRunAt() { return runAt; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
}
