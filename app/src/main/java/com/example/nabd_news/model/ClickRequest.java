package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

/** Body of POST /api/v1/interactions/click. */
public class ClickRequest {
    /** Values of the backend's EventType that the app sends. */
    public static final String CLICK = "click";
    public static final String VISIT_SOURCE = "visit_source";

    @SerializedName("cluster_id")
    private final int clusterId;

    @SerializedName("event_type")
    private final String eventType;

    public ClickRequest(int clusterId, String eventType) {
        this.clusterId = clusterId;
        this.eventType = eventType;
    }
}
