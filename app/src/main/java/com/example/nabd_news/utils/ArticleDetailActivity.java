package com.example.nabd_news.utils;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.R;

public class ArticleDetailActivity extends AppCompatActivity {

    // Shared key so MainActivity and this Activity always agree on the extra's name.
    public static final String EXTRA_ARTICLE = "article";

    private ImageView imgDetail;
    private TextView tvDetailTitle, tvDetailMeta, tvDetailContent;
    private Button btnFavorite, btnSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        imgDetail = findViewById(R.id.imgDetail);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailMeta = findViewById(R.id.tvDetailMeta);
        tvDetailContent = findViewById(R.id.tvDetailContent);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnSource = findViewById(R.id.btnSource);

        // --- Reading the data transmitted via the explicit Intent ---
        // Article implements Serializable (see model/Article.java), which is
        // what lets a whole object ride along as a single Intent extra
        // instead of passing each field separately.
        Article article = (Article) getIntent().getSerializableExtra(EXTRA_ARTICLE);

        if (article == null) {
            // Defensive fallback: shouldn't happen, since MainActivity always
            // attaches the extra before calling startActivity — but avoid a
            // crash if this Activity is ever launched without it.
            Toast.makeText(this, R.string.error_article_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindArticle(article);

        // TODO (phase 5): wire this up to Room — insert/remove a favorite row
        // for this article's id, and swap the button label accordingly.
        btnFavorite.setOnClickListener(v ->
                Toast.makeText(this, R.string.favorite_coming_soon, Toast.LENGTH_SHORT).show());

        // TODO (phase 6): implicit Intent (ACTION_VIEW) to open article.getUrl()
        // in a browser — part of the menus/sharing/implicit-Intent phase.
        btnSource.setOnClickListener(v ->
                Toast.makeText(this, R.string.source_coming_soon, Toast.LENGTH_SHORT).show());
    }

    private void bindArticle(Article article) {
        tvDetailTitle.setText(article.getTitle());

        StringBuilder meta = new StringBuilder();
        if (article.getSourceName() != null && !article.getSourceName().isEmpty()) {
            meta.append(article.getSourceName());
        }
        if (article.getPublishedAt() != null && !article.getPublishedAt().isEmpty()) {
            if (meta.length() > 0) meta.append("  ·  ");
            meta.append(article.getPublishedAt());
        }
        tvDetailMeta.setText(meta.toString());

        // Prefer the full article content if the backend provides it;
        // fall back to the short description otherwise.
        String body = (article.getContent() != null && !article.getContent().isEmpty())
                ? article.getContent()
                : article.getDescription();
        tvDetailContent.setText(body);

        Glide.with(this)
                .load(article.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(imgDetail);
    }
}

