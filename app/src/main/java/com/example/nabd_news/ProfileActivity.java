package com.example.nabd_news;

import android.os.Bundle;
import android.widget.TextView;

import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.FavoriteDao;
import com.example.nabd_news.utils.AppExecutors;
import com.example.nabd_news.utils.ThemeManager;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * Profil : compte connecté, préférences d'affichage et nombre de favoris enregistrés (Room).
 */
public class ProfileActivity extends BaseDrawerActivity {

    private TextView tvProfileFavoritesCount;
    private FavoriteDao favoriteDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setupDrawer(R.id.nav_profile);
        setTitle(R.string.title_profile);

        String account = getAccountName();
        ((TextView) findViewById(R.id.tvProfileAvatar)).setText(initialOf(account));
        ((TextView) findViewById(R.id.tvProfileEmail)).setText(account);

        tvProfileFavoritesCount = findViewById(R.id.tvProfileFavoritesCount);
        findViewById(R.id.cardProfileFavorites)
                .setOnClickListener(v -> openDestination(R.id.nav_favorites));

        MaterialSwitch switchDarkMode = findViewById(R.id.switchDarkMode);
        switchDarkMode.setChecked(ThemeManager.isDarkModeActive(this));
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked != ThemeManager.isDarkModeActive(this)) {
                ThemeManager.setDarkMode(this, isChecked);
            }
        });
        findViewById(R.id.cardProfileDarkMode)
                .setOnClickListener(v -> switchDarkMode.toggle());

        favoriteDao = AppDatabase.getInstance(this).favoriteDao();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Same pattern as FavoritesActivity: Room off the UI thread
        AppExecutors.diskIO(() -> {
            int count = favoriteDao.getAll().size();
            AppExecutors.mainThread(() -> tvProfileFavoritesCount.setText(String.valueOf(count)));
        });
    }
}
