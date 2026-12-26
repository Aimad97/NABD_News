package com.example.nabd_news;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.nabd_news.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

/**
 * Shared navigation: the drawer (Accueil / Statistiques / Favoris / Profil / Se déconnecter) and the Home
 * button in the center of the top bar.
 * The screens that are drawer entries extend this class and call
 * {@link #setupDrawer(int)} right after setContentView(). Their layout must contain
 * drawerLayout, toolbar and navigationView.
 */
public abstract class BaseDrawerActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private OnBackPressedCallback closeDrawerOnBack;
    @IdRes
    private int currentItemId;

    protected void setupDrawer(@IdRes int currentItemId) {
        this.currentItemId = currentItemId;
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        // The toolbar must be the action bar before the toggle is created: the toggle
        // then replaces the toolbar's navigation click listener with its own.
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Home is in its place
        }
        findViewById(R.id.btnHome).setOnClickListener(v -> openDestination(R.id.nav_home));

        drawerToggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_open, R.string.nav_close);
        drawerToggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.nabd_text_primary));
        drawerLayout.addDrawerListener(drawerToggle);

        // Back closes an open drawer first, then behaves as usual.
        closeDrawerOnBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawerOnBack);
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                closeDrawerOnBack.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                closeDrawerOnBack.setEnabled(false);
            }
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_logout) {
                logout();
                return false;
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            openDestination(item.getItemId());
            return true;
        });

        bindHeader(navigationView.getHeaderView(0));
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (drawerToggle != null) {
            drawerToggle.syncState();
            // The drawer may have been restored open (screen rotation).
            closeDrawerOnBack.setEnabled(drawerLayout.isDrawerOpen(GravityCompat.START));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (navigationView != null) {
            // Coming back here from another entry: highlight this screen again.
            navigationView.setCheckedItem(currentItemId);
        }
    }

    /**
     * Opens a drawer entry with an explicit Intent. The news feed always stays at the
     * bottom of the stack, so Back from Favoris or Profil returns to it.
     */
    protected void openDestination(@IdRes int itemId) {
        if (itemId == currentItemId) {
            onCurrentDestinationReselected();
            return;
        }
        Intent intent;
        if (itemId == R.id.nav_home) {
            intent = MainActivity.homeIntent(this);
        } else if (itemId == R.id.nav_stats) {
            intent = new Intent(this, StatsActivity.class);
        } else if (itemId == R.id.nav_favorites) {
            intent = new Intent(this, FavoritesActivity.class);
        } else if (itemId == R.id.nav_profile) {
            intent = new Intent(this, ProfileActivity.class);
        } else {
            return;
        }
        startActivity(intent);
        if (currentItemId != R.id.nav_home) {
            finish();
        }
    }

    /** The user asked for the screen that is already displayed. */
    protected void onCurrentDestinationReselected() {}

    /** Ends the session. The task is cleared so that Back cannot return to a logged-in screen. */
    protected void logout() {
        new SessionManager(this).clear();
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    /** Account name saved at login (the e-mail address), or a neutral label. */
    protected String getAccountName() {
        String username = new SessionManager(this).getUsername();
        return username == null || username.isEmpty()
                ? getString(R.string.nav_account_fallback)
                : username;
    }

    protected static String initialOf(@NonNull String name) {
        return name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase();
    }

    private void bindHeader(View header) {
        String account = getAccountName();
        ((TextView) header.findViewById(R.id.tvNavAccount)).setText(account);
        ((TextView) header.findViewById(R.id.tvNavAvatar)).setText(initialOf(account));

        // The drawer is drawn behind the status bar: push the header content below it.
        // The height is read from the window because, on a phone with a camera cutout, the
        // insets passed to this listener have already been consumed by the drawer.
        final int basePaddingTop = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (view, windowInsets) -> {
            WindowInsetsCompat window = ViewCompat.getRootWindowInsets(view);
            int statusBar = window == null ? 0
                    : window.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            view.setPadding(view.getPaddingLeft(), basePaddingTop + statusBar,
                    view.getPaddingRight(), view.getPaddingBottom());
            return windowInsets;
        });
    }
}
