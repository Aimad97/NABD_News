package com.example.nabd_news.model;

import com.google.gson.annotations.SerializedName;

/** Schema PaginationMeta of the backend. */
public class PaginationMeta {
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
