package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nabd_news.Adapter.ArticleAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.utils.SessionManager;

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

        // Defensive check: reaching MainActivity without a session shouldn't
        // normally happen (LoginActivity only sends you here after a
        // successful login), but handle it gracefully anyway.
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

        // TODO (next phase): replace this Toast with an explicit Intent to
        // ArticleDetailActivity, passing the clicked Article as an extra.
        listViewArticles.setOnItemClickListener((parent, view, position, id) -> {
            Article clicked = (Article) parent.getItemAtPosition(position);
            Toast.makeText(MainActivity.this, clicked.getTitle(), Toast.LENGTH_SHORT).show();
        });

        loadArticles();
    }

    private void loadArticles() {
        setLoading(true);
        showEmptyState(false, null);

        // --- Network call on a background thread (Retrofit/OkHttp's enqueue
        // runs off the UI thread); ProgressBar covers the wait.
        // Satisfies: multithreading + ProgressBar. ---
        ApiClient.getApiService().getArticles().enqueue(new Callback<List<Article>>() {
            @Override
            public void onResponse(Call<List<Article>> call, Response<List<Article>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    ArticleAdapter adapter = new ArticleAdapter(MainActivity.this, response.body());
                    listViewArticles.setAdapter(adapter);
                } else {
                    showEmptyState(true, getString(R.string.empty_articles_message));
                }
            }

            @Override
            public void onFailure(Call<List<Article>> call, Throwable t) {
                setLoading(false);
                // --- Connection error handling (cahier des charges: réseau) ---
                showEmptyState(true, getString(R.string.error_loading_articles));
                Toast.makeText(MainActivity.this,
                        getString(R.string.error_network) + ": " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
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