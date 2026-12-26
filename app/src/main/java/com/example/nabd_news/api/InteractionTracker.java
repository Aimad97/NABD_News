package com.example.nabd_news.api;

import androidx.annotation.NonNull;

import com.example.nabd_news.model.ClickRequest;
import com.example.nabd_news.model.ReadRequest;
import com.example.nabd_news.model.VisibilityRequest;

import java.util.function.Supplier;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Tells the backend what the user opens and reads, for its recommendations. Works in the
 * background: a failure is ignored and never disturbs the reading. The server itself drops
 * duplicates sent within five minutes.
 */
public class InteractionTracker {

    /** Under this, the user only passed by (same rule as the web app). */
    private static final int MIN_READ_SECONDS = 3;

    private final ApiService api;
    private final Supplier<String> token;

    /** @param token gives the session token, or null when nobody is logged in */
    public InteractionTracker(ApiService api, Supplier<String> token) {
        this.api = api;
        this.token = token;
    }

    public void clusterOpened(int clusterId) {
        if (loggedIn()) send(api.recordClick(bearer(), new ClickRequest(clusterId, ClickRequest.CLICK)));
    }

    public void sourceVisited(int clusterId) {
        if (loggedIn()) send(api.recordClick(bearer(), new ClickRequest(clusterId, ClickRequest.VISIT_SOURCE)));
    }

    public void clusterRead(int clusterId, int seconds) {
        if (loggedIn() && seconds >= MIN_READ_SECONDS) {
            send(api.recordRead(bearer(), new ReadRequest(clusterId, seconds)));
        }
    }

    /** @param lowestCard position of the lowest card seen in the feed; the first one is 1 */
    public void feedSeen(int lowestCard) {
        if (loggedIn()) send(api.recordVisibility(bearer(), new VisibilityRequest(lowestCard)));
    }

    private boolean loggedIn() {
        return token.get() != null;
    }

    private String bearer() {
        return "Bearer " + token.get();
    }

    private static void send(Call<Void> call) {
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {}

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {}
        });
    }
}
