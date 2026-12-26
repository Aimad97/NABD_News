package com.example.nabd_news;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

/** What the feed shows for each kind of answer from the news API. */
@RunWith(AndroidJUnit4.class)
public class NewsFeedTest extends AppTestCase {

    @Test
    public void showsTheArticlesOfTheApi() {
        openFeedLoggedIn();

        eventually(() -> onView(withText("Premier article")).check(matches(isDisplayed())));
        onView(withText("Deuxième article")).check(matches(isDisplayed()));
        onView(withId(R.id.progressMain)).check(matches(not(isDisplayed())));
    }

    @Test
    public void saysWhenThereIsNoArticle() {
        serveFeed("{\"articles\":[]}");
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.empty_articles_message)).check(matches(isDisplayed())));
    }

    @Test
    public void failureShowsAMessageAndRetryRecovers() {
        server.on("/api/v1/articles", 500, "application/json", "{}");
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.error_loading_articles)).check(matches(isDisplayed())));
        onView(withId(R.id.progressMain)).check(matches(not(isDisplayed())));

        serveFeed("{\"articles\":[" + articleJson(3, "Retour à la normale") + "]}");
        onView(withId(R.id.btnRetry)).perform(click());
        eventually(() -> onView(withText("Retour à la normale")).check(matches(isDisplayed())));
        onView(withId(R.id.emptyStateContainer)).check(matches(not(isDisplayed())));
    }

    @Test
    public void unreachableApiShowsTheSameMessage() throws Exception {
        server.close();
        openFeedLoggedIn();

        eventually(() -> onView(withText(R.string.error_loading_articles)).check(matches(isDisplayed())));
    }
}
