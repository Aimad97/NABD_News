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
import com.example.nabd_news.data.FavoriteArticle;
import com.example.nabd_news.image.ArticleImages;
import com.example.nabd_news.utils.Dates;

import java.util.List;
public class FavoriteAdapter extends ArrayAdapter<FavoriteArticle> {
    public FavoriteAdapter(@NonNull Context context, @NonNull List<FavoriteArticle> favorites) {
        super(context, 0, favorites);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_article, parent, false);
        }

        FavoriteArticle favorite = getItem(position);

        ImageView imgArticle = view.findViewById(R.id.imgArticle);
        TextView tvSource = view.findViewById(R.id.tvArticleSource);
        TextView tvTitle = view.findViewById(R.id.tvArticleTitle);
        TextView tvDate = view.findViewById(R.id.tvArticleDate);

        if (favorite != null) {
            tvTitle.setText(favorite.getTitle());
            tvDate.setText(Dates.day(favorite.getPublishedAt()));
            // The source line is optional: no empty gap when the backend omits it
            String source = favorite.getSourceName();
            tvSource.setText(source);
            tvSource.setVisibility(source == null || source.isEmpty() ? View.GONE : View.VISIBLE);

            ArticleImages.into(imgArticle, favorite.getImageUrl(), favorite.getUrl());
        }

        return view;
    }
}
