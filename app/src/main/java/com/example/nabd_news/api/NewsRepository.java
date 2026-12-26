package com.example.nabd_news.api;

import androidx.annotation.NonNull;

import com.example.nabd_news.model.Article;
import com.example.nabd_news.model.ArticleListResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Loads the news feed from the API and reduces every possible answer to one of three
 * outcomes, so that the screen always has something to show.
 */
public class NewsRepository {

    public interface Listener {
        /** @param articles never empty, without null entries */
        void onArticles(List<Article> articles);

        void onEmpty();

        /** No connection, HTTP error, or an answer that cannot be read. */
        void onError();
    }

    private final ApiService api;
    private Call<ArticleListResponse> current;

    public NewsRepository(ApiService api) {
        this.api = api;
    }

    public void load(int page, int pageSize, Listener listener) {
        cancel();
        current = api.getArticles(page, pageSize);
        current.enqueue(new Callback<ArticleListResponse>() {
            @Override
            public void onResponse(@NonNull Call<ArticleListResponse> call,
                                   @NonNull Response<ArticleListResponse> response) {
                if (call.isCanceled()) return;
                ArticleListResponse body = response.body(); // null on an HTTP error
                if (body == null || body.getArticles() == null) {
                    listener.onError();
                    return;
                }
                List<Article> articles = new ArrayList<>();
                for (Article article : body.getArticles()) {
                    if (article != null) articles.add(article);
                }
                if (articles.isEmpty()) {
                    listener.onEmpty();
                } else {
                    listener.onArticles(articles);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ArticleListResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) listener.onError();
            }
        });
    }

    /** The listener is not called after this. */
    public void cancel() {
        if (current != null) {
            current.cancel();
            current = null;
        }
    }
}
