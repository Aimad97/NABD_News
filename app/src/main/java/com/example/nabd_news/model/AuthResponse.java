package com.example.nabd_news.model;

public class AuthResponse {
    private String token;
    private String message;
    private User user;

    public String getToken() { return token; }
    public String getMessage() { return message; }
    public User getUser() { return user; }
}
