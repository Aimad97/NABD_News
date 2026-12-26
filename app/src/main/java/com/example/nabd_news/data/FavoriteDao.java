package com.example.nabd_news.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * CRUD surface for local favorites (cahier des charges: CRUD complet,
 * persistance locale). REPLACE on insert means saving an article that's
 * already a favorite just overwrites the existing row (acts as an upsert).
 */
@Dao
public interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FavoriteArticle favorite);

    @Delete
    void delete(FavoriteArticle favorite);

    /** The address also counts: the same article has an id in the article list but none in a cluster. */
    @Query("DELETE FROM favorite_articles WHERE id = :articleId OR url = :url")
    void deleteArticle(int articleId, String url);

    @Query("SELECT * FROM favorite_articles ORDER BY publishedAt DESC, id DESC")
    List<FavoriteArticle> getAll();

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_articles WHERE id = :articleId OR url = :url)")
    boolean isFavorite(int articleId, String url);
}
