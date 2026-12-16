package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.Adapter.ArticleAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.model.*;
import com.example.nabd_news.utils.SessionManager;
import com.example.nabd_news.R;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ListView listViewArticles;
    private ProgressBar progressMain;
    private TextView tvWelcome, tvEmptyMessage;
    private View emptyStateContainer;
    private Button btnRetry;
    private SessionManager sessionManager;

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

        ApiClient.getApiService().getArticles(1, 20).enqueue(new Callback<ArticleListResponse>() {
            @Override
            public void onResponse(Call<ArticleListResponse> call, Response<ArticleListResponse> response) {
                setLoading(false);
                List<Article> articles = (response.isSuccessful() && response.body() != null)
                        ? response.body().getArticles()
                        : null;
                if (articles != null && !articles.isEmpty()) {
                    ArticleAdapter adapter = new ArticleAdapter(MainActivity.this, articles);
                    listViewArticles.setAdapter(adapter);
                } else {
                    showEmptyState(true, getString(R.string.empty_articles_message));
                }
            }

            @Override
            public void onFailure(Call<ArticleListResponse> call, Throwable t) {
                setLoading(false);
                showEmptyState(true, getString(R.string.error_loading_articles));
                Toast.makeText(MainActivity.this,
                        getString(R.string.error_network) + ": " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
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

