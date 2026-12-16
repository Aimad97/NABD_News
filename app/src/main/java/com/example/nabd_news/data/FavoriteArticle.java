package com.example.nabd_news.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity for a locally-saved favorite article.
 * The primary key reuses the backend's own article id, so saving/un-saving
 * the same article is just an insert/delete keyed on that id — no lookup
 * needed first.
 */
@Entity(tableName = "favorite_articles")
public class FavoriteArticle {

    @PrimaryKey
    private int id;

    private String title;
    private String description;
    private String content;
    private String imageUrl;
    private String publishedAt;
    private String sourceName;
    private String url;

    public FavoriteArticle(int id, String title, String description, String content,
                            String imageUrl, String publishedAt, String sourceName, String url) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.content = content;
        this.imageUrl = imageUrl;
        this.publishedAt = publishedAt;
        this.sourceName = sourceName;
        this.url = url;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
    public String getPublishedAt() { return publishedAt; }
    public String getSourceName() { return sourceName; }
    public String getUrl() { return url; }
}
