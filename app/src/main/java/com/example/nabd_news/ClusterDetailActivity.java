package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.Adapter.ArticleAdapter;
import com.example.nabd_news.Adapter.ClusterAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.api.InteractionTracker;
import com.example.nabd_news.api.NewsRepository;
import com.example.nabd_news.image.ArticleImages;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.utils.Browser;
import com.example.nabd_news.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * One event: its AI summary, its sources, and the articles that tell it.
 * Tapping an article opens ArticleDetailActivity, where it can be added to the favorites.
 */
public class ClusterDetailActivity extends AppCompatActivity {

    /** The Cluster of the feed, displayed at once while the articles load. */
    public static final String EXTRA_CLUSTER = "cluster";
    /** Its id, for screens that know nothing else. */
    public static final String EXTRA_CLUSTER_ID = "cluster_id";

    private View header;
    private TextView tvError;
    private ProgressBar progressMore;
    private Button btnRetryMore;

    private final NewsRepository news = new NewsRepository(ApiClient.getApiService());
    private InteractionTracker tracker;
    private final List<Article> articles = new ArrayList<>();
    private ArticleAdapter adapter;
    private int clusterId;

    private long resumedAt;
    private long readMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cluster_detail);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Home is in its place
        }
        setTitle(R.string.title_cluster_detail);
        findViewById(R.id.btnHome).setOnClickListener(v -> startActivity(MainActivity.homeIntent(this)));

        tracker = new InteractionTracker(ApiClient.getApiService(), new SessionManager(this)::getToken);
        setupList();

        Cluster cluster = (Cluster) getIntent().getSerializableExtra(EXTRA_CLUSTER);
        if (cluster != null) {
            clusterId = cluster.getClusterId();
            bindHeader(cluster);
        } else {
            clusterId = getIntent().getIntExtra(EXTRA_CLUSTER_ID, 0);
        }
        load();
    }

    private void setupList() {
        ListView list = findViewById(R.id.listViewClusterArticles);
        LayoutInflater inflater = LayoutInflater.from(this);

        header = inflater.inflate(R.layout.view_cluster_header, list, false);
        header.findViewById(R.id.clusterHeaderContent).setVisibility(View.GONE); // until there is something in it
        list.addHeaderView(header, null, false);

        View footer = inflater.inflate(R.layout.view_list_footer, list, false);
        tvError = footer.findViewById(R.id.tvErrorMore);
        progressMore = footer.findViewById(R.id.progressMore);
        btnRetryMore = footer.findViewById(R.id.btnRetryMore);
        btnRetryMore.setOnClickListener(v -> load());
        list.addFooterView(footer, null, false);

        adapter = new ArticleAdapter(this, articles, this::readSource);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Article clicked = (Article) parent.getItemAtPosition(position);
            if (clicked == null) return; // header or footer
            startActivity(new Intent(this, ArticleDetailActivity.class)
                    .putExtra(ArticleDetailActivity.EXTRA_ARTICLE, clicked));
        });
    }

    private void load() {
        progressMore.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
        btnRetryMore.setVisibility(View.GONE);

        news.loadCluster(clusterId, new NewsRepository.Listener<Cluster>() {
            @Override
            public void onResult(Cluster cluster) {
                progressMore.setVisibility(View.GONE);
                bindHeader(cluster);
                articles.clear();
                for (Article article : cluster.getArticles()) {
                    if (article == null) continue;
                    article.setClusterId(clusterId); // the API leaves it out here
                    articles.add(article);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onError(int httpCode) {
                progressMore.setVisibility(View.GONE);
                boolean gone = httpCode == 404; // retrying would not help
                tvError.setText(gone ? R.string.error_cluster_missing : R.string.error_loading_articles);
                tvError.setVisibility(View.VISIBLE);
                btnRetryMore.setVisibility(gone ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void bindHeader(Cluster cluster) {
        header.findViewById(R.id.clusterHeaderContent).setVisibility(View.VISIBLE);
        ArticleImages.into(header.findViewById(R.id.imgClusterDetail), cluster.getImageUrl(), null);
        ClusterAdapter.setOrHide(header.findViewById(R.id.tvClusterDetailTopic), ClusterAdapter.topicOf(cluster));
        text(R.id.tvClusterDetailTitle, cluster.getHeadline());
        text(R.id.tvClusterDetailMeta, ClusterAdapter.metaOf(this, cluster));

        String summary = cluster.getAiSummary();
        text(R.id.tvClusterDetailSummary, summary == null || summary.isEmpty()
                ? getString(R.string.summary_missing) : summary);
        text(R.id.tvClusterDetailSources, String.join("  ·  ", cluster.getSources()));

        boolean hasKeywords = cluster.getKeywords() != null && !cluster.getKeywords().isEmpty();
        text(R.id.tvClusterDetailKeywords, cluster.getKeywords());
        header.findViewById(R.id.clusterKeywordsSection).setVisibility(hasKeywords ? View.VISIBLE : View.GONE);
    }

    private void text(int id, String text) {
        ((TextView) header.findViewById(id)).setText(text);
    }

    private void readSource(Article article) {
        tracker.sourceVisited(clusterId);
        Browser.open(this, article.getUrl());
    }

    // --- Reading time: only counts while the screen is in front of the user ---
    @Override
    protected void onResume() {
        super.onResume();
        resumedAt = SystemClock.elapsedRealtime();
    }

    @Override
    protected void onPause() {
        super.onPause();
        readMillis += SystemClock.elapsedRealtime() - resumedAt;
    }

    @Override
    protected void onStop() {
        super.onStop();
        // The server keeps the longest time when the user comes back
        tracker.clusterRead(clusterId, (int) (readMillis / 1000));
    }

    @Override
    protected void onDestroy() {
        news.cancel();
        super.onDestroy();
    }

    // Back arrow in the action bar: return to whichever screen opened us
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
