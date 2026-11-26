package com.montassar.meteoscore.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Small HTTP/JSON client: network work off the UI thread, callbacks on the UI thread. */
public final class ApiClient {

    public interface JsonCallback {
        void onSuccess(JSONObject json);

        void onError(String message);
    }

    private static final int TIMEOUT_MS = 15_000;
    private static final String USER_AGENT = "MeteoScoreAndroid/1.0 (Android student project)";
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private ApiClient() {
    }

    public static void get(String urlString, JsonCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                JSONObject json = request(urlString);
                MAIN_HANDLER.post(() -> callback.onSuccess(json));
            } catch (Exception error) {
                String message = error.getMessage() == null
                        ? "Erreur réseau inconnue" : error.getMessage();
                MAIN_HANDLER.post(() -> callback.onError(message));
            }
        });
    }

    private static JSONObject request(String urlString) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("Service indisponible (HTTP " + status + ")");
            }

            InputStream stream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            reader.close();
            return new JSONObject(body.toString());
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
