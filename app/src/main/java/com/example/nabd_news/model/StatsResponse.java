package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

/** Response of GET /api/v1/stats. */
public class StatsResponse {
    @SerializedName("total_articles")
    private int totalArticles;

    @SerializedName("total_clusters")
    private int totalClusters;

    @SerializedName("total_sources")
    private int totalSources;

    public int getTotalArticles() { return totalArticles; }
    public int getTotalClusters() { return totalClusters; }
    public int getTotalSources() { return totalSources; }
}
