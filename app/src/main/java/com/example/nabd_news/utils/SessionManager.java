package com.example.nabd_news.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lightweight persistence for the logged-in state.
 * This is what lets LoginActivity skip straight to MainActivity on the
 * next launch instead of asking the user to log in again.
 */
public class SessionManager {

    private static final String PREF_NAME = "nabd_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /** @param userId id of the account in the local database */
    public void saveSession(long userId, String username) {
        prefs.edit()
                .clear() // drops the backend token that older versions stored
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    /** A session from before local accounts has no user id: that user has to log in again. */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && prefs.contains(KEY_USER_ID);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, 0);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
