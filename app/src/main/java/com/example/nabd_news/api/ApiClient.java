package com.example.nabd_news.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
public class ApiClient {
    // TODO: replace with your backend's real base URL.
    // - Emulator reaching a server running on your own machine: http://10.0.2.2:<port>/
    // - A real device on the same Wi-Fi: http://<your-pc-lan-ip>:<port>/
    // - A deployed backend (Render/Railway/etc.): https://your-app.onrender.com/
    private static final String BASE_URL = "http://10.0.2.2:5000/";

    private static Retrofit retrofit;

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
}
