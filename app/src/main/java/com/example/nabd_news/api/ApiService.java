package com.example.nabd_news.api;

import com.example.nabd_news.model.ArticleListResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit API contract for the Moroccan News Discovery API (/api/v1/*).
 * Accounts are local (see data/AuthRepository), so only the news feed is requested.
 */
public interface ApiService {

    @GET("api/v1/articles")
    Call<ArticleListResponse> getArticles(
            @Query("page") int page,
            @Query("page_size") int pageSize
    );
}
