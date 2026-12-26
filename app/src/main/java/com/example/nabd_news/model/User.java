package com.example.nabd_news.model;

/** Response of GET /api/v1/auth/me. */
public class User {
    private int id;
    private String email;

    public int getId() { return id; }
    public String getEmail() { return email; }
}
