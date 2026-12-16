package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nabd_news.Adapter.FavoriteAdapter;
import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.ArticleMapper;
import com.example.nabd_news.data.FavoriteArticle;
import com.example.nabd_news.data.FavoriteDao;
import com.example.nabd_news.utils.AppExecutors;

import java.util.ArrayList;
import java.util.List;

/**
 * Phase 5 — liste des favoris enregistrés localement (Room / SQLite).
 * Tap  : ouvre le détail de l'article (Intent explicite).
 * Appui long : boîte de dialogue de confirmation, puis suppression.
 */
public class FavoritesActivity extends AppCompatActivity {

    private ListView listViewFavorites;
    private ProgressBar progressFavorites;
    private TextView tvEmptyFavorites;

    private FavoriteDao favoriteDao;
    private FavoriteAdapter adapter;
    private final List<FavoriteArticle> favorites = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_favorites);
        }

        listViewFavorites = findViewById(R.id.listViewFavorites);
        progressFavorites = findViewById(R.id.progressFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);

        favoriteDao = AppDatabase.getInstance(this).favoriteDao();
        adapter = new FavoriteAdapter(this, favorites);
        listViewFavorites.setAdapter(adapter);

        // READ (detail) — explicit Intent with the rebuilt Article
        listViewFavorites.setOnItemClickListener((parent, view, position, id) -> {
            FavoriteArticle fav = favorites.get(position);
            Intent intent = new Intent(FavoritesActivity.this, ArticleDetailActivity.class);
            intent.putExtra(ArticleDetailActivity.EXTRA_ARTICLE, ArticleMapper.toArticle(fav));
            startActivity(intent);
        });

        // DELETE — long press → confirmation dialog
        listViewFavorites.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(favorites.get(position));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we come back (an article may have been removed
        // from the detail screen in the meantime).
        loadFavorites();
    }

    // READ (list) — background thread, ProgressBar while loading
    private void loadFavorites() {
        progressFavorites.setVisibility(View.VISIBLE);
        AppExecutors.diskIO(() -> {
            List<FavoriteArticle> result = favoriteDao.getAll();
            AppExecutors.mainThread(() -> {
                progressFavorites.setVisibility(View.GONE);
                favorites.clear();
                favorites.addAll(result);
                adapter.notifyDataSetChanged();
                showEmptyState(favorites.isEmpty());
            });
        });
    }

    private void confirmDelete(FavoriteArticle favorite) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_remove_favorite_title)
                .setMessage(getString(R.string.dialog_remove_favorite_named, favorite.getTitle()))
                .setPositiveButton(R.string.action_delete, (dialog, which) -> deleteFavorite(favorite))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void deleteFavorite(FavoriteArticle favorite) {
        AppExecutors.diskIO(() -> {
            favoriteDao.delete(favorite);
            AppExecutors.mainThread(() -> {
                favorites.remove(favorite);
                adapter.notifyDataSetChanged();
                showEmptyState(favorites.isEmpty());
                Toast.makeText(this, R.string.favorite_removed, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void showEmptyState(boolean empty) {
        tvEmptyFavorites.setVisibility(empty ? View.VISIBLE : View.GONE);
        listViewFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
