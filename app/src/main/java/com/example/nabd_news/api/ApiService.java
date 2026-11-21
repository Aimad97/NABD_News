package com.example.nabd_news.api;

import com.example.nabd_news.model.AuthResponse;
import com.example.nabd_news.model.LoginRequest;
import com.example.nabd_news.model.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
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
}
