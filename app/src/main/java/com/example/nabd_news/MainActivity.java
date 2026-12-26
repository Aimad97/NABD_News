package com.example.nabd_news;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.nabd_news.Adapter.ClusterAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.api.InteractionTracker;
import com.example.nabd_news.api.NewsRepository;
import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.model.User;
import com.example.nabd_news.utils.SessionManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** The feed: clusters (events) rather than single articles, filtered by topic, page by page. */
public class MainActivity extends BaseDrawerActivity {

    /** The next page is requested when this many cards remain below the screen. */
    private static final int LOAD_AHEAD = 3;

    private ListView listViewClusters;
    private ProgressBar progressMain;
    private TextView tvWelcome, tvEmptyMessage;
    private View emptyStateContainer, topicsScroll;
    private ChipGroup topicGroup;
    private ProgressBar progressMore;
    private Button btnRetry, btnRetryMore;
    private SessionManager sessionManager;

    // Topics and pages load separately: changing topic must cancel only the pages
    private final NewsRepository news = new NewsRepository(ApiClient.getApiService());
    private final NewsRepository topics = new NewsRepository(ApiClient.getApiService());
    private InteractionTracker tracker;

    private final List<Cluster> clusters = new ArrayList<>();
    private ClusterAdapter adapter;
    private String topic; // null: all topics
    private int nextPage = 1;
    private boolean hasNext, loading, topicsLoaded;
    private int lowestSeen, lowestSent;

    /** Goes back to the running feed (closing what is above it) instead of opening a new one. */
    public static Intent homeIntent(Context context) {
        return new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupDrawer(R.id.nav_home);

        listViewClusters = findViewById(R.id.listViewClusters);
        progressMain = findViewById(R.id.progressMain);
        tvWelcome = findViewById(R.id.tvWelcome);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnRetry = findViewById(R.id.btnRetry);
        topicsScroll = findViewById(R.id.topicsScroll);
        topicGroup = findViewById(R.id.topicGroup);

        String username = getIntent().getStringExtra("username");
        if (username == null) {
            username = sessionManager.getUsername();
        }
        tvWelcome.setText(getString(R.string.welcome_format, username));

        tracker = new InteractionTracker(ApiClient.getApiService(), sessionManager::getToken);
        setupList();
        btnRetry.setOnClickListener(v -> reload());

        checkSession();
        reload();
    }

    private void setupList() {
        View footer = LayoutInflater.from(this).inflate(R.layout.view_list_footer, listViewClusters, false);
        progressMore = footer.findViewById(R.id.progressMore);
        btnRetryMore = footer.findViewById(R.id.btnRetryMore);
        btnRetryMore.setOnClickListener(v -> loadNextPage());
        listViewClusters.addFooterView(footer, null, false);

        adapter = new ClusterAdapter(this, clusters);
        listViewClusters.setAdapter(adapter);

        // --- Explicit Intent + data passing (cahier des charges: navigation,
        // Intents explicites, transmission de données) ---
        listViewClusters.setOnItemClickListener((parent, view, position, id) -> {
            Cluster clicked = (Cluster) parent.getItemAtPosition(position);
            if (clicked == null) return; // the footer
            tracker.clusterOpened(clicked.getClusterId());
            startActivity(new Intent(this, ClusterDetailActivity.class)
                    .putExtra(ClusterDetailActivity.EXTRA_CLUSTER, clicked));
        });

        listViewClusters.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int state) {}

