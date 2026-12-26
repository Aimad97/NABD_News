package com.example.nabd_news;

import android.os.Bundle;
import android.widget.TextView;

import com.example.nabd_news.data.AppDatabase;
import com.example.nabd_news.data.FavoriteDao;
import com.example.nabd_news.data.UserAccount;
import com.example.nabd_news.data.UserDao;
import com.example.nabd_news.utils.AppExecutors;
import com.example.nabd_news.utils.SessionManager;

/**
 * Profil : compte connecté et nombre de favoris enregistrés (Room).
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
        ((TextView) findViewById(R.id.tvProfileUsername)).setText(account);
        loadEmail();

        tvProfileFavoritesCount = findViewById(R.id.tvProfileFavoritesCount);
        findViewById(R.id.cardProfileFavorites)
                .setOnClickListener(v -> openDestination(R.id.nav_favorites));

        favoriteDao = AppDatabase.getInstance(this).favoriteDao();
    }

    private void loadEmail() {
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        UserDao users = AppDatabase.getInstance(this).userDao();
        long userId = new SessionManager(this).getUserId();
        AppExecutors.diskIO(() -> {
            UserAccount user = users.findById(userId);
            if (user != null) {
                AppExecutors.mainThread(() -> tvProfileEmail.setText(user.getEmail()));
            }
        });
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
