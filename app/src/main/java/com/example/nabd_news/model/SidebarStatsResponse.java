package com.example.nabd_news.model;

import java.util.Collections;
import java.util.List;

/** Response of GET /api/v1/stats/sidebar. Unlike the other schemas, its keys are in camelCase. */
public class SidebarStatsResponse {
    private List<Publisher> publishers;
    private List<BriefingItem> briefing;
    private List<TrendingTopic> trending;
    private LanguageSplit language;

    public List<Publisher> getPublishers() { return orEmpty(publishers); }
    public List<BriefingItem> getBriefing() { return orEmpty(briefing); }
    public List<TrendingTopic> getTrending() { return orEmpty(trending); }
    public LanguageSplit getLanguage() { return language; }

    private static <T> List<T> orEmpty(List<T> list) {
        return list != null ? list : Collections.emptyList();
    }

    public static class Publisher {
        private String name;
        private String topHeadline;
        private String topUrl;
        private int articleCount;

        public String getName() { return name; }
        public String getTopHeadline() { return topHeadline; }
        public String getTopUrl() { return topUrl; }
        public int getArticleCount() { return articleCount; }
    }

    public static class BriefingItem {
        private int clusterId;
        private String summary;
        private String topic;

        public int getClusterId() { return clusterId; }
        public String getSummary() { return summary; }
        public String getTopic() { return topic; }
    }

    public static class TrendingTopic {
        private String label;
        private int count;

        public String getLabel() { return label; }
        public int getCount() { return count; }
    }

    public static class LanguageSplit {
        private int arabic;
        private int french;
        private int english;
        private int totalArticles;

        public int getArabic() { return arabic; }
        public int getFrench() { return french; }
        public int getEnglish() { return english; }
        public int getTotalArticles() { return totalArticles; }
    }
}
