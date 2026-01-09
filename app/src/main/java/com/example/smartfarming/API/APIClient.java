package com.example.smartfarming.API;

import java.util.concurrent.TimeUnit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;

public class APIClient {
    private static final String URL = "https://nodejsv1-1.onrender.com";

    private static RestAPI apiService;
    public static RestAPI getApiService(){
        if(apiService == null){
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(120, TimeUnit.SECONDS)
                    .readTimeout(120, TimeUnit.SECONDS)
                    .writeTimeout(120, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)
                    .build();

            apiService = retrofit.create(RestAPI.class);
        }
        return apiService;
    }
    public static String getBaseUrl() {
        return URL;
    }
}
