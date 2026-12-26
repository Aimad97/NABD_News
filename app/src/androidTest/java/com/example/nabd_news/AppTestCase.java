package com.example.nabd_news;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.test.espresso.NoActivityResumedException;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.utils.SessionManager;

import org.junit.After;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Base of the screen tests. The app runs for real, but its news feed comes from a
 * LocalServer, so the tests do not depend on the network or on today's news.
 */
public abstract class AppTestCase {

    private static final long TIMEOUT_MS = 10_000;
    protected static final String FEED = "/api/v1/clusters";

    protected final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
    protected final Context context = instrumentation.getTargetContext();
    protected final SessionManager session = new SessionManager(context);
    protected final String email = "test@example.com";
    protected LocalServer server;
    /** Session of whoever uses this device, given back after each test. */
    private String savedToken, savedUsername;

    @Before
    public final void prepare() throws Exception {
        savedToken = session.getToken();
        savedUsername = session.getUsername();
        session.clear();
        server = new LocalServer();
        serve("/api/v1/clusters/topics", "[\"Tous\",\"Sport\",\"Politique\"]");
        serve(FEED, page(1, 1, clusterJson(1, "Premier événement"), clusterJson(2, "Deuxième événement")));
        serve(FEED + "/1", detailJson(1, "Premier événement"));
        useServer(new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build());
    }

    @After
    public final void cleanUp() throws Exception {
        closeActivities();
        useServer(null); // ApiClient builds the real one again when needed
        server.close();
        session.clear();
        if (savedToken != null) session.saveSession(savedToken, savedUsername);
    }

    protected void serve(String path, String json) {
        server.on(path, 200, "application/json", json);
    }

    protected static String page(int page, int pages, String... clusters) {
        return "{\"meta\":{\"page\":" + page + ",\"pages\":" + pages + "},\"clusters\":["
                + String.join(",", clusters) + "]}";
    }

    protected static String clusterJson(int id, String headline) {
        return "{" + fields(id, headline) + "}";
    }

    /** The cluster with its only article, whose address is {@link #articleUrl()}. */
    protected String detailJson(int id, String headline) {
        return "{" + fields(id, headline) + ",\"articles\":[{\"title\":\"Article lié\",\"source\":\"Medias24\","
                + "\"url\":\"" + articleUrl() + "\",\"image_url\":\"\",\"published_date\":\"2999-01-01\","
                + "\"scraped_at\":\"\",\"body_preview\":\"Début du texte\"}]}";
    }

    protected String articleUrl() {
        return server.url("/article/1");
    }

    private static String fields(int id, String headline) {
        return "\"cluster_id\":" + id + ",\"topic_label\":\"Sport\",\"category\":\"Sport\",\"keywords\":\"Football\","
                + "\"headline\":\"" + headline + "\",\"article_count\":5,"
                + "\"sources\":[\"Hespress\",\"Le360\",\"Medias24\",\"Telquel\"],\"ai_summary\":\"Résumé " + id + "\","
                + "\"image_url\":null,\"published_at\":\"2026-01-02 10:00:00\"";
    }

    /** From the feed to the detail of its first cluster, articles included. */
    protected void openFirstCluster() {
        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));
        onView(withText("Premier événement")).perform(click());
        eventually(() -> assertTrue(resumed() instanceof ClusterDetailActivity));
        eventually(() -> assertEquals("header, article, footer", 3, resumed()
                .<android.widget.ListView>findViewById(R.id.listViewClusterArticles).getCount()));
        instrumentation.waitForIdleSync();
    }

    /** Opens the feed with a session already saved. */
    protected Activity openFeedLoggedIn() {
        session.saveSession("test-token", email);
        return open(new Intent(context, MainActivity.class));
    }

    /** For a screen that immediately hands over to another one. */
    protected void launch(Intent intent) {
        context.startActivity(intent
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    protected Activity open(Intent intent) {
        return instrumentation.startActivitySync(intent
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    protected void openDrawer() {
        DrawerLayout drawer = resumed().findViewById(R.id.drawerLayout);
        onView(withContentDescription(R.string.nav_open)).perform(click());
        // While it is still sliding, the drawer keeps taps for itself
        eventually(() -> assertTrue(drawer.isDrawerOpen(GravityCompat.START)));
    }

    protected Activity resumed() {
        List<Activity> activities = activitiesIn(Stage.RESUMED);
        assertEquals(1, activities.size());
        return activities.get(0);
    }

    /** Repeats a check until it passes: Espresso does not wait for the app's own threads. */
    protected static void eventually(Runnable check) {
        long deadline = System.currentTimeMillis() + TIMEOUT_MS;
        while (true) {
            try {
                check.run();
                return;
            } catch (AssertionError | NoMatchingViewException | NoActivityResumedException e) {
                if (System.currentTimeMillis() > deadline) throw e;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException interrupted) {
                    throw new AssertionError(interrupted);
                }
            }
        }
    }

    protected List<Activity> activitiesIn(Stage... stages) {
        List<Activity> found = new ArrayList<>();
        instrumentation.runOnMainSync(() -> {
            for (Stage stage : stages) {
                found.addAll(ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(stage));
            }
        });
        return found;
    }

    private void closeActivities() {
        for (Activity activity : activitiesIn(Stage.CREATED, Stage.STARTED, Stage.RESUMED, Stage.PAUSED, Stage.STOPPED)) {
            instrumentation.runOnMainSync(activity::finish);
        }
        instrumentation.waitForIdleSync();
    }

    private static void useServer(Retrofit retrofit) throws Exception {
        Field field = ApiClient.class.getDeclaredField("retrofit");
        field.setAccessible(true);
        field.set(null, retrofit);
    }
}
