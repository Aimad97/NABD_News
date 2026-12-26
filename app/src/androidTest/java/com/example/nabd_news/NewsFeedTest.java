package com.example.nabd_news;

import android.widget.ListView;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasTextColor;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** What the feed shows for each kind of answer from the news API. */
@RunWith(AndroidJUnit4.class)
public class NewsFeedTest extends AppTestCase {

    private static final String QUERY = "&page_size=20&min_articles=2&min_sources=1&days_limit=15";

    @Test
    public void showsTheClustersOfTheApi() {
        serve(FEED, page(1, 1, clusterJson(1, "Premier événement")));
        openFeedLoggedIn();

        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));
        onView(withId(R.id.tvClusterTopic)).check(matches(withText("Sport")));
        onView(withId(R.id.tvClusterSummary)).check(matches(withText("Résumé 1")));
        onView(withId(R.id.tvClusterSources)).check(matches(withText("Hespress  ·  Le360  ·  Medias24  +1")));
        onView(withId(R.id.tvClusterMeta)).check(matches(withText("5 articles  ·  2 janv. 2026")));
        onView(withId(R.id.progressMain)).check(matches(not(isDisplayed())));
    }

    @Test
    public void topicFiltersTheFeedAndTousShowsEverythingAgain() {
        serve(FEED + "?page=1" + QUERY + "&topic=Politique", page(1, 1, clusterJson(3, "Vote du budget")));
        openFeedLoggedIn();
        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));

        eventually(() -> onView(chip("Politique")).perform(scrollTo(), click()));
        eventually(() -> onView(withText("Vote du budget")).check(matches(isDisplayed())));
        onView(withText("Premier événement")).check(doesNotExist());
        onView(chip("Politique")).check(matches(hasTextColor(R.color.white)));
        onView(chip("Tous")).check(matches(hasTextColor(R.color.black)));

        onView(chip("Tous")).perform(scrollTo(), click());
        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));
    }

    @Test
    public void topicWithoutNewsSaysSo() {
        serve(FEED + "?page=1" + QUERY + "&topic=Politique", page(1, 0));
        openFeedLoggedIn();

        eventually(() -> onView(chip("Politique")).perform(scrollTo(), click()));
        eventually(() -> onView(withText(R.string.empty_topic_message)).check(matches(isDisplayed())));
    }

    @Test
    public void feedWorksWithoutTheTopics() {
        server.on(FEED + "/topics", 500, "application/json", "{}");
        openFeedLoggedIn();

        eventually(() -> onView(withText("Premier événement")).check(matches(isDisplayed())));
        onView(withId(R.id.topicsScroll)).check(matches(not(isDisplayed())));
    }

    @Test
    public void nextPageIsAddedWithoutDuplicates() {
        serve(FEED, page(1, 2, clusterJson(1, "Premier événement")));
        serve(FEED + "?page=2" + QUERY, page(2, 2, clusterJson(1, "Premier événement"), clusterJson(2, "Page suivante")));
        openFeedLoggedIn();

        eventually(() -> assertEquals(2, cards()));
    }

    @Test
    public void failureOfTheNextPageKeepsTheFirstOne() {
        serve(FEED, page(1, 2, clusterJson(1, "Premier événement")));
        server.on(FEED + "?page=2" + QUERY, 500, "application/json", "{}");
        openFeedLoggedIn();

        eventually(() -> onView(withId(R.id.btnRetryMore)).check(matches(isDisplayed())));
        onView(withText("Premier événement")).check(matches(isDisplayed()));

        serve(FEED + "?page=2" + QUERY, page(2, 2, clusterJson(2, "Page suivante")));
        onView(withId(R.id.btnRetryMore)).perform(click());
        eventually(() -> assertEquals(2, cards()));
    }

    @Test
    public void saysWhenThereIsNoNews() {
        serve(FEED, page(1, 0));
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.empty_articles_message)).check(matches(isDisplayed())));
    }

    @Test
    public void failureShowsAMessageAndRetryRecovers() {
        server.on(FEED, 500, "application/json", "{}");
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.error_loading_articles)).check(matches(isDisplayed())));
        onView(withId(R.id.progressMain)).check(matches(not(isDisplayed())));

        serve(FEED, page(1, 1, clusterJson(3, "Retour à la normale")));
        onView(withId(R.id.btnRetry)).perform(click());
        eventually(() -> onView(withText("Retour à la normale")).check(matches(isDisplayed())));
        onView(withId(R.id.emptyStateContainer)).check(matches(not(isDisplayed())));
    }

    @Test
    public void unreachableApiShowsTheSameMessageAndKeepsTheSession() throws Exception {
        server.close();
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.error_loading_articles)).check(matches(isDisplayed())));
        assertTrue(session.isLoggedIn());
    }

    @Test
    public void expiredSessionReturnsToTheLoginScreen() {
        server.on("/api/v1/auth/me", 401, "application/json", "{\"detail\":\"Invalid or expired token\"}");
        openFeedLoggedIn();

        eventually(() -> onView(withId(R.id.btnLogin)).check(matches(isDisplayed())));
        assertFalse(session.isLoggedIn());
    }

    @Test
    public void whatTheUserOpensIsReported() {
        openFeedLoggedIn();
        openFirstCluster();

        eventually(() -> assertEquals("{\"cluster_id\":1,\"event_type\":\"click\"}",
                server.bodies.get("/api/v1/interactions/click")));
        eventually(() -> assertTrue(server.requested.contains("/api/v1/interactions/visibility")));
    }

    private int cards() {
        return resumed().<ListView>findViewById(R.id.listViewClusters).getCount() - 1; // the footer
    }

    private static org.hamcrest.Matcher<android.view.View> chip(String topic) {
        return allOf(withText(topic), isDescendantOfA(withId(R.id.topicGroup)));
    }
}
