package com.montassar.meteoscore.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.DayForecast;
import com.montassar.meteoscore.data.JournalEntry;
import com.montassar.meteoscore.data.Place;
import com.montassar.meteoscore.util.PreferencesManager;
import com.montassar.meteoscore.util.ScoreEngine;
import com.montassar.meteoscore.util.WeatherUtils;

/** Detail screen for one day, with activity comparison and journal actions. */
public class DayDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PLACE = "place";
    public static final String EXTRA_DAY = "day";
    public static final String EXTRA_ACTIVITY = "activity";

    private Place place;
    private DayForecast day;
    private ScoreEngine.Activity activity;
    private TextView scoreValue;
    private TextView scoreLabel;
    private ProgressBar scoreProgress;
    private TextView advice;
    private Button journalButton;
    private Button favoriteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_day_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        place = (Place) getIntent().getSerializableExtra(EXTRA_PLACE);
        day = (DayForecast) getIntent().getSerializableExtra(EXTRA_DAY);
        if (place == null || day == null) {
            finish();
            return;
        }
        int ordinal = getIntent().getIntExtra(EXTRA_ACTIVITY, 0);
        ScoreEngine.Activity[] values = ScoreEngine.Activity.values();
        activity = values[Math.max(0, Math.min(ordinal, values.length - 1))];

        scoreValue = findViewById(R.id.detail_score_value);
        scoreLabel = findViewById(R.id.detail_score_label);
        scoreProgress = findViewById(R.id.detail_score_progress);
        advice = findViewById(R.id.detail_advice);
        journalButton = findViewById(R.id.button_add_journal);
        favoriteButton = findViewById(R.id.button_add_favorite);

        ((TextView) findViewById(R.id.detail_title)).setText(
                WeatherUtils.formatDate(day.getDate()));
        ((TextView) findViewById(R.id.detail_subtitle)).setText(place.getDisplayName());
        ((TextView) findViewById(R.id.detail_icon)).setText(WeatherUtils.emoji(day.getWeatherCode()));
        ((TextView) findViewById(R.id.detail_condition)).setText(
                WeatherUtils.description(day.getWeatherCode()));
        setText(R.id.detail_temp_max, WeatherUtils.temperature(day.getTempMax()));
        setText(R.id.detail_temp_min, WeatherUtils.temperature(day.getTempMin()));
        setText(R.id.detail_rain, WeatherUtils.decimal(day.getPrecipitation()) + " mm");
        setText(R.id.detail_wind, WeatherUtils.decimal(day.getWindSpeed()) + " km/h");
        setText(R.id.detail_uv, WeatherUtils.decimal(day.getUvIndex()));
        setText(R.id.detail_aqi, WeatherUtils.decimal(day.getAirQualityIndex()));
        setText(R.id.detail_aqi_label, WeatherUtils.airQualityLabel(day.getAirQualityIndex()));

        findViewById(R.id.button_activity_running).setOnClickListener(v -> selectActivity(0));
        findViewById(R.id.button_activity_hiking).setOnClickListener(v -> selectActivity(1));
        findViewById(R.id.button_activity_picnic).setOnClickListener(v -> selectActivity(2));

        PreferencesManager prefs = new PreferencesManager(this);
        if (prefs.isFavorite(place)) {
            favoriteButton.setText(R.string.already_favorite);
            favoriteButton.setEnabled(false);
        }
        favoriteButton.setOnClickListener(v -> {
            prefs.addFavorite(place);
            favoriteButton.setText(R.string.already_favorite);
            favoriteButton.setEnabled(false);
            Toast.makeText(this, R.string.favorite_added, Toast.LENGTH_SHORT).show();
        });

        journalButton.setOnClickListener(v -> {
            int score = ScoreEngine.score(activity, day);
            prefs.addJournalEntry(new JournalEntry(day.getDate(), place.getDisplayName(),
                    activity.getLabel(), score));
            Toast.makeText(this, R.string.journal_added, Toast.LENGTH_SHORT).show();
            journalButton.setEnabled(false);
        });

        updateScore();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void selectActivity(int ordinal) {
        activity = ScoreEngine.Activity.values()[ordinal];
        updateScore();
    }

    private void updateScore() {
        int score = ScoreEngine.score(activity, day);
        scoreValue.setText(getString(R.string.score_value, score));
        scoreValue.setTextColor(WeatherUtils.scoreColor(this, score));
        scoreLabel.setText(ScoreEngine.label(score) + "  ·  " + activity.getLabel());
        scoreProgress.setProgress(score);
        advice.setText(ScoreEngine.advice(activity, day));
    }

    private void setText(int id, String value) {
        TextView view = findViewById(id);
        if (view != null) {
            view.setText(value);
        }
    }
}
