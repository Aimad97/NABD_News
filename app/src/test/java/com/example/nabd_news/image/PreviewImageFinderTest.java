package com.example.nabd_news.image;

import org.junit.Test;

import okhttp3.HttpUrl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class PreviewImageFinderTest {

    private static final HttpUrl PAGE = HttpUrl.parse("https://site.ma/economie/article.html");

    @Test
    public void readsOpenGraphImage() {
        assertFound("https://cdn.site.ma/a.jpg",
                "<head><meta property=\"og:image\" content=\"https://cdn.site.ma/a.jpg\" /></head>");
    }

    @Test
    public void acceptsAnyAttributeOrderAndQuoteStyle() {
        assertFound("https://cdn.site.ma/a.jpg",
                "<META content='https://cdn.site.ma/a.jpg' data-x=1 property='og:image'>");
    }

    @Test
    public void prefersOpenGraphOverTwitter() {
        assertFound("https://cdn.site.ma/og.jpg",
                "<meta name=\"twitter:image\" content=\"https://cdn.site.ma/tw.jpg\">"
                        + "<meta property=\"og:image\" content=\"https://cdn.site.ma/og.jpg\">");
    }

    @Test
    public void fallsBackToTwitterImage() {
        assertFound("https://cdn.site.ma/tw.jpg",
                "<meta property=\"og:title\" content=\"x\">"
                        + "<meta name=\"twitter:image\" content=\"https://cdn.site.ma/tw.jpg\">");
    }

    @Test
    public void skipsAnUnusableOpenGraphImage() {
        assertFound("https://cdn.site.ma/tw.jpg",
                "<meta property=\"og:image\" content=\"\">"
                        + "<meta name=\"twitter:image\" content=\"https://cdn.site.ma/tw.jpg\">");
    }

    @Test
    public void resolvesRelativeAndProtocolRelativeAddresses() {
        assertFound("https://site.ma/img/a.jpg", "<meta property=\"og:image\" content=\"/img/a.jpg\">");
        assertFound("https://cdn.ma/a.jpg", "<meta property=\"og:image\" content=\"//cdn.ma/a.jpg\">");
    }

    @Test
    public void decodesEscapedAmpersands() {
        assertFound("https://cdn.site.ma/i?w=1&h=2",
                "<meta property=\"og:image\" content=\"https://cdn.site.ma/i?w=1&amp;h=2\">");
        assertFound("https://cdn.site.ma/i?w=1&h=2",
                "<meta property=\"og:image\" content=\"https://cdn.site.ma/i?w=1&#038;h=2\">");
    }

    @Test
    public void returnsNullWhenThePageHasNoPreview() {
        assertNull(PreviewImageFinder.find("<head><title>x</title></head>", PAGE));
        assertNull(PreviewImageFinder.find("", PAGE));
        assertNull(PreviewImageFinder.find("<meta property=\"og:image\" content=\"data:image/png;base64,AA\">", PAGE));
    }

    @Test
    public void onlyWebAddressesAreUsable() {
        assertEquals("https://a.ma/x.jpg", String.valueOf(PreviewImageFinder.parse("  https://a.ma/x.jpg ")));
        assertNull(PreviewImageFinder.parse(null));
        assertNull(PreviewImageFinder.parse(""));
        assertNull(PreviewImageFinder.parse("null"));
        assertNull(PreviewImageFinder.parse("not a url"));
        assertNull(PreviewImageFinder.parse("file:///data/data/x"));
        assertNull(PreviewImageFinder.parse("https://"));
    }

    private static void assertFound(String expected, String html) {
        assertEquals(expected, String.valueOf(PreviewImageFinder.find(html, PAGE)));
    }
}
