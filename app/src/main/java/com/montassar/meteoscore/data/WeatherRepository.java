package com.montassar.meteoscore.data;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Consumes the three Open-Meteo endpoints and maps JSON to domain objects. */
public class WeatherRepository {

    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search?name=%s&count=8&language=fr&format=json";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude=%1$s&longitude=%2$s"
            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,is_day"
            + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max,uv_index_max"
            + "&timezone=auto&forecast_days=7";
    private static final String AIR_URL = "https://air-quality-api.open-meteo.com/v1/air-quality"
            + "?latitude=%1$s&longitude=%2$s&current=us_aqi&hourly=us_aqi"
            + "&timezone=auto&forecast_days=7";

    private final Context context;

    public WeatherRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public void searchPlaces(String query, ApiCallback<List<Place>> callback) {
        if (!isOnline()) {
            callback.onError("Aucune connexion Internet disponible");
            return;
        }
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = String.format(Locale.US, GEOCODING_URL, encoded);
        ApiClient.get(url, new ApiClient.JsonCallback() {
            @Override
            public void onSuccess(JSONObject json) {
                List<Place> places = new ArrayList<>();
                JSONArray results = json.optJSONArray("results");
                if (results != null) {
                    for (int i = 0; i < results.length(); i++) {
                        places.add(Place.fromJson(results.optJSONObject(i)));
                    }
                }
                callback.onSuccess(places);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void loadWeather(Place place, ApiCallback<WeatherBundle> callback) {
        if (!isOnline()) {
            callback.onError("Aucune connexion Internet disponible");
            return;
        }
        String lat = String.format(Locale.US, "%.4f", place.getLatitude());
        String lon = String.format(Locale.US, "%.4f", place.getLongitude());
        String forecastUrl = String.format(Locale.US, FORECAST_URL, lat, lon);

        ApiClient.get(forecastUrl, new ApiClient.JsonCallback() {
            @Override
            public void onSuccess(JSONObject json) {
                try {
                    CurrentConditions current = parseCurrent(json.optJSONObject("current"));
                    List<DayForecast> days = parseDays(json.optJSONObject("daily"));
                    loadAirQuality(place, lat, lon, current, days, callback);
                } catch (Exception error) {
                    callback.onError("Données météo invalides");
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    private void loadAirQuality(Place place, String lat, String lon, CurrentConditions current,
                                List<DayForecast> days, ApiCallback<WeatherBundle> callback) {
        String url = String.format(Locale.US, AIR_URL, lat, lon);
        ApiClient.get(url, new ApiClient.JsonCallback() {
            @Override
            public void onSuccess(JSONObject json) {
                // Air quality is an optional enhancement: keep the forecast usable if it fails.
                try {
                    JSONObject currentAir = json.optJSONObject("current");
                    double currentAqi = currentAir == null
                            ? current.getAirQualityIndex() : currentAir.optDouble("us_aqi", 0);
                    CurrentConditions enriched = new CurrentConditions(
                            current.getTemperature(), current.getApparentTemperature(),
                            current.getHumidity(), current.getWindSpeed(),
                            current.getWeatherCode(), current.getIsDay(), currentAqi);

                    Map<String, double[]> dailyTotals = averageDailyAqi(json.optJSONObject("hourly"));
                    List<DayForecast> enrichedDays = new ArrayList<>();
                    for (DayForecast day : days) {
                        double[] values = dailyTotals.get(day.getDate());
                        double aqi = values == null || values[1] == 0 ? currentAqi : values[0] / values[1];
                        enrichedDays.add(new DayForecast(
                                day.getDate(), day.getWeatherCode(), day.getTempMax(),
                                day.getTempMin(), day.getPrecipitation(), day.getWindSpeed(),
                                day.getUvIndex(), aqi));
                    }
                    callback.onSuccess(new WeatherBundle(place, enriched, enrichedDays));
                } catch (Exception error) {
                    callback.onSuccess(new WeatherBundle(place, current, days));
                }
            }

            @Override
            public void onError(String message) {
                // The forecast alone is still useful.
                callback.onSuccess(new WeatherBundle(place, current, days));
            }
        });
    }

    private Map<String, double[]> averageDailyAqi(JSONObject hourly) {
        Map<String, double[]> totals = new HashMap<>();
        if (hourly == null) {
            return totals;
        }
        JSONArray times = hourly.optJSONArray("time");
        JSONArray values = hourly.optJSONArray("us_aqi");
        if (times == null || values == null) {
            return totals;
        }
        int count = Math.min(times.length(), values.length());
        for (int i = 0; i < count; i++) {
            String time = times.optString(i, "");
            if (time.length() < 10) {
                continue;
            }
            double value = values.optDouble(i, -1);
            if (value < 0) {
                continue; // API uses null for missing values.
            }
            String date = time.substring(0, 10);
            double[] accumulator = totals.get(date);
            if (accumulator == null) {
                accumulator = new double[]{0, 0};
                totals.put(date, accumulator);
            }
            accumulator[0] += value;
            accumulator[1] += 1;
        }
        return totals;
    }

    private CurrentConditions parseCurrent(JSONObject json) {
        if (json == null) {
            return new CurrentConditions(0, 0, 0, 0, 0, 1, 0);
        }
        return new CurrentConditions(
                json.optDouble("temperature_2m", 0),
                json.optDouble("apparent_temperature", 0),
                json.optDouble("relative_humidity_2m", 0),
                json.optDouble("wind_speed_10m", 0),
                json.optInt("weather_code", 0),
                json.optInt("is_day", 1),
                0
        );
    }

    private List<DayForecast> parseDays(JSONObject daily) {
        List<DayForecast> days = new ArrayList<>();
        if (daily == null) {
            return days;
        }
        JSONArray dates = daily.optJSONArray("time");
        JSONArray codes = daily.optJSONArray("weather_code");
        JSONArray max = daily.optJSONArray("temperature_2m_max");
        JSONArray min = daily.optJSONArray("temperature_2m_min");
        JSONArray rain = daily.optJSONArray("precipitation_sum");
        JSONArray wind = daily.optJSONArray("wind_speed_10m_max");
        JSONArray uv = daily.optJSONArray("uv_index_max");
        if (dates == null) {
            return days;
        }
        for (int i = 0; i < dates.length(); i++) {
            days.add(new DayForecast(
                    dates.optString(i, ""),
                    codes == null ? 0 : codes.optInt(i, 0),
                    max == null ? 0 : max.optDouble(i, 0),
                    min == null ? 0 : min.optDouble(i, 0),
                    rain == null ? 0 : rain.optDouble(i, 0),
                    wind == null ? 0 : wind.optDouble(i, 0),
                    uv == null ? 0 : uv.optDouble(i, 0),
                    0
            ));
        }
        return days;
    }

    private boolean isOnline() {
        ConnectivityManager manager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return true;
        }
        android.net.NetworkCapabilities capabilities = manager.getNetworkCapabilities(
                manager.getActiveNetwork());
        return capabilities != null && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
