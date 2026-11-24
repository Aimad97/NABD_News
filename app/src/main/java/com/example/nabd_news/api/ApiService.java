package com.example.nabd_news.api;

import com.example.nabd_news.model.Article;
import com.example.nabd_news.model.AuthResponse;
import com.example.nabd_news.model.LoginRequest;
import com.example.nabd_news.model.RegisterRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * TODO: adjust these two paths to match the real routes exposed by
 * badrchoukri/Moroccan-News-Insight-Backend once you confirm them
 * (look in the repo's routes/ or controllers/ folder, or its README).
 * As written this assumes a typical JWT backend:
 *   POST /api/auth/login    -> { token, user }
 *   POST /api/auth/register -> { token, user }
 */
public interface ApiService {

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    // Assumes the endpoint returns a plain JSON array: [ {...}, {...} ]
    @GET("api/articles")
    Call<List<Article>> getArticles();

    // If your backend instead wraps the list, e.g.
    //   { "success": true, "data": [ {...}, {...} ] }
    // replace the method above with something like this, plus a small
    // wrapper class:
    //
    // @GET("api/articles")
    // Call<ArticlesResponse> getArticles();
    //
    // public class ArticlesResponse {
    //     private List<Article> data;
    //     public List<Article> getData() { return data; }
    // }
}
