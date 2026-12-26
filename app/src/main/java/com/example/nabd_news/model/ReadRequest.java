package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

/** Body of POST /api/v1/interactions/read. */
public class ReadRequest {
    @SerializedName("cluster_id")
    private final int clusterId;

    /** Seconds. */
    @SerializedName("dwell_time")
    private final int dwellTime;

    public ReadRequest(int clusterId, int dwellTime) {
        this.clusterId = clusterId;
        this.dwellTime = dwellTime;
    }
}
