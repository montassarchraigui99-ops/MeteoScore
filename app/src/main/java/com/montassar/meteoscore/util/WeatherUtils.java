package com.montassar.meteoscore.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.montassar.meteoscore.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formatting helpers: WMO weather codes, dates and air-quality labels. */
public final class WeatherUtils {

    private WeatherUtils() {
    }

    public static String description(int code) {
        if (code == 0) {
            return "Ciel dégagé";
        }
        if (code == 1 || code == 2) {
            return "Peu nuageux";
        }
        if (code == 3) {
            return "Couvert";
        }
        if (code == 45 || code == 48) {
            return "Brouillard";
        }
        if (code >= 51 && code <= 57) {
            return "Bruine";
        }
        if (code >= 61 && code <= 67) {
            return "Pluie";
        }
        if (code >= 71 && code <= 77) {
            return "Neige";
        }
        if (code >= 80 && code <= 82) {
            return "Averses";
        }
        if (code >= 95) {
            return "Orage";
        }
        return "Conditions variables";
    }

    public static String emoji(int code) {
        if (code == 0 || code == 1) {
            return "☀️";
        }
        if (code == 2 || code == 3) {
            return "⛅";
        }
        if (code == 45 || code == 48) {
            return "🌫️";
        }
        if (code >= 51 && code <= 57) {
            return "🌦️";
        }
        if (code >= 61 && code <= 67) {
            return "🌧️";
        }
        if (code >= 71 && code <= 77) {
            return "❄️";
        }
        if (code >= 80 && code <= 82) {
            return "🌦️";
        }
        if (code >= 95) {
            return "⛈️";
        }
        return "🌤️";
    }

    /** Converts an ISO date (yyyy-MM-dd) to a short French label. */
    public static String formatDate(String isoDate) {
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH);
        SimpleDateFormat formatter = new SimpleDateFormat("EEE d MMM", Locale.FRENCH);
        try {
            Date date = parser.parse(isoDate);
            if (date != null) {
                String formatted = formatter.format(date);
                return formatted.substring(0, 1).toUpperCase(Locale.FRENCH) + formatted.substring(1);
            }
        } catch (ParseException ignored) {
            // Fall back to the raw ISO date.
        }
        return isoDate;
    }

    public static String airQualityLabel(double aqi) {
        if (aqi <= 50) {
            return "Air bon";
        }
        if (aqi <= 100) {
            return "Air modéré";
        }
        if (aqi <= 150) {
            return "Air mauvais pour les sensibles";
        }
        return "Air pollué";
    }

    public static String temperature(double value) {
        return String.format(Locale.FRENCH, "%.0f°", value);
    }

    public static String decimal(double value) {
        return String.format(Locale.FRENCH, "%.1f", value);
    }

    public static int scoreColor(Context context, int score) {
        int colorRes = score >= 75 ? R.color.good : score >= 50 ? R.color.average : R.color.bad;
        return ContextCompat.getColor(context, colorRes);
    }
}
