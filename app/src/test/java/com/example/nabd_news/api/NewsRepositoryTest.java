package com.example.nabd_news.api;

import com.example.nabd_news.FakeHttp;
import com.example.nabd_news.model.Article;

import org.junit.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NewsRepositoryTest {

    private static final String BASE = "https://news.example/";
    private static final String FEED = BASE + "api/v1/articles?page=1&page_size=20";

    private final FakeHttp http = new FakeHttp();
    private final Recorder result = new Recorder();

    @Test
    public void articlesAreReadFromTheApi() throws Exception {
        feed(200, "{\"meta\":{\"page\":1},\"articles\":[{\"id\":7,\"title\":\"Titre\","
                + "\"source\":\"Medias24\",\"url\":\"https://m.example/7\","
                + "\"published_date\":\"2026-05-14\"}]}");

        assertEquals("articles", load());
        assertEquals(1, result.articles.size());
        Article article = result.articles.get(0);
        assertEquals(7, article.getId());
        assertEquals("Titre", article.getTitle());
        assertEquals("Medias24", article.getSourceName());
        assertEquals("https://m.example/7", article.getUrl());
        assertEquals("2026-05-14", article.getPublishedAt());
    }

    @Test
    public void emptyListIsReportedAsEmpty() throws Exception {
        feed(200, "{\"meta\":{},\"articles\":[]}");
        assertEquals("empty", load());
    }

    @Test
    public void nullEntriesAreDropped() throws Exception {
        feed(200, "{\"articles\":[null,{\"id\":1,\"title\":\"A\"},null]}");
        assertEquals("articles", load());
        assertEquals(1, result.articles.size());
    }

    @Test
    public void serverErrorIsNotMistakenForAnEmptyFeed() throws Exception {
        feed(500, "{\"detail\":\"boom\"}");
        assertEquals("error", load());
    }

    @Test
    public void answerWithoutArticlesFieldIsAnError() throws Exception {
        feed(200, "{\"detail\":\"changed\"}");
        assertEquals("error", load());
    }

    @Test
    public void unreadableAnswerIsAnError() throws Exception {
        feed(200, "<html>maintenance</html>");
        assertEquals("error", load());
    }

    @Test
    public void unreachableServerIsAnError() throws Exception {
        // nothing registered in FakeHttp: the connection fails
        assertEquals("error", load());
    }

    @Test
    public void cancelledLoadReportsNothing() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        okhttp3.OkHttpClient slow = http.client().newBuilder().addInterceptor(chain -> {
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                throw new java.io.IOException(e);
            }
            return chain.proceed(chain.request());
        }).build();
        NewsRepository repository = new NewsRepository(api(slow));

        repository.load(1, 20, result);
        repository.cancel();
        release.countDown();

        assertFalse(result.done.await(500, TimeUnit.MILLISECONDS));
    }

    private void feed(int code, String body) {
        http.on(FEED, code, "application/json", body);
    }

    private String load() throws Exception {
        new NewsRepository(api(http.client())).load(1, 20, result);
        assertTrue("no answer", result.done.await(5, TimeUnit.SECONDS));
        return result.outcome;
    }

    private static ApiService api(okhttp3.OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(BASE)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    private static class Recorder implements NewsRepository.Listener {
        final CountDownLatch done = new CountDownLatch(1);
        volatile String outcome;
        volatile List<Article> articles;

        @Override
        public void onArticles(List<Article> articles) {
            this.articles = articles;
            finish("articles");
        }

        @Override
        public void onEmpty() {
            finish("empty");
        }

        @Override
        public void onError() {
            finish("error");
        }

        private void finish(String outcome) {
            this.outcome = outcome;
            done.countDown();
        }
    }
}
