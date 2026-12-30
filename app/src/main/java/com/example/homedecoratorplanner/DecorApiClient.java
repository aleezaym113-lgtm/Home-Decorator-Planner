package com.example.homedecoratorplanner;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DecorApiClient {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com/posts";

    public interface ApiCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    public static void fetchOnlineInspiration(ApiCallback<List<DecorItem>> callback) {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL + "?_limit=5");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONArray jsonArray = new JSONArray(response.toString());
                    List<DecorItem> items = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        int id = obj.getInt("id");
                        String title = obj.getString("title");
                        if (title.length() > 25) title = title.substring(0, 25);
                        title = capitalize(title);

                        items.add(new DecorItem(
                                2000 + id,
                                "Trend: " + title,
                                i % 2 == 0 ? "Living Room" : "Bedroom",
                                149.99 + (i * 35.0),
                                "Online trend idea: " + obj.getString("body").replace("\n", " "),
                                i % 2 == 1
                        ));
                    }
                    callback.onSuccess(items);
                } else {
                    callback.onError("Server returned HTTP " + responseCode);
                }
                conn.disconnect();
            } catch (Exception e) {
                callback.onError("Network error: " + e.getLocalizedMessage());
            }
        }).start();
    }

    public static void syncDecorItemToCloud(DecorItem item, ApiCallback<String> callback) {
        new Thread(() -> {
            try {
                URL url = new URL(BASE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);

                JSONObject payload = new JSONObject();
                payload.put("title", item.getTitle());
                payload.put("category", item.getCategory());
                payload.put("price", item.getPrice());
                payload.put("description", item.getDescription());

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = payload.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_CREATED || code == HttpURLConnection.HTTP_OK) {
                    callback.onSuccess("Synced successfully to cloud (HTTP " + code + ")");
                } else {
                    callback.onError("Failed with HTTP code " + code);
                }
                conn.disconnect();
            } catch (Exception e) {
                callback.onError("Cloud sync error: " + e.getLocalizedMessage());
            }
        }).start();
    }

    public static String getPostmanSampleCollectionJson() {
        return "{\n" +
                "  \"info\": {\n" +
                "    \"name\": \"Home Decorator Planner API\",\n" +
                "    \"schema\": \"https://schema.getpostman.com/json/collection/v2.1.0/collection.json\"\n" +
                "  },\n" +
                "  \"item\": [\n" +
                "    {\n" +
                "      \"name\": \"Get Decor Inspiration\",\n" +
                "      \"request\": {\n" +
                "        \"method\": \"GET\",\n" +
                "        \"url\": \"https://jsonplaceholder.typicode.com/posts?_limit=5\"\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"Sync Decor Item (POST)\",\n" +
                "      \"request\": {\n" +
                "        \"method\": \"POST\",\n" +
                "        \"header\": [{\"key\": \"Content-Type\", \"value\": \"application/json\"}],\n" +
                "        \"body\": {\n" +
                "          \"mode\": \"raw\",\n" +
                "          \"raw\": \"{\\n  \\\"title\\\": \\\"Nordic Wooden Table\\\",\\n  \\\"category\\\": \\\"Kitchen\\\",\\n  \\\"price\\\": 299.99\\n}\"\n" +
                "        },\n" +
                "        \"url\": \"https://jsonplaceholder.typicode.com/posts\"\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
