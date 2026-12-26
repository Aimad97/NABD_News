package com.example.nabd_news.image;

import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.nabd_news.R;

import java.io.InputStream;

/** Displays the image of an article, or the placeholder when it has none that works. */
public final class ArticleImages {

    private static boolean registered;

    private ArticleImages() {}

    /**
     * @param imageUrl image sent by the API; may be missing or malformed
     * @param pageUrl  address of the article, where its preview image is looked up otherwise
     */
    public static void into(ImageView view, @Nullable String imageUrl, @Nullable String pageUrl) {
        if (!registered) {
            Glide.get(view.getContext()).getRegistry().append(
                    ArticleImageLoader.ArticleImage.class, InputStream.class, new ArticleImageLoader.Factory());
            registered = true;
        }
        Glide.with(view.getContext())
                .load(new ArticleImageLoader.ArticleImage(imageUrl, pageUrl))
                .placeholder(R.drawable.placeholder_article)
                .error(R.drawable.placeholder_article)
                .centerCrop()
                .into(view);
    }
}
