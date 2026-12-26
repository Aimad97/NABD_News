package com.example.nabd_news.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lightweight persistence for the logged-in state and auth token.
 * This is what lets LoginActivity skip straight to MainActivity on the
 * next launch instead of asking the user to log in again.
 */
public class SessionManager {

    private static final String PREF_NAME = "nabd_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String username) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USERNAME, username)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    /** Without a token (accounts that existed only on the phone), the user has to log in again. */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && getToken() != null;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
