package com.example.nabd_news.data;

import android.content.Context;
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
import static org.junit.Assert.assertNotNull;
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
        database.userDao().insert(new UserAccount(0, "aimad", "a@example.com", "hash"));

        assertTrue(file.exists());
    }

    @Test
    public void accountsSurviveClosingTheDatabase() {
        database = AppDatabase.open(context, NAME);
        database.userDao().insert(new UserAccount(0, "aimad", "a@example.com", "hash"));
        database.close();

        database = AppDatabase.open(context, NAME);
        assertNotNull(database.userDao().findByLogin("aimad"));
    }

    @Test
    public void upgradeFromVersion1KeepsFavorites() {
        // The table exactly as version 1 of the app created it
        File file = context.getDatabasePath(NAME);
        file.getParentFile().mkdirs();
        SQLiteDatabase v1 = SQLiteDatabase.openOrCreateDatabase(file, null);
        v1.execSQL("CREATE TABLE IF NOT EXISTS `favorite_articles` (`id` INTEGER NOT NULL, "
                + "`title` TEXT, `description` TEXT, `content` TEXT, `imageUrl` TEXT, "
                + "`publishedAt` TEXT, `sourceName` TEXT, `url` TEXT, PRIMARY KEY(`id`))");
        v1.execSQL("INSERT INTO favorite_articles (id, title) VALUES (42, 'Gardé')");
        v1.setVersion(1);
        v1.close();

        database = AppDatabase.open(context, NAME);

        List<FavoriteArticle> favorites = database.favoriteDao().getAll();
        assertEquals(1, favorites.size());
        assertEquals("Gardé", favorites.get(0).getTitle());
        assertTrue(database.userDao().insert(new UserAccount(0, "aimad", "a@example.com", "hash")) > 0);
    }
}
