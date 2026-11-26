package com.montassar.meteoscore.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.Place;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for geocoding search results. */
public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    public interface Listener {
        void onPlaceClick(Place place);
    }

    private final Listener listener;
    private final List<Place> places = new ArrayList<>();

    public PlaceAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setPlaces(List<Place> newPlaces) {
        places.clear();
        places.addAll(newPlaces);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        Place place = places.get(position);
        holder.name.setText(place.getDisplayName());
        holder.region.setText(place.getCountry());
        holder.itemView.setOnClickListener(v -> listener.onPlaceClick(place));
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView region;

        PlaceViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.item_place_name);
            region = itemView.findViewById(R.id.item_place_region);
        }
    }
}
