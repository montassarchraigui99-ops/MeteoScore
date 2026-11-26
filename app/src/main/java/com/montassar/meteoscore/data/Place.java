package com.montassar.meteoscore.data;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.Locale;

/** A city returned by the Open-Meteo geocoding API. */
public class Place implements Serializable {

    private final String name;
    private final String country;
    private final String admin1;
    private final String timezone;
    private final double latitude;
    private final double longitude;

    public Place(String name, String country, String admin1, String timezone,
                 double latitude, double longitude) {
        this.name = name;
        this.country = country == null ? "" : country;
        this.admin1 = admin1 == null ? "" : admin1;
        this.timezone = timezone == null ? "" : timezone;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getAdmin1() {
        return admin1;
    }

    public String getTimezone() {
        return timezone;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    /** Short label used in lists and in the toolbar. */
    public String getDisplayName() {
        if (!admin1.isEmpty() && !admin1.equalsIgnoreCase(name)) {
            return String.format(Locale.FRENCH, "%s, %s", name, admin1);
        }
        return name;
    }

    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        try {
            json.put("name", name);
            json.put("country", country);
            json.put("admin1", admin1);
            json.put("timezone", timezone);
            json.put("latitude", latitude);
            json.put("longitude", longitude);
        } catch (JSONException ignored) {
            // JSONObject.put with primitive values cannot fail here.
        }
        return json;
    }

    public static Place fromJson(JSONObject json) {
        return new Place(
                json.optString("name", ""),
                json.optString("country", ""),
                json.optString("admin1", ""),
                json.optString("timezone", ""),
                json.optDouble("latitude", 0),
                json.optDouble("longitude", 0)
        );
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Place)) {
            return false;
        }
        Place p = (Place) other;
        return Math.abs(p.latitude - latitude) < 0.001
                && Math.abs(p.longitude - longitude) < 0.001;
    }

    @Override
    public int hashCode() {
        return name.hashCode() + Double.hashCode(latitude) + Double.hashCode(longitude);
    }
}