            @Override
            public void onScroll(AbsListView view, int first, int visible, int total) {
                int bottom = Math.min(first + visible, clusters.size());
                lowestSeen = Math.max(lowestSeen, bottom);
                // After a failure the button decides, not the scrolling
                if (hasNext && !loading && btnRetryMore.getVisibility() != View.VISIBLE
                        && bottom >= clusters.size() - LOAD_AHEAD) {
                    loadNextPage();
                }
            }
        });
    }

    /** First page of the current topic, from scratch. */
    private void reload() {
        news.cancel();
        clusters.clear();
        adapter.notifyDataSetChanged();
        nextPage = 1;
        hasNext = false;
        if (!topicsLoaded) loadTopics();
        loadNextPage();
    }

    private void loadNextPage() {
        setLoading(true);
        showEmptyState(false, null);
        btnRetryMore.setVisibility(View.GONE);

        news.loadClusters(nextPage, topic, new NewsRepository.Listener<NewsRepository.ClusterPage>() {
            @Override
            public void onResult(NewsRepository.ClusterPage page) {
                setLoading(false);
                nextPage++;
                hasNext = page.hasNext;
                addNew(page.clusters);
                adapter.notifyDataSetChanged();
                if (clusters.isEmpty()) {
                    showEmptyState(true, getString(topic == null
                            ? R.string.empty_articles_message : R.string.empty_topic_message));
                }
            }

            @Override
            public void onError(int httpCode) {
                setLoading(false);
                if (clusters.isEmpty()) {
                    showEmptyState(true, getString(R.string.error_loading_articles));
                } else {
                    btnRetryMore.setVisibility(View.VISIBLE); // keeps what is already displayed
                }
            }
        });
    }

    /** When news arrive between two pages, a cluster can move from one to the next. */
    private void addNew(List<Cluster> page) {
        for (Cluster cluster : page) {
            boolean known = false;
            for (Cluster shown : clusters) known |= shown.getClusterId() == cluster.getClusterId();
            if (!known) clusters.add(cluster);
        }
    }

    // --- Topic filters ---
    private void loadTopics() {
        topics.cancel();
        topics.loadTopics(new NewsRepository.Listener<List<String>>() {
            @Override
            public void onResult(List<String> labels) {
                topicsLoaded = true;
                showTopics(labels);
            }

            @Override
            public void onError(int httpCode) {
                // The feed works without filters; they are requested again with the next reload
            }
        });
    }

    private void showTopics(List<String> labels) {
        topicGroup.removeAllViews();
        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_topic_chip, topicGroup, false);
            chip.setId(View.generateViewId());
            chip.setText(label);
            boolean all = i == 0; // "Tous"
            chip.setChecked(all);
            chip.setOnClickListener(v -> selectTopic(all ? null : label));
            topicGroup.addView(chip);
        }
        topicsScroll.setVisibility(labels.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void selectTopic(String selected) {
        if (selected == null ? topic == null : selected.equals(topic)) return;
        topic = selected;
        reload();
    }

    /** The token expires on the server. Without a connection the session is kept. */
    private void checkSession() {
        ApiClient.getApiService().getMe("Bearer " + sessionManager.getToken()).enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (response.code() == 401 && !isFinishing() && !isDestroyed()) {
                    Toast.makeText(MainActivity.this, R.string.session_expired, Toast.LENGTH_LONG).show();
                    logout();
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {}
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (tracker != null && lowestSeen > lowestSent) {
            lowestSent = lowestSeen;
            tracker.feedSeen(lowestSeen);
        }
    }

    @Override
    protected void onDestroy() {
        news.cancel();
        topics.cancel();
        super.onDestroy();
    }

    // Home pressed while already on the feed: back to the first card
    @Override
    protected void onCurrentDestinationReselected() {
        listViewClusters.smoothScrollToPosition(0);
    }

    // --- Options menu (cahier des charges : au moins un menu) ---
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_favorites) {
            // Explicit Intent to the local favorites screen (phase 5)
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** In the middle of the screen for the first page, under the last card for the others. */
    private void setLoading(boolean loading) {
        this.loading = loading;
        progressMain.setVisibility(loading && clusters.isEmpty() ? View.VISIBLE : View.GONE);
        progressMore.setVisibility(loading && !clusters.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showEmptyState(boolean show, String message) {
        if (message != null) {
            tvEmptyMessage.setText(message);
        }
        emptyStateContainer.setVisibility(show ? View.VISIBLE : View.GONE);
        listViewClusters.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
