package com.example.nabd_news.api;

import com.example.nabd_news.FakeHttp;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** What is sent to the backend, word for word. No answer is registered: failures must stay silent. */
public class InteractionTrackerTest {

    private final FakeHttp http = new FakeHttp();
    private final ApiService api = NewsRepositoryTest.api(http.client());
    private final InteractionTracker tracker = new InteractionTracker(api, () -> "abc");

    @Test
    public void openingACluster() throws Exception {
        tracker.clusterOpened(7);
        assertSent("/api/v1/interactions/click | Bearer abc | {\"cluster_id\":7,\"event_type\":\"click\"}");
    }

    @Test
    public void visitingASource() throws Exception {
        tracker.sourceVisited(7);
        assertSent("/api/v1/interactions/click | Bearer abc | {\"cluster_id\":7,\"event_type\":\"visit_source\"}");
    }

    @Test
    public void readingTime() throws Exception {
        tracker.clusterRead(7, 2); // too short to count
        tracker.clusterRead(7, 3);
        assertSent("/api/v1/interactions/read | Bearer abc | {\"cluster_id\":7,\"dwell_time\":3}");
    }

    @Test
    public void scrollingTheFeed() throws Exception {
        tracker.feedSeen(12);
        assertSent("/api/v1/interactions/visibility | Bearer abc | {\"max_scroll_index\":12}");
    }

    @Test
    public void nothingIsSentWithoutASession() throws Exception {
        InteractionTracker anonymous = new InteractionTracker(api, () -> null);
        anonymous.clusterOpened(7);
        anonymous.sourceVisited(7);
        anonymous.clusterRead(7, 60);
        anonymous.feedSeen(5);
        assertNull(http.posted.poll(300, TimeUnit.MILLISECONDS));
    }

    private void assertSent(String expected) throws Exception {
        assertEquals(expected, http.posted.poll(5, TimeUnit.SECONDS));
        assertNull("only one request", http.posted.poll(100, TimeUnit.MILLISECONDS));
    }
}
