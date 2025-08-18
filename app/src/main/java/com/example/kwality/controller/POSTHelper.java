package com.example.kwality.controller;

import org.json.JSONObject;

import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class POSTHelper {

    private static final OkHttpClient httpClient = new OkHttpClient();

    public static void postData(JSONObject payload, String url,Callback cb) {
        RequestBody body = RequestBody.create(
                payload.toString(),
                MediaType.get("application/json; charset=utf-8")
        );
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        httpClient.newCall(request).enqueue(cb);
    }
}
