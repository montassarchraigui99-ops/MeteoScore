package com.montassar.meteoscore.data;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

/** One planned outing saved in the local journal. */
public class JournalEntry implements Serializable {

    private final String date;
    private final String place;
    private final String activity;
    private final int score;

    public JournalEntry(String date, String place, String activity, int score) {
        this.date = date;
        this.place = place;
        this.activity = activity;
        this.score = score;
    }

    public String getDate() {
        return date;
    }

    public String getPlace() {
        return place;
    }

    public String getActivity() {
        return activity;
    }

    public int getScore() {
        return score;
    }

    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        try {
            json.put("date", date);
            json.put("place", place);
            json.put("activity", activity);
            json.put("score", score);
        } catch (JSONException ignored) {
            // Cannot fail for these values.
        }
        return json;
    }

    public static JournalEntry fromJson(JSONObject json) {
        return new JournalEntry(
                json.optString("date", ""),
                json.optString("place", ""),
                json.optString("activity", ""),
                json.optInt("score", 0)
        );
    }
}
