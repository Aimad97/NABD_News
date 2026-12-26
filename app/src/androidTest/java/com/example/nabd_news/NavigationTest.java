package com.example.nabd_news;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.View;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nabd_news.data.AppDatabase;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Home button, drawer, article source, and the favorites that existed before. */
@RunWith(AndroidJUnit4.class)
public class NavigationTest extends AppTestCase {

    /** Far from real ids, so the user's favorites are left alone; the list shows it first. */
    private static final int ARTICLE_ID = 2_000_000_000;

    @After
    public void removeTestFavorite() {
        AppDatabase.getInstance(context).favoriteDao().deleteById(ARTICLE_ID);
    }

    @Test
    public void homeIsInTheCenterOfTheBarOnEveryScreen() {
        Activity feed = openFeedLoggedIn();
        assertHomeCentered(feed);
        openFromDrawer(R.string.menu_favorites, R.string.title_favorites);
        assertHomeCentered(resumed());
        openFromDrawer(R.string.nav_profile, R.string.title_profile);
        assertHomeCentered(resumed());
    }

    @Test
    public void drawerHeaderStartsBelowTheStatusBar() {
        Activity feed = openFeedLoggedIn();
        openDrawer();

        View avatar = feed.findViewById(R.id.tvNavAvatar);
        int[] position = new int[2];
        avatar.getLocationOnScreen(position);
        int statusBar = ViewCompat.getRootWindowInsets(avatar)
                .getInsets(WindowInsetsCompat.Type.statusBars()).top;
        assertEquals(24 * feed.getResources().getDisplayMetrics().density, position[1] - statusBar, 2f);
    }

    @Test
    public void homeReturnsToTheSameFeed() {
        Activity feed = openFeedLoggedIn();
        openFromDrawer(R.string.nav_profile, R.string.title_profile);
        eventually(() -> onView(withId(R.id.tvProfileEmail)).check(matches(withText(email))));

        onView(withId(R.id.btnHome)).perform(click());

        eventually(() -> assertEquals(feed, resumed()));
    }

    @Test
    public void homeFromAnArticleClosesIt() {
        Activity feed = openFeedLoggedIn();
        eventually(() -> onView(withText("Premier article")).check(matches(isDisplayed())));
        onView(withText("Premier article")).perform(click());
        eventually(() -> onView(withId(R.id.tvDetailTitle)).check(matches(withText("Premier article"))));
        assertHomeCentered(resumed());

        onView(withId(R.id.btnHome)).perform(click());

        eventually(() -> assertEquals(feed, resumed()));
    }

    @Test
    public void sourceButtonOpensTheArticleInTheBrowser() {
        openFeedLoggedIn();
        eventually(() -> onView(withText("Premier article")).check(matches(isDisplayed())));
        onView(withText("Premier article")).perform(click());
        eventually(() -> onView(withId(R.id.btnSource)).check(matches(isDisplayed())));

        IntentFilter web = new IntentFilter(Intent.ACTION_VIEW);
        web.addDataScheme("http");
        Instrumentation.ActivityMonitor browser = instrumentation.addMonitor(web, null, true); // blocks it
        try {
            onView(withId(R.id.btnSource)).perform(click());
            eventually(() -> assertEquals(1, browser.getHits()));
        } finally {
            instrumentation.removeMonitor(browser);
        }
    }

    @Test
    public void sourceButtonIsDisabledWithoutAnAddress() {
        open(detail(null));
        onView(withId(R.id.btnSource)).check(matches(not(isEnabled())));
    }

    @Test
    public void favoriteCanBeAddedListedAndRemoved() {
        openFeedLoggedIn();
        context.startActivity(detail("https://example.com/a").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        eventually(() -> onView(withId(R.id.btnFavorite)).check(matches(allOf(isEnabled(), withText(R.string.action_add_favorite)))));
        onView(withId(R.id.btnFavorite)).perform(click());
        eventually(() -> onView(withId(R.id.btnFavorite)).check(matches(withText(R.string.action_remove_favorite))));

        onView(withId(R.id.btnHome)).perform(click());
        eventually(() -> onView(withId(R.id.action_favorites)).check(matches(isDisplayed())));
        onView(withId(R.id.action_favorites)).perform(click());
        eventually(() -> onView(withText("Favori de test")).check(matches(isDisplayed())));

        onView(withText("Favori de test")).perform(longClick());
        eventually(() -> onView(withText(R.string.action_delete)).check(matches(isDisplayed())));
        onView(withText(R.string.action_delete)).perform(click());
        eventually(() -> assertFalse(AppDatabase.getInstance(context).favoriteDao().isFavorite(ARTICLE_ID)));
    }

    private Intent detail(String url) {
        return new Intent(context, ArticleDetailActivity.class).putExtra(
                ArticleDetailActivity.EXTRA_ARTICLE, new com.example.nabd_news.model.Article(
                        ARTICLE_ID, "Favori de test", null, null, null, "2026-05-14", "Medias24", url));
    }

    private void openFromDrawer(int entry, int headline) {
        openDrawer();
        onView(allOf(withText(entry), isDescendantOfA(withId(R.id.navigationView)))).perform(click());
        eventually(() -> onView(allOf(withId(R.id.tvHeadline), withText(headline))).check(matches(isDisplayed())));
        Espresso.onIdle();
    }

    private void assertHomeCentered(Activity activity) {
        instrumentation.waitForIdleSync();
        View home = activity.findViewById(R.id.btnHome);
        View bar = activity.findViewById(R.id.toolbar);
        assertTrue(home.isShown());
        assertEquals(bar.getWidth() / 2f, home.getX() + home.getWidth() / 2f, 2f);
        assertTrue("touch target", home.getHeight() >= 48 * activity.getResources().getDisplayMetrics().density - 1);
    }
}
