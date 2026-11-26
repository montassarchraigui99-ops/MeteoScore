package com.montassar.meteoscore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.montassar.meteoscore.MainActivity;
import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.CurrentConditions;
import com.montassar.meteoscore.data.DayForecast;
import com.montassar.meteoscore.data.WeatherBundle;
import com.montassar.meteoscore.util.ScoreEngine;
import com.montassar.meteoscore.util.WeatherUtils;

/** Today tab: current conditions and a recommendation for each activity. */
public class TodayFragment extends Fragment {

    private View root;
    private boolean viewReady;
    private WeatherBundle pendingBundle;
    private String pendingError;
    private boolean pendingLoading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_today, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;
        viewReady = true;

        Button changeCity = view.findViewById(R.id.button_change_city);
        changeCity.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openCitySearch();
            }
        });

        if (pendingBundle != null) {
            renderContent(pendingBundle);
        } else if (pendingError != null) {
            showErrorContent(pendingError);
        } else if (pendingLoading) {
            showLoadingContent();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        root = null;
        viewReady = false;
    }

    public void showLoading() {
        pendingBundle = null;
        pendingError = null;
        pendingLoading = true;
        if (viewReady) {
            showLoadingContent();
        }
    }

    public void showError(String message) {
        pendingBundle = null;
        pendingError = message;
        pendingLoading = false;
        if (viewReady) {
            showErrorContent(message);
        }
    }

    public void render(WeatherBundle bundle) {
        pendingBundle = bundle;
        pendingError = null;
        pendingLoading = false;
        if (viewReady) {
            renderContent(bundle);
        }
    }

    private void showLoadingContent() {
        if (root == null) {
            return;
        }
        findViewById(root, R.id.today_progress).setVisibility(View.VISIBLE);
        findViewById(root, R.id.today_error).setVisibility(View.GONE);
        findViewById(root, R.id.today_content).setVisibility(View.GONE);
    }

    private void showErrorContent(String message) {
        if (root == null) {
            return;
        }
        findViewById(root, R.id.today_progress).setVisibility(View.GONE);
        TextView error = findViewById(root, R.id.today_error);
        error.setVisibility(View.VISIBLE);
        error.setText(getString(R.string.error_weather, message));
        findViewById(root, R.id.today_content).setVisibility(View.GONE);
    }

    private void renderContent(WeatherBundle bundle) {
        if (root == null || bundle == null || bundle.getCurrent() == null
                || bundle.getDays() == null || bundle.getDays().isEmpty()) {
            showErrorContent(getString(R.string.error_no_data));
            return;
        }

        findViewById(root, R.id.today_progress).setVisibility(View.GONE);
        findViewById(root, R.id.today_error).setVisibility(View.GONE);
        findViewById(root, R.id.today_content).setVisibility(View.VISIBLE);

        CurrentConditions current = bundle.getCurrent();
        DayForecast today = bundle.getDays().get(0);

        setText(R.id.text_city, bundle.getPlace().getDisplayName());
        setText(R.id.text_temperature, WeatherUtils.temperature(current.getTemperature()));
        setText(R.id.text_condition, WeatherUtils.description(current.getWeatherCode())
                + "  ·  ressenti " + WeatherUtils.temperature(current.getApparentTemperature()));
        setText(R.id.text_weather_icon, WeatherUtils.emoji(current.getWeatherCode()));
        setText(R.id.text_aqi, WeatherUtils.airQualityLabel(current.getAirQualityIndex()));
        setText(R.id.text_humidity, getString(R.string.humidity_value,
                Math.round(current.getHumidity())));
        setText(R.id.text_wind, getString(R.string.wind_value,
                Math.round(current.getWindSpeed())));

        int bestIndex = 0;
        int bestScore = -1;
        for (int i = 0; i < bundle.getDays().size(); i++) {
            int dayScore = Math.max(
                    ScoreEngine.score(ScoreEngine.Activity.RUNNING, bundle.getDays().get(i)),
                    Math.max(
                            ScoreEngine.score(ScoreEngine.Activity.HIKING, bundle.getDays().get(i)),
                            ScoreEngine.score(ScoreEngine.Activity.PICNIC, bundle.getDays().get(i))));
            if (dayScore > bestScore) {
                bestScore = dayScore;
                bestIndex = i;
            }
        }
        setText(R.id.text_best_day, getString(R.string.best_day,
                WeatherUtils.formatDate(bundle.getDays().get(bestIndex).getDate())));

        LinearLayout container = findViewById(root, R.id.activities_container);
        container.removeAllViews();
        for (ScoreEngine.Activity activity : ScoreEngine.Activity.values()) {
            int score = ScoreEngine.score(activity, today);
            View item = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_activity_score, container, false);
            TextView label = item.findViewById(R.id.item_activity_name);
            TextView scoreLabel = item.findViewById(R.id.item_activity_score_label);
            TextView value = item.findViewById(R.id.item_activity_score_value);
            ProgressBar progress = item.findViewById(R.id.item_activity_progress);
            View badge = item.findViewById(R.id.item_activity_badge);

            label.setText(activity.getLabel());
            value.setText(getString(R.string.score_value, score));
            scoreLabel.setText(ScoreEngine.label(score));
            scoreLabel.setTextColor(WeatherUtils.scoreColor(requireContext(), score));
            badge.setBackgroundColor(WeatherUtils.scoreColor(requireContext(), score));
            progress.setProgress(score);

            final int activityOrdinal = activity.ordinal();
            item.setOnClickListener(v -> openDayDetail(bundle, 0, activityOrdinal));
            container.addView(item);
        }
    }

    private void openDayDetail(WeatherBundle bundle, int dayIndex, int activityOrdinal) {
        Intent intent = new Intent(requireContext(), DayDetailActivity.class);
        intent.putExtra(DayDetailActivity.EXTRA_PLACE, bundle.getPlace());
        intent.putExtra(DayDetailActivity.EXTRA_DAY, bundle.getDays().get(dayIndex));
        intent.putExtra(DayDetailActivity.EXTRA_ACTIVITY, activityOrdinal);
        startActivity(intent);
    }

    private void setText(int id, String value) {
        TextView view = findViewById(root, id);
        if (view != null) {
            view.setText(value);
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends View> T findViewById(View view, int id) {
        return (T) view.findViewById(id);
    }
}
