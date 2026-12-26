package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.nabd_news.Adapter.ClusterAdapter;
import com.example.nabd_news.api.ApiClient;
import com.example.nabd_news.api.NewsRepository;
import com.example.nabd_news.model.SidebarStatsResponse;
import com.example.nabd_news.model.StatsResponse;
import com.example.nabd_news.utils.Browser;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.NumberFormat;
import java.util.Locale;

/** Figures and trends of the backend: totals, daily briefing, topics, languages and publishers. */
public class StatsActivity extends BaseDrawerActivity {

    private View statsContent, progressStats, emptyStatsContainer;
    private final NewsRepository news = new NewsRepository(ApiClient.getApiService());
    private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.FRANCE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        setupDrawer(R.id.nav_stats);
        setTitle(R.string.title_stats);

        statsContent = findViewById(R.id.statsContent);
        progressStats = findViewById(R.id.progressStats);
        emptyStatsContainer = findViewById(R.id.emptyStatsContainer);
        findViewById(R.id.btnRetryStats).setOnClickListener(v -> load());
        load();
    }

    private void load() {
        show(progressStats);
        news.loadStats(new NewsRepository.Listener<StatsResponse>() {
            @Override
            public void onResult(StatsResponse stats) {
                loadSidebar(stats);
            }

            @Override
            public void onError(int httpCode) {
                show(emptyStatsContainer);
            }
        });
    }

    private void loadSidebar(StatsResponse stats) {
        news.loadSidebarStats(new NewsRepository.Listener<SidebarStatsResponse>() {
            @Override
            public void onResult(SidebarStatsResponse sidebar) {
                bindTotals(stats);
                bindSidebar(sidebar);
                show(statsContent);
            }

            @Override
            public void onError(int httpCode) {
                show(emptyStatsContainer);
            }
        });
    }

    private void show(View visible) {
        for (View view : new View[]{statsContent, progressStats, emptyStatsContainer}) {
            view.setVisibility(view == visible ? View.VISIBLE : View.GONE);
        }
    }

    private void bindTotals(StatsResponse stats) {
        ((TextView) findViewById(R.id.tvTotalArticles)).setText(numbers.format(stats.getTotalArticles()));
        ((TextView) findViewById(R.id.tvTotalClusters)).setText(numbers.format(stats.getTotalClusters()));
        ((TextView) findViewById(R.id.tvTotalSources)).setText(numbers.format(stats.getTotalSources()));
    }

    private void bindSidebar(SidebarStatsResponse sidebar) {
        ViewGroup briefing = section(R.id.briefingSection, !sidebar.getBriefing().isEmpty());
        for (SidebarStatsResponse.BriefingItem item : sidebar.getBriefing()) {
            View row = addRow(briefing, item.getTopic(), null, item.getSummary(), -1);
            row.setOnClickListener(v -> startActivity(new Intent(this, ClusterDetailActivity.class)
                    .putExtra(ClusterDetailActivity.EXTRA_CLUSTER_ID, item.getClusterId())));
        }

        ViewGroup trending = section(R.id.trendingSection, !sidebar.getTrending().isEmpty());
        int highest = 1;
        for (SidebarStatsResponse.TrendingTopic item : sidebar.getTrending()) highest = Math.max(highest, item.getCount());
        for (SidebarStatsResponse.TrendingTopic item : sidebar.getTrending()) {
            addRow(trending, item.getLabel(), numbers.format(item.getCount()), null, 100 * item.getCount() / highest);
        }

        SidebarStatsResponse.LanguageSplit language = sidebar.getLanguage();
        ViewGroup languages = section(R.id.languageSection, language != null && language.getTotalArticles() > 0);
        if (language != null && language.getTotalArticles() > 0) {
            addLanguage(languages, R.string.language_french, language.getFrench(), language.getTotalArticles());
            addLanguage(languages, R.string.language_english, language.getEnglish(), language.getTotalArticles());
            addLanguage(languages, R.string.language_arabic, language.getArabic(), language.getTotalArticles());
        }

        ViewGroup publishers = section(R.id.publisherSection, !sidebar.getPublishers().isEmpty());
        for (SidebarStatsResponse.Publisher item : sidebar.getPublishers()) {
            String count = getResources().getQuantityString(
                    R.plurals.article_count, item.getArticleCount(), item.getArticleCount());
            View row = addRow(publishers, item.getName(), count, item.getTopHeadline(), -1);
            if (Browser.canOpen(item.getTopUrl())) {
                row.setOnClickListener(v -> Browser.open(this, item.getTopUrl()));
            }
        }
    }

    private void addLanguage(ViewGroup parent, int label, int count, int total) {
        int percent = Math.round(100f * count / total);
        addRow(parent, getString(label), getString(R.string.percent_format, percent), null, percent);
    }

    /** Empties a section, whose first child is its title, and hides it when it has nothing to show. */
    private ViewGroup section(int id, boolean visible) {
        ViewGroup section = findViewById(id);
        section.removeViews(1, section.getChildCount() - 1);
        section.setVisibility(visible ? View.VISIBLE : View.GONE);
        return section;
    }

    /** @param percent length of the bar, or -1 for none */
    private View addRow(ViewGroup parent, String label, @Nullable String value, @Nullable String text, int percent) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_stat, parent, false);
        ((TextView) row.findViewById(R.id.tvStatLabel)).setText(label);
        ClusterAdapter.setOrHide(row.findViewById(R.id.tvStatValue), value);
        ClusterAdapter.setOrHide(row.findViewById(R.id.tvStatText), text);
        LinearProgressIndicator bar = row.findViewById(R.id.barStat);
        bar.setVisibility(percent < 0 ? View.GONE : View.VISIBLE);
        bar.setProgress(Math.max(percent, 0));
        parent.addView(row);
        return row;
    }

    @Override
    protected void onDestroy() {
        news.cancel();
        super.onDestroy();
    }
}
