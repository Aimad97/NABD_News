package com.example.nabd_news.api;

import com.example.nabd_news.FakeHttp;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.model.SidebarStatsResponse;
import com.example.nabd_news.model.StatsResponse;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The JSON below has the exact shape of the backend's answers (see /docs on the server). */
public class NewsRepositoryTest {

    private static final String BASE = "https://news.example/";
    private static final String FEED = BASE
            + "api/v1/clusters?page=1&page_size=20&min_articles=2&min_sources=1&days_limit=15";

    private static final String CLUSTER_FIELDS = "\"cluster_id\":7,\"topic_label\":\"Faits Divers\","
            + "\"category\":\"Société\",\"keywords\":\"Rabat, Pluie\",\"headline\":\"Titre\","
            + "\"article_count\":5,\"sources\":[\"Hespress\",\"Le360\"],\"ai_summary\":\"Résumé\","
            + "\"model_used\":\"m\",\"article_count_at_summary\":5,"
            + "\"image_url\":\"https://i.example/7.jpg\",\"published_at\":\"2026-12-24 14:51:32\"";

    private final FakeHttp http = new FakeHttp();
    private final NewsRepository repository = new NewsRepository(api(http.client()));

    // --- Feed ---
    @Test
    public void everyFieldOfAClusterIsRead() throws Exception {
        http.on(FEED, 200, "application/json", "{\"meta\":{\"page\":1,\"page_size\":20,\"total\":21,"
                + "\"pages\":2},\"clusters\":[{" + CLUSTER_FIELDS + "}]}");

        NewsRepository.ClusterPage page = feed(null).value;

        assertTrue(page.hasNext);
        assertEquals(1, page.clusters.size());
        assertClusterIsRead(page.clusters.get(0));
    }

    @Test
    public void topicIsSentToTheApi() throws Exception {
        http.on(FEED + "&topic=Faits%20Divers", 200, "application/json", page(1, 1));
        assertEquals(1, feed("Faits Divers").value.clusters.size());
    }

    @Test
    public void lastPageHasNoNext() throws Exception {
        http.on(FEED, 200, "application/json", page(1, 1));
        assertFalse(feed(null).value.hasNext);
    }

    @Test
    public void emptyFeedIsNotAnError() throws Exception {
        http.on(FEED, 200, "application/json", "{\"meta\":{\"page\":1,\"pages\":0},\"clusters\":[]}");
        NewsRepository.ClusterPage page = feed(null).value;
        assertTrue(page.clusters.isEmpty());
        assertFalse(page.hasNext);
    }

    @Test
    public void nullEntriesAreDropped() throws Exception {
        http.on(FEED, 200, "application/json", "{\"clusters\":[null,{\"cluster_id\":1},null]}");
        assertEquals(1, feed(null).value.clusters.size());
    }

    @Test
    public void serverErrorIsNotMistakenForAnEmptyFeed() throws Exception {
        http.on(FEED, 500, "application/json", "{\"detail\":\"boom\"}");
        assertEquals(500, (int) feed(null).error);
    }

    @Test
    public void answerWithoutClustersFieldIsAnError() throws Exception {
        http.on(FEED, 200, "application/json", "{\"detail\":\"changed\"}");
        assertEquals(0, (int) feed(null).error);
    }

    @Test
    public void unreadableAnswerIsAnError() throws Exception {
        http.on(FEED, 200, "text/html", "<html>maintenance</html>");
        assertEquals(0, (int) feed(null).error);
    }

    @Test
    public void unreachableServerIsAnError() throws Exception {
        // nothing registered in FakeHttp: the connection fails
        assertEquals(0, (int) feed(null).error);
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
        NewsRepository slowRepository = new NewsRepository(api(slow));
        Recorder<NewsRepository.ClusterPage> result = new Recorder<>();

        slowRepository.loadClusters(1, null, result);
        slowRepository.cancel();
        release.countDown();

        assertFalse(result.done.await(500, TimeUnit.MILLISECONDS));
    }

    // --- Detail, topics, statistics ---
    @Test
    public void detailHasTheArticles() throws Exception {
        http.on(BASE + "api/v1/clusters/7", 200, "application/json", "{" + CLUSTER_FIELDS
                + ",\"summary_updated_at\":null,\"articles\":[{\"title\":\"Pluie à Rabat\",\"source\":\"Hespress\","
                + "\"url\":\"https://h.example/a\",\"image_url\":\"https://i.example/a.jpg\",\"published_date\":\"\","
                + "\"scraped_at\":\"2026-12-24 10:00:00\",\"body_preview\":\"Il pleut.\"}]}");
        Recorder<Cluster> result = new Recorder<>();
        repository.loadCluster(7, result);

        Cluster cluster = result.await().value;

        assertClusterIsRead(cluster);
        Article article = cluster.getArticles().get(0);
        assertEquals("Pluie à Rabat", article.getTitle());
        assertEquals("Hespress", article.getSourceName());
        assertEquals("https://h.example/a", article.getUrl());
        assertEquals("https://i.example/a.jpg", article.getImageUrl());
        assertEquals("Il pleut.", article.getDescription());
        assertEquals("no publication date: the collection date", "2026-12-24 10:00:00", article.getPublishedAt());
    }

