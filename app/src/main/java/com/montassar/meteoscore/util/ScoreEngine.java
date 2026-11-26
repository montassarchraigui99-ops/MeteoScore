package com.montassar.meteoscore.util;

import com.montassar.meteoscore.data.DayForecast;

/** Converts weather and air-quality values into a simple 0-100 recommendation score. */
public final class ScoreEngine {

    public enum Activity {
        RUNNING("Course à pied"),
        HIKING("Randonnée"),
        PICNIC("Pique-nique");

        private final String label;

        Activity(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private ScoreEngine() {
    }

    /** Score for a given activity and day. Higher is better. */
    public static int score(Activity activity, DayForecast day) {
        double averageTemperature = (day.getTempMax() + day.getTempMin()) / 2.0;
        double penalty = 0;

        // Comfort temperature ranges differ from one activity to another.
        double minIdeal;
        double maxIdeal;
        switch (activity) {
            case RUNNING:
                minIdeal = 8;
                maxIdeal = 21;
                break;
            case HIKING:
                minIdeal = 13;
                maxIdeal = 26;
                break;
            default:
                minIdeal = 18;
                maxIdeal = 29;
                break;
        }
        penalty += distanceFromRange(averageTemperature, minIdeal, maxIdeal) * 3.5;

        // Rain is especially bad for a picnic.
        double rainFactor = activity == Activity.PICNIC ? 14 : 8;
        penalty += Math.min(activity == Activity.PICNIC ? 55 : 45,
                day.getPrecipitation() * rainFactor);

        // Wind above 20 km/h becomes uncomfortable.
        penalty += Math.min(30, Math.max(0, day.getWindSpeed() - 20) * 1.5);

        // Strong UV is uncomfortable for long outdoor stays.
        penalty += Math.min(20, Math.max(0, day.getUvIndex() - 6) * 4);

        // US AQI: above 50 the air becomes a real concern for outdoor exercise.
        penalty += Math.min(40, Math.max(0, day.getAirQualityIndex() - 50) * 0.55);

        return clamp(100 - penalty);
    }

    /** Index of the best day for an activity, -1 when the list is empty. */
    public static int bestDayIndex(java.util.List<DayForecast> days, Activity activity) {
        int best = -1;
        int bestScore = -1;
        for (int i = 0; i < days.size(); i++) {
            int score = score(activity, days.get(i));
            if (score > bestScore) {
                best = i;
                bestScore = score;
            }
        }
        return best;
    }

    public static String label(int score) {
        if (score >= 75) {
            return "Excellent";
        }
        if (score >= 50) {
            return "Correct";
        }
        return "Déconseillé";
    }

    /** Human-readable explanation of the dominant factor for a score. */
    public static String advice(Activity activity, DayForecast day) {
        if (day.getPrecipitation() >= 5) {
            return "Précipitations importantes : privilégiez une activité en intérieur.";
        }
        if (day.getAirQualityIndex() > 100) {
            return "Qualité de l'air dégradée : évitez l'effort prolongé en extérieur.";
        }
        if (day.getWindSpeed() > 35) {
            return "Vent fort : protégez-vous et choisissez un lieu abrité.";
        }
        if (day.getUvIndex() >= 8) {
            return "UV élevés : crème solaire, chapeau et hydratation indispensables.";
        }
        if (score(activity, day) >= 75) {
            return "Conditions idéales : profitez de votre sortie !";
        }
        if (score(activity, day) >= 50) {
            return "Conditions acceptables : quelques ajustements peuvent aider.";
        }
        return "Conditions peu favorables : reportez la sortie si possible.";
    }

    private static double distanceFromRange(double value, double min, double max) {
        if (value < min) {
            return min - value;
        }
        if (value > max) {
            return value - max;
        }
        return 0;
    }

    private static int clamp(double value) {
        if (value < 0) {
            return 0;
        }
        if (value > 100) {
            return 100;
        }
        return (int) Math.round(value);
    }
}
