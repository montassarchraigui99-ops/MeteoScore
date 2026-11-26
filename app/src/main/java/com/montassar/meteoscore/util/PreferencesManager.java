package com.montassar.meteoscore.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.montassar.meteoscore.data.JournalEntry;
import com.montassar.meteoscore.data.Place;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Local persistence for the selected city, favorites and the outing journal. */
public class PreferencesManager {

    private static final String PREFS_NAME = "meteoscore_preferences";
    private static final String KEY_PLACE = "selected_place";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_JOURNAL = "journal";

    private final SharedPreferences preferences;

    public PreferencesManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Paris is used as a sensible default so the app is useful on first launch. */
    public Place getSelectedPlace() {
        String raw = preferences.getString(KEY_PLACE, null);
        if (raw != null) {
            try {
                return Place.fromJson(new JSONObject(raw));
            } catch (JSONException ignored) {
                // Fall back to the default place.
            }
        }
        return new Place("Paris", "FR", "Île-de-France", "Europe/Paris", 48.8534, 2.3488);
    }

    public void setSelectedPlace(Place place) {
        preferences.edit().putString(KEY_PLACE, place.toJson().toString()).apply();
    }

    public List<Place> getFavorites() {
        List<Place> places = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(preferences.getString(KEY_FAVORITES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                places.add(Place.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
            // Return an empty list on corrupted data.
        }
        return places;
    }

    public boolean isFavorite(Place place) {
        for (Place favorite : getFavorites()) {
            if (favorite.equals(place)) {
                return true;
            }
        }
        return false;
    }

    public void addFavorite(Place place) {
        if (isFavorite(place)) {
            return;
        }
        JSONArray array = new JSONArray();
        for (Place favorite : getFavorites()) {
            array.put(favorite.toJson());
        }
        array.put(place.toJson());
        preferences.edit().putString(KEY_FAVORITES, array.toString()).apply();
    }

    public void removeFavorite(Place place) {
        JSONArray array = new JSONArray();
        for (Place favorite : getFavorites()) {
            if (!favorite.equals(place)) {
                array.put(favorite.toJson());
            }
        }
        preferences.edit().putString(KEY_FAVORITES, array.toString()).apply();
    }

    public List<JournalEntry> getJournalEntries() {
        List<JournalEntry> entries = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(preferences.getString(KEY_JOURNAL, "[]"));
            for (int i = 0; i < array.length(); i++) {
                entries.add(JournalEntry.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
            // Return an empty journal on corrupted data.
        }
        return entries;
    }

    public void addJournalEntry(JournalEntry entry) {
        JSONArray array = new JSONArray();
        List<JournalEntry> entries = getJournalEntries();
        // Keep the journal lightweight: only the 50 most recent entries are stored.
        for (int i = 0; i < Math.min(entries.size(), 49); i++) {
            array.put(entries.get(i).toJson());
        }
        array.put(entry.toJson());
        preferences.edit().putString(KEY_JOURNAL, array.toString()).apply();
    }

    public void removeJournalEntry(int position) {
        List<JournalEntry> entries = getJournalEntries();
        if (position < 0 || position >= entries.size()) {
            return;
        }
        entries.remove(position);
        JSONArray array = new JSONArray();
        for (JournalEntry entry : entries) {
            array.put(entry.toJson());
        }
        preferences.edit().putString(KEY_JOURNAL, array.toString()).apply();
    }
}
