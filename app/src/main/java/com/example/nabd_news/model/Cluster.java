package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * An event covered by several articles. Covers both schemas of the backend: ClusterSummary
 * (feed) and ClusterDetail, which has the same fields plus the articles.
 */
public class Cluster implements Serializable {
    @SerializedName("cluster_id")
    private int clusterId;

    @SerializedName("topic_label")
    private String topicLabel;

    private String category;
    private String keywords;
    private String headline;

    @SerializedName("article_count")
    private int articleCount;

    private List<String> sources;

    @SerializedName("ai_summary")
    private String aiSummary;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("published_at")
    private String publishedAt;

    // ClusterDetail only
    private List<Article> articles;

    public int getClusterId() { return clusterId; }
    public String getTopicLabel() { return topicLabel; }
    public String getCategory() { return category; }
    public String getKeywords() { return keywords; }
    public String getHeadline() { return headline; }
    public int getArticleCount() { return articleCount; }
    public List<String> getSources() { return sources != null ? sources : Collections.emptyList(); }
    public String getAiSummary() { return aiSummary; }
    public String getImageUrl() { return imageUrl; }
    public String getPublishedAt() { return publishedAt; }
    public List<Article> getArticles() { return articles != null ? articles : Collections.emptyList(); }
}
