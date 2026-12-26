package com.example.nabd_news;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * An OkHttpClient that answers from a table instead of the network. Everything above it
 * (Retrofit, Gson, the app's own code) is the real thing. An unknown URL fails like a
 * connection error.
 */
public class FakeHttp {

    private static class Canned {
        int code;
        String contentType;
        byte[] body;
    }

    private final Map<String, Canned> answers = new HashMap<>();
    public final List<String> requested = new ArrayList<>();
    /** "path | Authorization | body" of each POST. */
    public final BlockingQueue<String> posted = new LinkedBlockingQueue<>();

    public FakeHttp on(String url, int code, String contentType, String body) {
        Canned canned = new Canned();
        canned.code = code;
        canned.contentType = contentType;
        canned.body = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        answers.put(url, canned);
        return this;
    }

    public OkHttpClient client() {
        return new OkHttpClient.Builder().addInterceptor(chain -> {
            String url = chain.request().url().toString();
            synchronized (requested) {
                requested.add(url);
            }
            if (chain.request().body() != null) {
                Buffer body = new Buffer();
                chain.request().body().writeTo(body);
                posted.add(chain.request().url().encodedPath() + " | "
                        + chain.request().header("Authorization") + " | " + body.readUtf8());
            }
            Canned canned = answers.get(url);
            if (canned == null) {
                throw new IOException("Unreachable: " + url);
            }
            return new Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(canned.code)
                    .message("fake")
                    .header("Content-Type", canned.contentType)
                    .body(ResponseBody.create(canned.body, MediaType.parse(canned.contentType)))
                    .build();
        }).build();
    }
}
