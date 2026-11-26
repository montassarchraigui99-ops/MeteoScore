package com.montassar.meteoscore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.WeatherBundle;
import com.montassar.meteoscore.util.ScoreEngine;

/** Seven-day forecast tab with a highlighted best day. */
public class ForecastFragment extends Fragment {

    private View root;
    private DayAdapter adapter;
    private boolean viewReady;
    private WeatherBundle pendingBundle;
    private String pendingError;
    private boolean pendingLoading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_forecast, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;
        viewReady = true;

        RecyclerView recycler = view.findViewById(R.id.forecast_recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DayAdapter(dayIndex -> {
            if (pendingBundle == null) {
                return;
            }
            ScoreEngine.Activity best = bestActivity(pendingBundle, dayIndex);
            Intent intent = new Intent(requireContext(), DayDetailActivity.class);
            intent.putExtra(DayDetailActivity.EXTRA_PLACE, pendingBundle.getPlace());
            intent.putExtra(DayDetailActivity.EXTRA_DAY,
                    pendingBundle.getDays().get(dayIndex));
            intent.putExtra(DayDetailActivity.EXTRA_ACTIVITY, best.ordinal());
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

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
        adapter = null;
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
        root.findViewById(R.id.forecast_progress).setVisibility(View.VISIBLE);
        root.findViewById(R.id.forecast_error).setVisibility(View.GONE);
        root.findViewById(R.id.forecast_recycler).setVisibility(View.GONE);
    }

    private void showErrorContent(String message) {
        if (root == null) {
            return;
        }
        root.findViewById(R.id.forecast_progress).setVisibility(View.GONE);
        TextView error = root.findViewById(R.id.forecast_error);
        error.setVisibility(View.VISIBLE);
        error.setText(getString(R.string.error_weather, message));
        root.findViewById(R.id.forecast_recycler).setVisibility(View.GONE);
    }

    private void renderContent(WeatherBundle bundle) {
        if (root == null || adapter == null || bundle == null || bundle.getDays() == null
                || bundle.getDays().isEmpty()) {
            showErrorContent(getString(R.string.error_no_data));
            return;
        }
        root.findViewById(R.id.forecast_progress).setVisibility(View.GONE);
        root.findViewById(R.id.forecast_error).setVisibility(View.GONE);
        root.findViewById(R.id.forecast_recycler).setVisibility(View.VISIBLE);

        int bestDay = -1;
        int bestScore = -1;
        for (int i = 0; i < bundle.getDays().size(); i++) {
            int score = scoreForBestActivity(bundle, i);
            if (score > bestScore) {
                bestScore = score;
                bestDay = i;
            }
        }
        adapter.setDays(bundle.getDays(), bestDay);
    }

    private int scoreForBestActivity(WeatherBundle bundle, int dayIndex) {
        return score(bundle, dayIndex, bestActivity(bundle, dayIndex));
    }

    private ScoreEngine.Activity bestActivity(WeatherBundle bundle, int dayIndex) {
        ScoreEngine.Activity best = ScoreEngine.Activity.RUNNING;
        int bestScore = -1;
        for (ScoreEngine.Activity activity : ScoreEngine.Activity.values()) {
            int score = score(bundle, dayIndex, activity);
            if (score > bestScore) {
                bestScore = score;
                best = activity;
            }
        }
        return best;
    }

    private int score(WeatherBundle bundle, int dayIndex, ScoreEngine.Activity activity) {
        return ScoreEngine.score(activity, bundle.getDays().get(dayIndex));
    }
}
