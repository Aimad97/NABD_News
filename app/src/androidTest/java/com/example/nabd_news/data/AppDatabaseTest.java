package com.example.nabd_news.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The database file: creation on first run, and upgrade from the previous version. */
@RunWith(AndroidJUnit4.class)
public class AppDatabaseTest {

    private static final String NAME = "test_database";

    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private AppDatabase database;

    @Before
    public void startWithoutFile() {
        context.deleteDatabase(NAME);
    }

    @After
    public void deleteFile() {
        if (database != null) database.close();
        context.deleteDatabase(NAME);
    }

    @Test
    public void fileIsCreatedOnFirstUse() {
        File file = context.getDatabasePath(NAME);
        assertFalse(file.exists());

        database = AppDatabase.open(context, NAME);
        assertTrue(database.favoriteDao().getAll().isEmpty());

        assertTrue(file.exists());
    }

    @Test
    public void upgradeFromVersion1KeepsFavorites() {
        createOldDatabase(1);
        assertFavoriteKept();
    }

    @Test
    public void upgradeFromVersion2KeepsFavoritesAndRemovesAccounts() {
        createOldDatabase(2);
        assertFavoriteKept();
        try (Cursor users = database.query("SELECT name FROM sqlite_master WHERE name = 'users'", null)) {
            assertEquals(0, users.getCount());
        }
    }

    /** The tables exactly as the older versions of the app created them. */
    private void createOldDatabase(int version) {
        File file = context.getDatabasePath(NAME);
        file.getParentFile().mkdirs();
        SQLiteDatabase old = SQLiteDatabase.openOrCreateDatabase(file, null);
        old.execSQL("CREATE TABLE IF NOT EXISTS `favorite_articles` (`id` INTEGER NOT NULL, "
                + "`title` TEXT, `description` TEXT, `content` TEXT, `imageUrl` TEXT, "
                + "`publishedAt` TEXT, `sourceName` TEXT, `url` TEXT, PRIMARY KEY(`id`))");
        old.execSQL("INSERT INTO favorite_articles (id, title) VALUES (42, 'Gardé')");
        if (version == 2) {
            old.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`username` TEXT NOT NULL COLLATE NOCASE, `email` TEXT NOT NULL COLLATE NOCASE, "
                    + "`password_hash` TEXT NOT NULL)");
            old.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)");
            old.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)");
        }
        old.setVersion(version);
        old.close();
    }

    private void assertFavoriteKept() {
        database = AppDatabase.open(context, NAME);
        List<FavoriteArticle> favorites = database.favoriteDao().getAll();
        assertEquals(1, favorites.size());
        assertEquals("Gardé", favorites.get(0).getTitle());
    }
}
