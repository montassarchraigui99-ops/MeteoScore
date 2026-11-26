package com.montassar.meteoscore.data;

import java.io.Serializable;
import java.util.List;

/** All weather data needed by the UI for one place. */
public class WeatherBundle implements Serializable {

    private final Place place;
    private final CurrentConditions current;
    private final List<DayForecast> days;

    public WeatherBundle(Place place, CurrentConditions current, List<DayForecast> days) {
        this.place = place;
        this.current = current;
        this.days = days;
    }

    public Place getPlace() {
        return place;
    }

    public CurrentConditions getCurrent() {
        return current;
    }

    public List<DayForecast> getDays() {
        return days;
    }
}
