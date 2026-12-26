package com.example.nabd_news.api;

import com.example.nabd_news.model.ArticleListResponse;
import com.example.nabd_news.model.AuthResponse;
import com.example.nabd_news.model.ClickRequest;
import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.model.ClusterListResponse;
import com.example.nabd_news.model.LoginRequest;
import com.example.nabd_news.model.ReadRequest;
import com.example.nabd_news.model.RegisterRequest;
import com.example.nabd_news.model.SidebarStatsResponse;
import com.example.nabd_news.model.StatsResponse;
import com.example.nabd_news.model.User;
import com.example.nabd_news.model.VisibilityRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit API contract for the Moroccan News Discovery API (/api/v1/*).
 * "bearerToken" is the whole header value: "Bearer " + token.
 */
public interface ApiService {

    // --- auth ---
    @POST("api/v1/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/v1/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @GET("api/v1/auth/me")
    Call<User> getMe(@Header("Authorization") String bearerToken);

    // --- clusters ---
    /** @param topic null for all topics ("Tous" is not a topic: the API finds nothing for it) */
    @GET("api/v1/clusters")
    Call<ClusterListResponse> getClusters(
            @Query("page") int page,
            @Query("page_size") int pageSize,
            @Query("min_articles") int minArticles,
            @Query("min_sources") int minSources,
            @Query("days_limit") int daysLimit,
            @Query("topic") String topic
    );

    @GET("api/v1/clusters/{cluster_id}")
    Call<Cluster> getCluster(@Path("cluster_id") int clusterId);

    @GET("api/v1/clusters/topics")
    Call<List<String>> getTopics();

    // --- articles ---
    @GET("api/v1/articles")
    Call<ArticleListResponse> getArticles(
            @Query("page") int page,
            @Query("page_size") int pageSize
    );

    // --- stats ---
    @GET("api/v1/stats")
    Call<StatsResponse> getStats();

    @GET("api/v1/stats/sidebar")
    Call<SidebarStatsResponse> getSidebarStats();

    // --- interactions (see InteractionTracker) ---
    @POST("api/v1/interactions/click")
    Call<Void> recordClick(@Header("Authorization") String bearerToken, @Body ClickRequest request);

    @POST("api/v1/interactions/read")
    Call<Void> recordRead(@Header("Authorization") String bearerToken, @Body ReadRequest request);

    @POST("api/v1/interactions/visibility")
    Call<Void> recordVisibility(@Header("Authorization") String bearerToken, @Body VisibilityRequest request);
}
