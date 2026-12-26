package com.example.nabd_news.model;

import java.util.List;

/**
 * Paginated response of GET /api/v1/articles:
 * { "meta": { "page", "page_size", "total", "pages" }, "articles": [ ... ] }
 */
public class ArticleListResponse {
    private PaginationMeta meta;
    private List<Article> articles;

    public PaginationMeta getMeta() { return meta; }
    public List<Article> getArticles() { return articles; }
}
