package com.example.nabd_news.image;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.HttpUrl;

/**
 * Finds the preview image that a news site declares in its page for link sharing
 * (Open Graph, or the Twitter equivalent).
 */
final class PreviewImageFinder {

    /** From the most to the least reliable. */
    private static final String[] IMAGE_PROPERTIES = {
            "og:image", "og:image:secure_url", "og:image:url", "twitter:image", "twitter:image:src"
    };

    private static final Pattern META_TAG =
            Pattern.compile("<meta\\b[^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ATTRIBUTE =
            Pattern.compile("([\\w:-]+)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))");

    private PreviewImageFinder() {}

    /** @param page address of the page, to resolve relative image addresses */
    @Nullable
    static HttpUrl find(String html, HttpUrl page) {
        Map<String, HttpUrl> found = new HashMap<>();
        Matcher tags = META_TAG.matcher(html);
        while (tags.find()) {
            String property = null;
            String content = null;
            Matcher attributes = ATTRIBUTE.matcher(tags.group());
            while (attributes.find()) {
                String name = attributes.group(1).toLowerCase(Locale.ROOT);
                String value = firstNonNull(attributes.group(2), attributes.group(3), attributes.group(4));
                if (name.equals("property") || name.equals("name")) {
                    property = value.toLowerCase(Locale.ROOT);
                } else if (name.equals("content")) {
                    content = value.trim();
                }
            }
            if (property == null || content == null || content.isEmpty() || found.containsKey(property)) {
                continue;
            }
            HttpUrl image = page.resolve(decodeAmpersands(content)); // null unless http(s)
            if (image != null) {
                found.put(property, image);
            }
        }
        for (String property : IMAGE_PROPERTIES) {
            HttpUrl image = found.get(property);
            if (image != null) return image;
        }
        return null;
    }

    /** @return null for anything that is not a complete http(s) address */
    @Nullable
    static HttpUrl parse(@Nullable String url) {
        return url == null ? null : HttpUrl.parse(url.trim());
    }

    private static String decodeAmpersands(String value) {
        return value.replace("&amp;", "&").replace("&#038;", "&").replace("&#38;", "&");
    }

    private static String firstNonNull(String a, String b, String c) {
        return a != null ? a : b != null ? b : c;
    }
}
