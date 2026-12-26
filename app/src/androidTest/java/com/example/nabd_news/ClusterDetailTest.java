package com.example.nabd_news;

import android.app.Instrumentation;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.ListView;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nabd_news.data.AppDatabase;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Detail of a cluster: its content, its articles, and what can go wrong. */
@RunWith(AndroidJUnit4.class)
public class ClusterDetailTest extends AppTestCase {

    @Test
    public void showsTheEventAndItsArticles() {
        openFeedLoggedIn();
        openFirstCluster();

        onView(withId(R.id.tvClusterDetailTitle)).check(matches(withText("Premier événement")));
        onView(withId(R.id.tvClusterDetailTopic)).check(matches(withText("Sport")));
        onView(withId(R.id.tvClusterDetailSummary)).check(matches(withText("Résumé 1")));
        onView(withId(R.id.tvClusterDetailSources))
                .check(matches(withText("Hespress  ·  Le360  ·  Medias24  ·  Telquel")));
        onView(withId(R.id.tvClusterDetailKeywords)).check(matches(withText("Football")));
        scrollToTheEnd();
        onView(withText("Article lié")).check(matches(isDisplayed()));
        onView(withId(R.id.tvArticleDate)).check(matches(withText("1 janv. 2999")));
    }

    @Test
    public void articleOfAClusterOpensInTheBrowser() {
        openFeedLoggedIn();
        openFirstCluster();
        scrollToTheEnd();

        IntentFilter web = new IntentFilter(Intent.ACTION_VIEW);
        web.addDataScheme("http");
        Instrumentation.ActivityMonitor browser = instrumentation.addMonitor(web, null, true); // blocks it
        try {
            onView(withId(R.id.btnReadSource)).perform(click());
            eventually(() -> assertEquals(1, browser.getHits()));
        } finally {
            instrumentation.removeMonitor(browser);
        }
        eventually(() -> assertEquals("{\"cluster_id\":1,\"event_type\":\"visit_source\"}",
                server.bodies.get("/api/v1/interactions/click")));
    }

    @Test
    public void articleOfAClusterCanBecomeAFavorite() {
        openFeedLoggedIn();
        openFirstCluster();
        openTheArticle();
        try {
            onView(withId(R.id.btnFavorite)).perform(click());
            eventually(() -> onView(withId(R.id.btnFavorite)).check(matches(withText(R.string.action_remove_favorite))));

            // Opened again: still known, although the API gives it no id
            instrumentation.runOnMainSync(resumed()::finish);
            eventually(() -> assertTrue(resumed() instanceof ClusterDetailActivity));
            onView(withText("Article lié")).perform(click());
            eventually(() -> onView(withId(R.id.btnFavorite)).check(matches(withText(R.string.action_remove_favorite))));
        } finally {
            AppDatabase.getInstance(context).favoriteDao().deleteArticle(0, articleUrl());
        }
    }

    @Test
    public void previewIsShownInTheArticle() {
        openFeedLoggedIn();
        openFirstCluster();
        openTheArticle();
        onView(withId(R.id.tvDetailContent)).check(matches(withText(containsString("Début du texte"))));
    }

    @Test
    public void failureCanBeRetried() {
        server.on(FEED + "/1", 500, "application/json", "{}");
        open(byId(1));
        eventually(() -> onView(withText(R.string.error_loading_articles)).check(matches(isDisplayed())));

        serve(FEED + "/1", detailJson(1, "Premier événement"));
        onView(withId(R.id.btnRetryMore)).perform(click());
        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));
    }

    @Test
    public void removedClusterIsExplainedWithoutARetryButton() {
        server.on(FEED + "/9", 404, "application/json", "{\"detail\":\"Cluster not found\"}");
        open(byId(9));
        eventually(() -> onView(withText(R.string.error_cluster_missing)).check(matches(isDisplayed())));
        onView(withId(R.id.btnRetryMore)).check(matches(not(isDisplayed())));
    }

    @Test
    public void readingTimeIsReported() {
        openFeedLoggedIn();
        openFirstCluster();
        android.os.SystemClock.sleep(3200);
        onView(withId(R.id.btnHome)).perform(click());

        eventually(() -> assertThat(server.bodies.get("/api/v1/interactions/read"),
                containsString("\"cluster_id\":1,\"dwell_time\":")));
    }

    private Intent byId(int id) {
        return new Intent(context, ClusterDetailActivity.class).putExtra(ClusterDetailActivity.EXTRA_CLUSTER_ID, id);
    }

    private void openTheArticle() {
        scrollToTheEnd();
        onView(withText("Article lié")).perform(click());
        eventually(() -> onView(withId(R.id.btnFavorite)).check(matches(allOf(isDisplayed(), isEnabled()))));
    }

    private void scrollToTheEnd() {
        ListView list = resumed().findViewById(R.id.listViewClusterArticles);
        instrumentation.runOnMainSync(() -> list.setSelection(list.getCount() - 1));
        instrumentation.waitForIdleSync();
    }
}
