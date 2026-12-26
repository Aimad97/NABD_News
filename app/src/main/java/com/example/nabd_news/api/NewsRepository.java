package com.example.nabd_news.api;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.model.ClusterListResponse;
import com.example.nabd_news.model.SidebarStatsResponse;
import com.example.nabd_news.model.StatsResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Loads the news from the API. Every possible answer is reduced to a usable value or an
 * error, so that the screens always have something to show.
 */
public class NewsRepository {

    public static final int PAGE_SIZE = 20;
    /** Same threshold as the web app: an event is told by at least two articles. */
    private static final int MIN_ARTICLES = 2;
    private static final int MIN_SOURCES = 1;
    /** The API's default. The web app uses 5, which empties the feed when collection pauses. */
    private static final int DAYS_LIMIT = 15;

    public interface Listener<T> {
        void onResult(T value);

        /** @param httpCode code of the answer, or 0 without a readable answer */
        void onError(int httpCode);
    }

    /** One page of the feed. */
    public static class ClusterPage {
        public final List<Cluster> clusters;
        public final boolean hasNext;

        ClusterPage(List<Cluster> clusters, boolean hasNext) {
            this.clusters = clusters;
            this.hasNext = hasNext;
        }
    }

    private final ApiService api;
    private final List<Call<?>> running = new ArrayList<>();

    public NewsRepository(ApiService api) {
        this.api = api;
    }

    /** @param topic null for all topics */
    public void loadClusters(int page, @Nullable String topic, Listener<ClusterPage> listener) {
        Call<ClusterListResponse> call =
                api.getClusters(page, PAGE_SIZE, MIN_ARTICLES, MIN_SOURCES, DAYS_LIMIT, topic);
        enqueue(call, new Listener<ClusterListResponse>() {
            @Override
            public void onResult(ClusterListResponse body) {
                if (body.getClusters() == null) {
                    listener.onError(0);
                    return;
                }
                boolean hasNext = body.getMeta() != null && body.getMeta().getPage() < body.getMeta().getPages();
                listener.onResult(new ClusterPage(withoutNulls(body.getClusters()), hasNext));
            }

            @Override
            public void onError(int httpCode) {
                listener.onError(httpCode);
            }
        });
    }

    public void loadCluster(int clusterId, Listener<Cluster> listener) {
        enqueue(api.getCluster(clusterId), listener);
    }

    /** The first one, "Tous", stands for all topics. */
    public void loadTopics(Listener<List<String>> listener) {
        enqueue(api.getTopics(), listener);
    }

    public void loadStats(Listener<StatsResponse> listener) {
        enqueue(api.getStats(), listener);
    }

    public void loadSidebarStats(Listener<SidebarStatsResponse> listener) {
        enqueue(api.getSidebarStats(), listener);
    }

    /** Stops everything that is loading. No listener is called after this. */
    public void cancel() {
        for (Call<?> call : new ArrayList<>(running)) call.cancel();
        running.clear();
    }

    private <T> void enqueue(Call<T> request, Listener<T> listener) {
        running.add(request);
        request.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (call.isCanceled()) return;
                running.remove(call);
                T body = response.body(); // null on an HTTP error
                if (body != null) {
                    listener.onResult(body);
                } else {
                    listener.onError(response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                running.remove(call);
                listener.onError(0);
            }
        });
    }

    private static <T> List<T> withoutNulls(List<T> list) {
        List<T> clean = new ArrayList<>();
        for (T item : list) {
            if (item != null) clean.add(item);
        }
        return clean;
    }
}
