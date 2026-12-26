package com.example.nabd_news.data;

import com.example.nabd_news.model.Article;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/** Articles read in a cluster come without an id, but each favorite needs its own. */
public class ArticleMapperTest {

    @Test
    public void idOfTheApiIsKept() {
        assertEquals(5, ArticleMapper.favoriteId(article(5, "https://a.example/1")));
    }

    @Test
    public void articlesWithoutIdDoNotReplaceEachOther() {
        int first = ArticleMapper.favoriteId(article(0, "https://a.example/1"));
        assertEquals(first, ArticleMapper.favoriteId(article(0, "https://a.example/1")));
        assertNotEquals(first, ArticleMapper.favoriteId(article(0, "https://a.example/2")));
    }

    private static Article article(int id, String url) {
        return new Article(id, "Titre", null, null, null, null, null, url);
    }
}
