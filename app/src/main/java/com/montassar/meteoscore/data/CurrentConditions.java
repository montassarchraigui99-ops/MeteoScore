package com.montassar.meteoscore.data;

import java.io.Serializable;

/** Weather conditions at the time of the request. */
public class CurrentConditions implements Serializable {

    private final double temperature;
    private final double apparentTemperature;
    private final double humidity;
    private final double windSpeed;
    private final int weatherCode;
    private final int isDay;
    private final double airQualityIndex;

    public CurrentConditions(double temperature, double apparentTemperature, double humidity,
                             double windSpeed, int weatherCode, int isDay, double airQualityIndex) {
        this.temperature = temperature;
        this.apparentTemperature = apparentTemperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.weatherCode = weatherCode;
        this.isDay = isDay;
        this.airQualityIndex = airQualityIndex;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getApparentTemperature() {
        return apparentTemperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public int getIsDay() {
        return isDay;
    }

    public double getAirQualityIndex() {
        return airQualityIndex;
    }
}
