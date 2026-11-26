package com.montassar.meteoscore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.JournalEntry;
import com.montassar.meteoscore.util.WeatherUtils;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the local outing journal. */
public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.JournalViewHolder> {

    public interface Listener {
        void onDeleteClick(int position);
    }

    private final Listener listener;
    private final List<JournalEntry> entries = new ArrayList<>();

    public JournalAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setEntries(List<JournalEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JournalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_journal, parent, false);
        return new JournalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JournalViewHolder holder, int position) {
        JournalEntry entry = entries.get(position);
        holder.date.setText(WeatherUtils.formatDate(entry.getDate()));
        holder.details.setText(entry.getActivity() + "  ·  " + entry.getPlace());
        holder.score.setText(String.valueOf(entry.getScore()));
        holder.score.setTextColor(WeatherUtils.scoreColor(holder.itemView.getContext(),
                entry.getScore()));
        holder.delete.setOnClickListener(v -> listener.onDeleteClick(holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class JournalViewHolder extends RecyclerView.ViewHolder {
        final TextView date;
        final TextView details;
        final TextView score;
        final ImageButton delete;

        JournalViewHolder(View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.item_journal_date);
            details = itemView.findViewById(R.id.item_journal_details);
            score = itemView.findViewById(R.id.item_journal_score);
            delete = itemView.findViewById(R.id.button_delete_journal);
        }
    }
}
