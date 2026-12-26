package com.example.nabd_news;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.nabd_news.Adapter.ArticleAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.api.NewsRepository;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.utils.SessionManager;

import java.util.List;

public class MainActivity extends BaseDrawerActivity {

    private ListView listViewArticles;
    private ProgressBar progressMain;
    private TextView tvWelcome, tvEmptyMessage;
    private View emptyStateContainer;
    private Button btnRetry;
    private SessionManager sessionManager;
    private final NewsRepository news = new NewsRepository(ApiClient.getApiService());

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

        listViewArticles = findViewById(R.id.listViewArticles);
        progressMain = findViewById(R.id.progressMain);
        tvWelcome = findViewById(R.id.tvWelcome);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnRetry = findViewById(R.id.btnRetry);

        String username = getIntent().getStringExtra("username");
        if (username == null) {
            username = sessionManager.getUsername();
        }
        tvWelcome.setText(getString(R.string.welcome_format, username));

        btnRetry.setOnClickListener(v -> loadArticles());

        // --- Explicit Intent + data passing (cahier des charges: navigation,
        // Intents explicites, transmission de données) ---
        listViewArticles.setOnItemClickListener((parent, view, position, id) -> {
            Article clicked = (Article) parent.getItemAtPosition(position);
            Intent intent = new Intent(MainActivity.this, ArticleDetailActivity.class);
            intent.putExtra(ArticleDetailActivity.EXTRA_ARTICLE, clicked);
            startActivity(intent);
        });

        loadArticles();
    }

    private void loadArticles() {
        setLoading(true);
        showEmptyState(false, null);

        news.load(1, 20, new NewsRepository.Listener() {
            @Override
            public void onArticles(List<Article> articles) {
                setLoading(false);
                listViewArticles.setAdapter(new ArticleAdapter(MainActivity.this, articles));
            }

            @Override
            public void onEmpty() {
                setLoading(false);
                showEmptyState(true, getString(R.string.empty_articles_message));
            }

            @Override
            public void onError() {
                setLoading(false);
                showEmptyState(true, getString(R.string.error_loading_articles));
            }
        });
    }

    @Override
    protected void onDestroy() {
        news.cancel();
        super.onDestroy();
    }

    // Home pressed while already on the feed: back to the first article
    @Override
    protected void onCurrentDestinationReselected() {
        listViewArticles.smoothScrollToPosition(0);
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

    private void setLoading(boolean loading) {
        progressMain.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showEmptyState(boolean show, String message) {
        if (message != null) {
            tvEmptyMessage.setText(message);
        }
        emptyStateContainer.setVisibility(show ? View.VISIBLE : View.GONE);
        listViewArticles.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}

