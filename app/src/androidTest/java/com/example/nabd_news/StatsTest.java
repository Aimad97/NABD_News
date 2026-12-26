package com.example.nabd_news;

import android.content.Intent;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

/** Statistics screen. */
@RunWith(AndroidJUnit4.class)
public class StatsTest extends AppTestCase {

    private static final String STATS = "/api/v1/stats";

    @Test
    public void showsTheFiguresAndOpensABriefing() {
        serveStats();
        openStats();

        eventually(() -> onView(withId(R.id.tvTotalArticles)).check(matches(withText("627"))));
        onView(withId(R.id.tvTotalClusters)).check(matches(withText("188")));
        onView(withId(R.id.tvTotalSources)).check(matches(withText("15")));
        onView(withText("Politique")).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withText("60 %")).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withText("À la une")).perform(scrollTo()).check(matches(isDisplayed()));

        onView(withText("En bref")).perform(scrollTo(), click());
        eventually(() -> onView(withId(R.id.tvClusterDetailTitle)).check(matches(withText("Premier événement"))));
    }

    @Test
    public void emptySectionsAreHidden() {
        serve(STATS, "{\"total_articles\":0,\"total_clusters\":0,\"total_sources\":0}");
        serve(STATS + "/sidebar", "{\"publishers\":[],\"briefing\":[],\"trending\":[],"
                + "\"language\":{\"arabic\":0,\"french\":0,\"english\":0,\"totalArticles\":0}}");
        openStats();

        eventually(() -> onView(withId(R.id.statsContent)).check(matches(isDisplayed())));
        for (int section : new int[]{R.id.briefingSection, R.id.trendingSection, R.id.languageSection, R.id.publisherSection}) {
            onView(withId(section)).check(matches(not(isDisplayed())));
        }
    }

    @Test
    public void failureCanBeRetried() {
        openStats(); // nothing is served: 404
        eventually(() -> onView(withText(R.string.error_loading_stats)).check(matches(isDisplayed())));

        serveStats();
        onView(withId(R.id.btnRetryStats)).perform(click());
        eventually(() -> onView(withId(R.id.tvTotalArticles)).check(matches(isDisplayed())));
    }

    private void openStats() {
        session.saveSession("test-token", email);
        open(new Intent(context, StatsActivity.class));
    }

    private void serveStats() {
        serve(STATS, "{\"total_articles\":627,\"total_clusters\":188,\"total_sources\":15}");
        serve(STATS + "/sidebar", "{\"publishers\":[{\"name\":\"Hespress\",\"topHeadline\":\"À la une\","
                + "\"topUrl\":\"https://example.com\",\"articleCount\":12}],"
                + "\"briefing\":[{\"id\":\"1\",\"summary\":\"En bref\",\"topic\":\"Sport\",\"clusterId\":1}],"
                + "\"trending\":[{\"label\":\"Politique\",\"count\":54}],"
                + "\"language\":{\"arabic\":10,\"french\":60,\"english\":30,\"totalArticles\":100}}");
    }
}
