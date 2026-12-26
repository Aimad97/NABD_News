package com.example.nabd_news;

import android.app.Application;

import com.example.nabd_news.utils.ThemeManager;

public class NabdApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
    }
}
