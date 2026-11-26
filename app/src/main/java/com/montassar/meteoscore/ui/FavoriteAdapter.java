package com.montassar.meteoscore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.Place;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for favorite cities. */
public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {

    public interface Listener {
        void onPlaceClick(Place place);

        void onRemoveClick(Place place);
    }

    private final Listener listener;
    private final List<Place> places = new ArrayList<>();

    public FavoriteAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setPlaces(List<Place> newPlaces) {
        places.clear();
        places.addAll(newPlaces);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Place place = places.get(position);
        holder.name.setText(place.getDisplayName());
        holder.country.setText(place.getCountry());
        holder.itemView.setOnClickListener(v -> listener.onPlaceClick(place));
        holder.remove.setOnClickListener(v -> listener.onRemoveClick(place));
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView country;
        final ImageButton remove;

        FavoriteViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.item_favorite_name);
            country = itemView.findViewById(R.id.item_favorite_country);
            remove = itemView.findViewById(R.id.button_remove_favorite);
        }
    }
}
