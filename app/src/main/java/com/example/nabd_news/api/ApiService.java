package com.example.nabd_news.api;

import com.example.nabd_news.model.ArticleListResponse;
import com.example.nabd_news.model.AuthResponse;
import com.example.nabd_news.model.LoginRequest;
import com.example.nabd_news.model.RegisterRequest;
import com.example.nabd_news.model.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Retrofit API contract for the Moroccan News Discovery API (/api/v1/*).
 */
public interface ApiService {

    @POST("api/v1/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/v1/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @GET("api/v1/auth/me")
    Call<User> getMe(@Header("Authorization") String bearerToken);

    @GET("api/v1/articles")
    Call<ArticleListResponse> getArticles(
            @Query("page") int page,
            @Query("page_size") int pageSize
    );
}
