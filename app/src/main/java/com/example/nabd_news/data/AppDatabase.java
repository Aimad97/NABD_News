package com.example.nabd_news.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/** The file is created by Room the first time the database is used. */
@Database(entities = {FavoriteArticle.class, UserAccount.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String NAME = "nabd_database";

    public abstract FavoriteDao favoriteDao();

    public abstract UserDao userDao();

    private static volatile AppDatabase instance;

    /** v1 → v2 : adds the local accounts, and leaves the saved favorites untouched. */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `users` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`username` TEXT NOT NULL COLLATE NOCASE, "
                    + "`email` TEXT NOT NULL COLLATE NOCASE, "
                    + "`password_hash` TEXT NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = open(context, NAME);
                }
            }
        }
        return instance;
    }

    static AppDatabase open(Context context, String name) {
        return Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, name)
                .addMigrations(MIGRATION_1_2)
                .build();
    }
}