    @Test
    public void missingClusterIsReportedAs404() throws Exception {
        http.on(BASE + "api/v1/clusters/9", 404, "application/json", "{\"detail\":\"Cluster not found\"}");
        Recorder<Cluster> result = new Recorder<>();
        repository.loadCluster(9, result);
        assertEquals(404, (int) result.await().error);
    }

    @Test
    public void topicsAreAPlainList() throws Exception {
        http.on(BASE + "api/v1/clusters/topics", 200, "application/json", "[\"Tous\",\"Sport\"]");
        Recorder<List<String>> result = new Recorder<>();
        repository.loadTopics(result);
        assertEquals(Arrays.asList("Tous", "Sport"), result.await().value);
    }

    @Test
    public void statsAreRead() throws Exception {
        http.on(BASE + "api/v1/stats", 200, "application/json",
                "{\"total_articles\":2627,\"total_clusters\":1880,\"total_sources\":15}");
        Recorder<StatsResponse> result = new Recorder<>();
        repository.loadStats(result);

        StatsResponse stats = result.await().value;
        assertEquals(2627, stats.getTotalArticles());
        assertEquals(1880, stats.getTotalClusters());
        assertEquals(15, stats.getTotalSources());
    }

    @Test
    public void sidebarIsInCamelCase() throws Exception {
        http.on(BASE + "api/v1/stats/sidebar", 200, "application/json", "{\"publishers\":[{\"publisherId\":\"h\","
                + "\"name\":\"Hespress\",\"initials\":\"HE\",\"color\":\"#fff\",\"topHeadline\":\"Une\","
                + "\"topUrl\":\"https://h.example\",\"articleCount\":12,\"updatedAt\":\"\"}],"
                + "\"briefing\":[{\"id\":\"1\",\"summary\":\"Bref\",\"topic\":\"Sport\",\"clusterId\":7}],"
                + "\"trending\":[{\"label\":\"Politique\",\"count\":544}],"
                + "\"language\":{\"arabic\":1,\"french\":2,\"english\":3,\"totalArticles\":6}}");
        Recorder<SidebarStatsResponse> result = new Recorder<>();
        repository.loadSidebarStats(result);

        SidebarStatsResponse sidebar = result.await().value;
        assertEquals("Hespress", sidebar.getPublishers().get(0).getName());
        assertEquals("Une", sidebar.getPublishers().get(0).getTopHeadline());
        assertEquals("https://h.example", sidebar.getPublishers().get(0).getTopUrl());
        assertEquals(12, sidebar.getPublishers().get(0).getArticleCount());
        assertEquals("Bref", sidebar.getBriefing().get(0).getSummary());
        assertEquals("Sport", sidebar.getBriefing().get(0).getTopic());
        assertEquals(7, sidebar.getBriefing().get(0).getClusterId());
        assertEquals("Politique", sidebar.getTrending().get(0).getLabel());
        assertEquals(544, sidebar.getTrending().get(0).getCount());
        assertEquals(1, sidebar.getLanguage().getArabic());
        assertEquals(2, sidebar.getLanguage().getFrench());
        assertEquals(3, sidebar.getLanguage().getEnglish());
        assertEquals(6, sidebar.getLanguage().getTotalArticles());
    }

    private static void assertClusterIsRead(Cluster cluster) {
        assertEquals(7, cluster.getClusterId());
        assertEquals("Faits Divers", cluster.getTopicLabel());
        assertEquals("Société", cluster.getCategory());
        assertEquals("Rabat, Pluie", cluster.getKeywords());
        assertEquals("Titre", cluster.getHeadline());
        assertEquals(5, cluster.getArticleCount());
        assertEquals(Arrays.asList("Hespress", "Le360"), cluster.getSources());
        assertEquals("Résumé", cluster.getAiSummary());
        assertEquals("https://i.example/7.jpg", cluster.getImageUrl());
        assertEquals("2026-12-24 14:51:32", cluster.getPublishedAt());
    }

    private static String page(int page, int pages) {
        return "{\"meta\":{\"page\":" + page + ",\"pages\":" + pages + "},\"clusters\":[{\"cluster_id\":1}]}";
    }

    private Recorder<NewsRepository.ClusterPage> feed(String topic) throws Exception {
        Recorder<NewsRepository.ClusterPage> result = new Recorder<>();
        repository.loadClusters(1, topic, result);
        return result.await();
    }

    static ApiService api(okhttp3.OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(BASE)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    private static class Recorder<T> implements NewsRepository.Listener<T> {
        final CountDownLatch done = new CountDownLatch(1);
        volatile T value;
        volatile Integer error;

        @Override
        public void onResult(T value) {
            this.value = value;
            done.countDown();
        }

        @Override
        public void onError(int httpCode) {
            error = httpCode;
            done.countDown();
        }

        Recorder<T> await() throws Exception {
            assertTrue("no answer", done.await(5, TimeUnit.SECONDS));
            if (error != null) assertNull(value);
            return this;
        }
    }
}
