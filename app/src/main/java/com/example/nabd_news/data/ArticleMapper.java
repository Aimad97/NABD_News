package com.example.nabd_news.data;

import com.example.nabd_news.model.Article;

/**
 * Converts between the backend's Article (what the news feed/detail screen
 * use) and the locally-stored FavoriteArticle (what Room persists).
 */
public final class ArticleMapper {

    private ArticleMapper() {}

    /** Articles read in a cluster have no id: one is derived from their address, always the same. */
    public static int favoriteId(Article article) {
        return article.getId() != 0 || article.getUrl() == null ? article.getId() : article.getUrl().hashCode();
    }

    public static FavoriteArticle toFavorite(Article article) {
        return new FavoriteArticle(
                favoriteId(article),
                article.getTitle(),
                article.getDescription(),
                article.getContent(),
                article.getImageUrl(),
                article.getPublishedAt(),
                article.getSourceName(),
                article.getUrl()
        );
    }

    public static Article toArticle(FavoriteArticle favorite) {
        return new Article(
                favorite.getId(),
                favorite.getTitle(),
                favorite.getDescription(),
                favorite.getContent(),
                favorite.getImageUrl(),
                favorite.getPublishedAt(),
                favorite.getSourceName(),
                favorite.getUrl()
        );
    }
}
