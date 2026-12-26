package com.example.nabd_news.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/** The file is created by Room the first time the database is used. */
@Database(entities = {FavoriteArticle.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String NAME = "nabd_database";

    public abstract FavoriteDao favoriteDao();

    private static volatile AppDatabase instance;

    /** Same tables in both versions. */
    private static final Migration MIGRATION_1_3 = new Migration(1, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {}
    };

    /** v2 kept accounts on the phone; they are on the server again. Favorites are untouched. */
    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("DROP TABLE IF EXISTS `users`");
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
                .addMigrations(MIGRATION_1_3, MIGRATION_2_3)
                .build();
    }
}
