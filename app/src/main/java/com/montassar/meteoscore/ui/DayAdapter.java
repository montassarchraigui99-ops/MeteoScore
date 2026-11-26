package com.montassar.meteoscore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.DayForecast;
import com.montassar.meteoscore.util.ScoreEngine;
import com.montassar.meteoscore.util.WeatherUtils;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the 7-day forecast. */
public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {

    public interface Listener {
        void onDayClick(int position);
    }

    private final Listener listener;
    private final List<DayForecast> days = new ArrayList<>();
    private int bestDay = -1;

    public DayAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setDays(List<DayForecast> newDays, int newBestDay) {
        days.clear();
        days.addAll(newDays);
        bestDay = newBestDay;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        DayForecast day = days.get(position);
        ScoreEngine.Activity bestActivity = ScoreEngine.Activity.RUNNING;
        int bestScore = -1;
        for (ScoreEngine.Activity activity : ScoreEngine.Activity.values()) {
            int score = ScoreEngine.score(activity, day);
            if (score > bestScore) {
                bestScore = score;
                bestActivity = activity;
            }
        }

        holder.date.setText(WeatherUtils.formatDate(day.getDate()));
        holder.icon.setText(WeatherUtils.emoji(day.getWeatherCode()));
        holder.temperatures.setText(WeatherUtils.temperature(day.getTempMax())
                + " / " + WeatherUtils.temperature(day.getTempMin()));
        holder.precipitation.setText(String.format(
                holder.itemView.getResources().getConfiguration().locale,
                "%s mm  ·  vent %s km/h", WeatherUtils.decimal(day.getPrecipitation()),
                WeatherUtils.decimal(day.getWindSpeed())));
        holder.activity.setText(bestActivity.getLabel());
        holder.score.setText(String.valueOf(bestScore));
        holder.score.setTextColor(WeatherUtils.scoreColor(holder.itemView.getContext(), bestScore));
        holder.best.setVisibility(position == bestDay ? View.VISIBLE : View.GONE);
        holder.card.setBackgroundResource(position == bestDay
                ? R.drawable.bg_best_day : R.drawable.bg_normal_day);
        holder.itemView.setOnClickListener(v -> listener.onDayClick(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        final View card;
        final TextView date;
        final TextView icon;
        final TextView temperatures;
        final TextView precipitation;
        final TextView activity;
        final TextView score;
        final TextView best;

        DayViewHolder(View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.item_day_card);
            date = itemView.findViewById(R.id.text_day_date);
            icon = itemView.findViewById(R.id.text_day_icon);
            temperatures = itemView.findViewById(R.id.text_day_temps);
            precipitation = itemView.findViewById(R.id.text_day_details);
            activity = itemView.findViewById(R.id.text_day_activity);
            score = itemView.findViewById(R.id.text_day_score);
            best = itemView.findViewById(R.id.text_day_best);
        }
    }
}
