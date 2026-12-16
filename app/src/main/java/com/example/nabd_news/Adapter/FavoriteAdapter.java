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

import com.bumptech.glide.Glide;
import com.example.nabd_news.R;
import com.example.nabd_news.data.FavoriteArticle;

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
        TextView tvTitle = view.findViewById(R.id.tvArticleTitle);
        TextView tvDate = view.findViewById(R.id.tvArticleDate);

        if (favorite != null) {
            tvTitle.setText(favorite.getTitle());
            tvDate.setText(favorite.getPublishedAt());

            Glide.with(getContext())
                    .load(favorite.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(imgArticle);
        }

        return view;
    }
}
