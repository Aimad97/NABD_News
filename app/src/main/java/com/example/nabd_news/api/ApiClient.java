package com.example.nabd_news.api;

import java.security.SecureRandom;
import java.security.cert.X509Certificate;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://68.221.174.36/";
    private static final String BACKEND_HOST = "68.221.174.36";

    private static Retrofit retrofit;

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            // Not BODY: it would write passwords and tokens to Logcat
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = createOkHttpClient(logging);

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /**
     * Builds an OkHttpClient that accepts the self-signed certificate on 68.221.174.36.
     * TODO: Remove custom SSL trust once the backend uses a domain with a CA-signed certificate.
     */
    private static OkHttpClient createOkHttpClient(HttpLoggingInterceptor logging) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .addInterceptor(logging);

        try {
            X509TrustManager trustManager = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{trustManager}, new SecureRandom());
            SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            builder.sslSocketFactory(sslSocketFactory, trustManager);
            builder.hostnameVerifier((hostname, session) -> BACKEND_HOST.equals(hostname));
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure TLS client", e);
        }

        return builder.build();
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
