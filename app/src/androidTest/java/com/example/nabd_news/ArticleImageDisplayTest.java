package com.example.nabd_news;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nabd_news.model.Article;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** The article image on screen: the real one when it can be found, the placeholder otherwise. */
@RunWith(AndroidJUnit4.class)
public class ArticleImageDisplayTest extends AppTestCase {

    @Test
    public void imageIsTakenFromTheArticlePage() {
        server.on("/article", 200, "text/html",
                "<head><meta property=\"og:image\" content=\"/preview.png\"></head>");
        server.on("/preview.png", 200, "image/png", png());

        ImageView image = showArticle(null, server.url("/article"));

        eventually(() -> assertTrue("still the placeholder", image.getDrawable() instanceof BitmapDrawable));
    }

    @Test
    public void imageSentByTheApiIsDisplayed() {
        server.on("/direct.png", 200, "image/png", png());

        ImageView image = showArticle(server.url("/direct.png"), null);

        eventually(() -> assertTrue("still the placeholder", image.getDrawable() instanceof BitmapDrawable));
    }

    @Test
    public void articleWithoutAnyAddressShowsThePlaceholder() {
        assertPlaceholder(showArticle(null, null));
    }

    @Test
    public void malformedAddressesShowThePlaceholder() {
        assertPlaceholder(showArticle("not a url", "ftp//nowhere"));
    }

    @Test
    public void missingImageShowsThePlaceholder() {
        server.on("/article", 200, "text/html",
                "<head><meta property=\"og:image\" content=\"/gone.png\"></head>");

        ImageView image = showArticle(null, server.url("/article"));

        eventually(() -> assertTrue(server.requested.contains("/gone.png")));
        assertPlaceholder(image);
    }

    @Test
    public void corruptImageShowsThePlaceholder() {
        server.on("/broken.png", 200, "image/png", "this is not a picture");

        ImageView image = showArticle(server.url("/broken.png"), null);

        eventually(() -> assertTrue(server.requested.contains("/broken.png")));
        assertPlaceholder(image);
    }

    private ImageView showArticle(String imageUrl, String pageUrl) {
        Activity activity = open(new Intent(context, ArticleDetailActivity.class)
                .putExtra(ArticleDetailActivity.EXTRA_ARTICLE, new Article(
                        1, "Titre", null, null, imageUrl, "2026-05-14", "Medias24", pageUrl)));
        return activity.findViewById(R.id.imgDetail);
    }

    private void assertPlaceholder(ImageView image) {
        android.os.SystemClock.sleep(1000); // leaves Glide the time to give its final answer
        instrumentation.waitForIdleSync();
        Drawable shown = image.getDrawable();
        assertNotNull("the image area is empty", shown);
        assertFalse("an image is displayed", shown instanceof BitmapDrawable);
    }

    private static byte[] png() {
        Bitmap bitmap = Bitmap.createBitmap(32, 18, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.GREEN);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        return out.toByteArray();
    }
}
