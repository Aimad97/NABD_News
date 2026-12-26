package com.example.nabd_news.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nabd_news.R;
import com.example.nabd_news.image.ArticleImages;
import com.example.nabd_news.model.Cluster;
import com.example.nabd_news.utils.Dates;

import java.time.LocalDateTime;
import java.util.List;

/** Cards of the feed: one per cluster (event). */
public class ClusterAdapter extends ArrayAdapter<Cluster> {

    private static final int MAX_SOURCES = 3;

    public ClusterAdapter(@NonNull Context context, @NonNull List<Cluster> clusters) {
        super(context, 0, clusters);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_cluster, parent, false);
        }

        Cluster cluster = getItem(position);
        if (cluster != null) {
            ((TextView) view.findViewById(R.id.tvClusterTitle)).setText(cluster.getHeadline());
            setOrHide(view.findViewById(R.id.tvClusterTopic), topicOf(cluster));
            setOrHide(view.findViewById(R.id.tvClusterSummary), cluster.getAiSummary());
            setOrHide(view.findViewById(R.id.tvClusterSources), sourcesOf(cluster.getSources()));
            ((TextView) view.findViewById(R.id.tvClusterMeta)).setText(metaOf(getContext(), cluster));
            ArticleImages.into(view.findViewById(R.id.imgCluster), cluster.getImageUrl(), null);
        }
        return view;
    }

    /** "Politique", or "Politique · Société" when topic and category differ. */
    public static String topicOf(Cluster cluster) {
        String topic = cluster.getTopicLabel();
        String category = cluster.getCategory();
        if (topic == null || topic.isEmpty()) return category;
        return category == null || category.isEmpty() || category.equalsIgnoreCase(topic)
                ? topic : topic + "  ·  " + category;
    }

    /** "5 articles  ·  Il y a 2 h" */
    public static String metaOf(Context context, Cluster cluster) {
        String count = context.getResources().getQuantityString(
                R.plurals.article_count, cluster.getArticleCount(), cluster.getArticleCount());
        String date = Dates.relative(context, cluster.getPublishedAt(), LocalDateTime.now());
        return date.isEmpty() ? count : count + "  ·  " + date;
    }

    public static void setOrHide(TextView view, String text) {
        view.setText(text);
        view.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private static String sourcesOf(List<String> sources) {
        String shown = String.join("  ·  ", sources.subList(0, Math.min(MAX_SOURCES, sources.size())));
        return sources.size() > MAX_SOURCES ? shown + "  +" + (sources.size() - MAX_SOURCES) : shown;
    }
}
