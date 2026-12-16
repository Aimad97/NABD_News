package com.example.nabd_news;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.ArticleMapper;
import com.example.nabd_news.data.FavoriteDao;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.utils.AppExecutors;

public class ArticleDetailActivity extends AppCompatActivity {

    // Shared key so MainActivity / FavoritesActivity and this Activity always
    // agree on the extra's name.
    public static final String EXTRA_ARTICLE = "article";

    private ImageView imgDetail;
    private TextView tvDetailTitle, tvDetailMeta, tvDetailContent;
    private Button btnFavorite, btnSource;

    private Article article;
    private FavoriteDao favoriteDao;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_article_detail);
        }

        imgDetail = findViewById(R.id.imgDetail);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailMeta = findViewById(R.id.tvDetailMeta);
        tvDetailContent = findViewById(R.id.tvDetailContent);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnSource = findViewById(R.id.btnSource);

        // --- Reading the data transmitted via the explicit Intent ---
        // Article implements Serializable (see model/Article.java).
        article = (Article) getIntent().getSerializableExtra(EXTRA_ARTICLE);

        if (article == null) {
            Toast.makeText(this, R.string.error_article_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindArticle(article);

        // --- Phase 5 : favoris locaux (Room / SQLite) ---
        favoriteDao = AppDatabase.getInstance(this).favoriteDao();
        btnFavorite.setEnabled(false); // until we know the current state
        checkFavoriteState();
        btnFavorite.setOnClickListener(v -> {
            if (isFavorite) {
                confirmRemoveFavorite();
            } else {
                addFavorite();
            }
        });

        // TODO (phase 6): implicit Intent (ACTION_VIEW) to open article.getUrl()
        btnSource.setOnClickListener(v ->
                Toast.makeText(this, R.string.source_coming_soon, Toast.LENGTH_SHORT).show());
    }

    // READ : is this article already saved? (background thread → UI thread)
    private void checkFavoriteState() {
        final int articleId = article.getId();
        AppExecutors.diskIO(() -> {
            boolean saved = favoriteDao.isFavorite(articleId);
            AppExecutors.mainThread(() -> {
                isFavorite = saved;
                updateFavoriteButton();
                btnFavorite.setEnabled(true);
            });
        });
    }

    // CREATE
    private void addFavorite() {
        btnFavorite.setEnabled(false);
        AppExecutors.diskIO(() -> {
            favoriteDao.insert(ArticleMapper.toFavorite(article));
            AppExecutors.mainThread(() -> {
                isFavorite = true;
                updateFavoriteButton();
                btnFavorite.setEnabled(true);
                Toast.makeText(this, R.string.favorite_added, Toast.LENGTH_SHORT).show();
            });
        });
    }

    // DELETE, behind a confirmation dialog (cahier des charges : boîte de dialogue)
    private void confirmRemoveFavorite() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_remove_favorite_title)
                .setMessage(R.string.dialog_remove_favorite_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> removeFavorite())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void removeFavorite() {
        btnFavorite.setEnabled(false);
        final int articleId = article.getId();
        AppExecutors.diskIO(() -> {
            favoriteDao.deleteById(articleId);
            AppExecutors.mainThread(() -> {
                isFavorite = false;
                updateFavoriteButton();
                btnFavorite.setEnabled(true);
                Toast.makeText(this, R.string.favorite_removed, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(isFavorite ? R.string.action_remove_favorite : R.string.action_add_favorite);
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

    // Back arrow in the action bar: return to whichever screen opened us
    // (news feed or favorites list).
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
