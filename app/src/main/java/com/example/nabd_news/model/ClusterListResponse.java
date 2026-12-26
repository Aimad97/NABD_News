package com.example.nabd_news.model;

import java.util.List;

/** Paginated response of GET /api/v1/clusters. */
public class ClusterListResponse {
    private PaginationMeta meta;
    private List<Cluster> clusters;

    public PaginationMeta getMeta() { return meta; }
    public List<Cluster> getClusters() { return clusters; }
}
