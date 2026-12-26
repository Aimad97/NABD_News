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

import java.util.List;
public class ArticleAdapter extends ArrayAdapter<com.example.nabd_news.model.Article> {
    public ArticleAdapter(@NonNull Context context, @NonNull List<Article> articles) {
        super(context, 0, articles);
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
            tvDate.setText(article.getPublishedAt());
            // The source line is optional: no empty gap when the backend omits it
            String source = article.getSourceName();
            tvSource.setText(source);
            tvSource.setVisibility(source == null || source.isEmpty() ? View.GONE : View.VISIBLE);

            ArticleImages.into(imgArticle, article.getImageUrl(), article.getUrl());
        }

        return view;
    }
}
