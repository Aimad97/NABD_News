package com.example.nabd_news.Adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nabd_news.R;
import com.example.nabd_news.image.ArticleImages;
import com.example.nabd_news.model.Article;
import com.example.nabd_news.utils.Browser;
import com.example.nabd_news.utils.Dates;

import java.util.List;

/** Articles of a cluster, each with a button that opens the original in the browser. */
public class ArticleAdapter extends ArrayAdapter<Article> {

    public interface OnReadSource {
        void onReadSource(Article article);
    }

    private final OnReadSource onReadSource;

    public ArticleAdapter(@NonNull Context context, @NonNull List<Article> articles, OnReadSource onReadSource) {
        super(context, 0, articles);
        this.onReadSource = onReadSource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_article, parent, false);
        }

        Article article = getItem(position);

        ImageView imgArticle = view.findViewById(R.id.imgArticle);
        TextView tvSource = view.findViewById(R.id.tvArticleSource);
        TextView tvTitle = view.findViewById(R.id.tvArticleTitle);
        TextView tvDate = view.findViewById(R.id.tvArticleDate);

        if (article != null) {
            tvTitle.setText(article.getTitle());
            tvDate.setText(Dates.day(article.getPublishedAt()));
            // The source line is optional: no empty gap when the backend omits it
            String source = article.getSourceName();
            tvSource.setText(source);
            tvSource.setVisibility(source == null || source.isEmpty() ? View.GONE : View.VISIBLE);

            View btnRead = view.findViewById(R.id.btnReadSource);
            btnRead.setVisibility(Browser.canOpen(article.getUrl()) ? View.VISIBLE : View.GONE);
            btnRead.setOnClickListener(v -> onReadSource.onReadSource(article));

            ArticleImages.into(imgArticle, article.getImageUrl(), article.getUrl());
        }

        return view;
    }
}
