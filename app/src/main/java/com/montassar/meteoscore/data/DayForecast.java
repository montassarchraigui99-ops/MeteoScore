package com.montassar.meteoscore.data;

import java.io.Serializable;

/** Daily forecast values used by the recommendation engine. */
public class DayForecast implements Serializable {

    private final String date;
    private final int weatherCode;
    private final double tempMax;
    private final double tempMin;
    private final double precipitation;
    private final double windSpeed;
    private final double uvIndex;
    private final double airQualityIndex;

    public DayForecast(String date, int weatherCode, double tempMax, double tempMin,
                       double precipitation, double windSpeed, double uvIndex,
                       double airQualityIndex) {
        this.date = date;
        this.weatherCode = weatherCode;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
        this.precipitation = precipitation;
        this.windSpeed = windSpeed;
        this.uvIndex = uvIndex;
        this.airQualityIndex = airQualityIndex;
    }

    public String getDate() {
        return date;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public double getTempMax() {
        return tempMax;
    }

    public double getTempMin() {
        return tempMin;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public double getUvIndex() {
        return uvIndex;
    }

    public double getAirQualityIndex() {
        return airQualityIndex;
    }
}
