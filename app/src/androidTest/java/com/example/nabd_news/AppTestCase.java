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
import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.UserAccount;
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
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Base of the screen tests. The app runs for real, but its news feed comes from a
 * LocalServer, so the tests do not depend on the network or on today's articles.
 */
public abstract class AppTestCase {

    private static final long TIMEOUT_MS = 10_000;

    protected final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
    protected final Context context = instrumentation.getTargetContext();
    protected final SessionManager session = new SessionManager(context);
    /** Not used by anyone else in the app's database, which the tests share. */
    protected final String username = "test_" + System.currentTimeMillis();
    protected final String email = username + "@example.com";
    protected LocalServer server;

    @Before
    public final void prepare() throws Exception {
        session.clear();
        server = new LocalServer();
        serveFeed("{\"articles\":[" + articleJson(1, "Premier article") + ","
                + articleJson(2, "Deuxième article") + "]}");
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
        AppDatabase.getInstance(context).getOpenHelper().getWritableDatabase()
                .execSQL("DELETE FROM users WHERE username = ?", new Object[]{username});
    }

    protected void serveFeed(String json) {
        server.on("/api/v1/articles", 200, "application/json", json);
    }

    protected String articleJson(int id, String title) {
        return "{\"id\":" + id + ",\"title\":\"" + title + "\",\"source\":\"Medias24\",\"url\":\""
                + server.url("/article/" + id) + "\",\"published_date\":\"2026-05-14\"}";
    }

    /** Creates the test account directly and opens the feed as that user. */
    protected Activity openFeedLoggedIn() {
        long id = AppDatabase.getInstance(context).userDao()
                .insert(new UserAccount(0, username, email, "unused"));
        session.saveSession(id, username);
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
