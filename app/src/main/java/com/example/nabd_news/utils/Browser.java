package com.example.nabd_news.utils;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.URLUtil;
import android.widget.Toast;

import com.example.nabd_news.R;

/** Implicit Intent: the browser (or the news site's own app) opens a web address. */
public final class Browser {

    private Browser() {}

    public static boolean canOpen(String url) {
        return URLUtil.isNetworkUrl(url);
    }

    public static void open(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
