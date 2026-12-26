package com.example.nabd_news.image;

import com.bumptech.glide.Priority;
import com.bumptech.glide.load.data.DataFetcher;
import com.example.nabd_news.FakeHttp;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ArticleImageLoaderTest {

    private static final String PAGE = "https://site.ma/article";
    private static final String PREVIEW = "https://cdn.ma/preview.jpg";
    private static final String DIRECT = "https://cdn.ma/direct.jpg";

    private final FakeHttp http = new FakeHttp();

    @Test
    public void imageSentByTheApiIsUsedDirectly() throws Exception {
        http.on(DIRECT, 200, "image/jpeg", "DIRECT");

        assertEquals("DIRECT", load(DIRECT, PAGE));
        assertEquals(Collections.singletonList(DIRECT), http.requested);
    }

    @Test
    public void missingImageIsTakenFromTheArticlePage() throws Exception {
        articlePage();
        http.on(PREVIEW, 200, "image/jpeg", "PREVIEW");

        assertEquals("PREVIEW", load(null, PAGE));
        assertEquals(Arrays.asList(PAGE, PREVIEW), http.requested);
    }

    @Test
    public void malformedImageUrlFallsBackToTheArticlePage() throws Exception {
        articlePage();
        http.on(PREVIEW, 200, "image/jpeg", "PREVIEW");

        assertEquals("PREVIEW", load("not a url", PAGE));
    }

    @Test
    public void brokenImageUrlFallsBackToTheArticlePage() throws Exception {
        http.on(DIRECT, 404, "text/html", "gone");
        articlePage();
        http.on(PREVIEW, 200, "image/jpeg", "PREVIEW");

        assertEquals("PREVIEW", load(DIRECT, PAGE));
    }

    @Test
    public void htmlErrorPageIsNotTakenForAnImage() throws Exception {
        http.on(DIRECT, 200, "text/html; charset=utf-8", "<html>blocked</html>");

        assertFails(DIRECT, null);
    }

    @Test
    public void failsCleanlyWhenNothingIsUsable() throws Exception {
        assertFails(null, null);
        assertFails("not a url", "also not a url");
        assertFails(null, "https://site.ma/unreachable");
        http.on(PAGE, 200, "text/html", "<head><title>no preview</title></head>");
        assertFails(null, PAGE);
        http.on(PAGE, 403, "text/html", "<meta property=\"og:image\" content=\"" + PREVIEW + "\">");
        assertFails(null, PAGE);
        articlePage(); // the page is fine, but its image is unreachable
        assertFails(null, PAGE);
    }

    private void articlePage() {
        http.on(PAGE, 200, "text/html; charset=utf-8",
                "<html><head><meta property=\"og:image\" content=\"" + PREVIEW + "\"></head><body>…</body></html>");
    }

    private String load(String imageUrl, String pageUrl) throws Exception {
        Captured captured = fetch(imageUrl, pageUrl);
        assertNull(captured.error);
        assertNotNull(captured.data);
        return captured.data;
    }

    private void assertFails(String imageUrl, String pageUrl) throws Exception {
        Captured captured = fetch(imageUrl, pageUrl);
        assertNull(captured.data);
        assertNotNull(captured.error);
        assertEquals(1, captured.calls);
    }

    private Captured fetch(String imageUrl, String pageUrl) throws Exception {
        DataFetcher<InputStream> fetcher = new ArticleImageLoader.Fetcher(
                http.client(), new ArticleImageLoader.ArticleImage(imageUrl, pageUrl));
        Captured captured = new Captured();
        fetcher.loadData(Priority.NORMAL, captured);
        fetcher.cleanup();
        assertTrue(captured.calls > 0);
        return captured;
    }

    private static class Captured implements DataFetcher.DataCallback<InputStream> {
        String data;
        Exception error;
        int calls;

        @Override
        public void onDataReady(InputStream stream) {
            calls++;
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[64];
                for (int n; (n = stream.read(buffer)) != -1; ) out.write(buffer, 0, n);
                data = out.toString("UTF-8");
            } catch (java.io.IOException e) {
                throw new AssertionError(e);
            }
        }

        @Override
        public void onLoadFailed(Exception e) {
            calls++;
            error = e;
        }
    }
}
