package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Paginated response of GET /api/v1/articles:
 * { "meta": { "page", "page_size", "total", "pages" }, "articles": [ ... ] }
 */
public class ArticleListResponse {
    private Meta meta;
    private List<Article> articles;

    public Meta getMeta() { return meta; }
    public List<Article> getArticles() { return articles; }

    public static class Meta {
        private int page;

        @SerializedName("page_size")
        private int pageSize;

        private int total;
        private int pages;

        public int getPage() { return page; }
        public int getPageSize() { return pageSize; }
        public int getTotal() { return total; }
        public int getPages() { return pages; }
    }
}
