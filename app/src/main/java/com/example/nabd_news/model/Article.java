package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * An article of the Moroccan News Discovery API: ArticleRow (/api/v1/articles) or ArticleDetail
 * (articles of a cluster), which has an image and a preview but neither id nor cluster_id.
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

    /** First 500 characters of the article. */
    @SerializedName("body_preview")
    private String description;

    @SerializedName("image_url")
    private String imageUrl;

    // Not sent by the API; kept because saved favorites have it
    private String content;

    // No-arg constructor: used by Gson when deserializing the backend JSON.
    public Article() {
    }

    // All-args constructor: used by data/ArticleMapper to rebuild an Article
    // from a saved FavoriteArticle (Room) so it can be reopened in the detail screen.
    public Article(int id, String title, String description, String content,
                   String imageUrl, String publishedAt, String sourceName, String url) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.content = content;
        this.imageUrl = imageUrl;
        this.publishedDate = publishedAt;
        this.source = sourceName;
        this.url = url;
    }

    public int getId() { return id; }
    public Integer getClusterId() { return clusterId; }
    public void setClusterId(int clusterId) { this.clusterId = clusterId; }
    public String getTitle() { return title; }
    public String getSourceName() { return source; }
    public String getUrl() { return url; }
    public String getPublishedAt() { return publishedDate != null && !publishedDate.isEmpty() ? publishedDate : scrapedAt; }
    public String getScrapedAt() { return scrapedAt; }
    public String getRunAt() { return runAt; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
}
