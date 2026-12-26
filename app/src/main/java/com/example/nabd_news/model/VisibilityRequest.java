package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

/** Body of POST /api/v1/interactions/visibility. */
public class VisibilityRequest {
    /** Lowest card reached in the feed; the first one is 1. */
    @SerializedName("max_scroll_index")
    private final int maxScrollIndex;

    public VisibilityRequest(int maxScrollIndex) {
        this.maxScrollIndex = maxScrollIndex;
    }
}
