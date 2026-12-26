package com.example.nabd_news.image;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Priority;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.data.DataFetcher;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;
import com.bumptech.glide.signature.ObjectKey;
import com.bumptech.glide.util.ContentLengthInputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Teaches Glide to load "the image of an article". The news API sends the address of the
 * article but not of its image, so the image is looked up in the article's page. Glide
 * runs this in the background, cancels it when a row is recycled, and keeps the result in
 * its disk cache, so each page is read only once.
 */
class ArticleImageLoader implements ModelLoader<ArticleImageLoader.ArticleImage, InputStream> {

    /** What Glide is asked to load. Either address may be null or malformed. */
    static final class ArticleImage {
        @Nullable final String imageUrl;
        @Nullable final String pageUrl;

        ArticleImage(@Nullable String imageUrl, @Nullable String pageUrl) {
            this.imageUrl = imageUrl;
            this.pageUrl = pageUrl;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ArticleImage
                    && Objects.equals(imageUrl, ((ArticleImage) o).imageUrl)
                    && Objects.equals(pageUrl, ((ArticleImage) o).pageUrl);
        }

        @Override
        public int hashCode() {
            return Objects.hash(imageUrl, pageUrl);
        }

        /** Used by Glide as the name of the cached file. */
        @NonNull
        @Override
        public String toString() {
            return "ArticleImage{" + imageUrl + ", " + pageUrl + "}";
        }
    }

    static class Factory implements ModelLoaderFactory<ArticleImage, InputStream> {
        // Not ApiClient's client: that one accepts the backend's self-signed certificate,
        // while news sites must present a valid one.
        private final OkHttpClient client = new OkHttpClient.Builder()
                .callTimeout(20, TimeUnit.SECONDS)
                .build();

        @NonNull
        @Override
        public ModelLoader<ArticleImage, InputStream> build(@NonNull MultiModelLoaderFactory multiFactory) {
            return new ArticleImageLoader(client);
        }

        @Override
        public void teardown() {}
    }

    private final OkHttpClient client;

    ArticleImageLoader(OkHttpClient client) {
        this.client = client;
    }

    @Override
    public LoadData<InputStream> buildLoadData(@NonNull ArticleImage model, int width, int height,
                                               @NonNull Options options) {
        return new LoadData<>(new ObjectKey(model), new Fetcher(client, model));
    }

    @Override
    public boolean handles(@NonNull ArticleImage model) {
        return true;
    }

    static class Fetcher implements DataFetcher<InputStream> {

        /** The preview tags are at the top of the page: no need to download all of it. */
        private static final int MAX_HTML_CHARS = 512 * 1024;
        private static final String USER_AGENT = "Mozilla/5.0 (compatible; NabdNews/1.0; Android)";

        private final OkHttpClient client;
        private final ArticleImage article;
        private Response image;
        private volatile Call call;
        private volatile boolean cancelled;

        Fetcher(OkHttpClient client, ArticleImage article) {
            this.client = client;
            this.article = article;
        }

        @Override
        public void loadData(@NonNull Priority priority, @NonNull DataCallback<? super InputStream> callback) {
            InputStream stream = null;
            Exception error = null;
            try {
                image = openImage(PreviewImageFinder.parse(article.imageUrl));
                if (image == null) {
                    image = openImage(findPreview(PreviewImageFinder.parse(article.pageUrl)));
                }
                if (image != null) {
                    ResponseBody body = image.body();
                    stream = ContentLengthInputStream.obtain(body.byteStream(), body.contentLength());
                }
            } catch (IOException e) {
                error = e;
            }
            if (stream != null) {
                callback.onDataReady(stream);
            } else {
                callback.onLoadFailed(error != null ? error : new IOException("No usable image: " + article));
            }
        }

        /** @return the open response, or null when the address does not lead to an image */
        @Nullable
        private Response openImage(@Nullable HttpUrl url) throws IOException {
            if (url == null) return null;
            Response response;
            try {
                response = execute(url);
            } catch (IOException e) {
                if (cancelled) throw e;
                return null;
            }
            String type = response.header("Content-Type", "");
            if (response.isSuccessful() && !type.startsWith("text/")) {
                return response;
            }
            response.close();
            return null;
        }

        @Nullable
        private HttpUrl findPreview(@Nullable HttpUrl page) throws IOException {
            if (page == null) return null;
            try (Response response = execute(page)) {
                if (!response.isSuccessful()) return null;
                // After redirects, relative addresses refer to the final page
                return PreviewImageFinder.find(readHead(response.body().charStream()), response.request().url());
            }
        }

        private static String readHead(Reader reader) throws IOException {
            StringBuilder html = new StringBuilder();
            char[] buffer = new char[8192];
            int read;
            while (html.length() < MAX_HTML_CHARS && (read = reader.read(buffer)) != -1) {
                int from = Math.max(0, html.length() - "</head>".length());
                html.append(buffer, 0, read);
                if (html.indexOf("</head>", from) != -1) break;
            }
            return html.toString();
        }

        private Response execute(HttpUrl url) throws IOException {
            call = client.newCall(new Request.Builder().url(url).header("User-Agent", USER_AGENT).build());
            if (cancelled) throw new IOException("Cancelled");
            return call.execute();
        }

        @Override
        public void cleanup() {
            if (image != null) image.close();
        }

        @Override
        public void cancel() {
            cancelled = true;
            Call running = call;
            if (running != null) running.cancel();
        }

        @NonNull
        @Override
        public Class<InputStream> getDataClass() {
            return InputStream.class;
        }

        @NonNull
        @Override
        public DataSource getDataSource() {
            return DataSource.REMOTE;
        }
    }
}
