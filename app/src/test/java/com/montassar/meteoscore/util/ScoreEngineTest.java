package com.montassar.meteoscore.util;

import com.montassar.meteoscore.data.DayForecast;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Unit tests for the recommendation algorithm (no device required). */
public class ScoreEngineTest {

    private DayForecast day(double max, double min, double rain, double wind,
                            double uv, double aqi) {
        return new DayForecast("2026-11-26", 1, max, min, rain, wind, uv, aqi);
    }

    @Test
    public void idealConditionsGiveExcellentScore() {
        DayForecast perfect = day(25, 15, 0, 5, 3, 20);
        assertEquals(100, ScoreEngine.score(ScoreEngine.Activity.RUNNING, perfect));
        assertEquals(100, ScoreEngine.score(ScoreEngine.Activity.PICNIC, perfect));
    }

    @Test
    public void rainReducesScoreAndHurtsPicnicMoreThanRunning() {
        DayForecast dry = day(25, 15, 0, 5, 3, 20);
        DayForecast wet = day(25, 15, 10, 5, 3, 20);

        int runningDry = ScoreEngine.score(ScoreEngine.Activity.RUNNING, dry);
        int runningWet = ScoreEngine.score(ScoreEngine.Activity.RUNNING, wet);
        int picnicWet = ScoreEngine.score(ScoreEngine.Activity.PICNIC, wet);

        assertTrue(runningWet < runningDry);
        assertTrue(picnicWet < runningWet);
    }

    @Test
    public void pollutedAirReducesScore() {
        DayForecast clean = day(25, 15, 0, 5, 3, 20);
        DayForecast polluted = day(25, 15, 0, 5, 3, 200);

        assertTrue(ScoreEngine.score(ScoreEngine.Activity.HIKING, polluted)
                < ScoreEngine.score(ScoreEngine.Activity.HIKING, clean));
    }

    @Test
    public void scoreAlwaysStaysBetweenZeroAndHundred() {
        DayForecast extreme = day(-10, -20, 100, 100, 12, 300);
        int score = ScoreEngine.score(ScoreEngine.Activity.RUNNING, extreme);
        assertEquals(0, score);

        DayForecast perfect = day(25, 15, 0, 5, 3, 20);
        assertTrue(ScoreEngine.score(ScoreEngine.Activity.HIKING, perfect) <= 100);
    }

    @Test
    public void bestDayIndexSelectsTheHighestScore() {
        DayForecast good = day(25, 15, 0, 5, 3, 20);
        DayForecast bad = day(5, 0, 20, 40, 10, 180);
        assertEquals(0, ScoreEngine.bestDayIndex(Arrays.asList(good, bad),
                ScoreEngine.Activity.HIKING));
        assertEquals(1, ScoreEngine.bestDayIndex(Arrays.asList(bad, good),
                ScoreEngine.Activity.HIKING));
    }
}
