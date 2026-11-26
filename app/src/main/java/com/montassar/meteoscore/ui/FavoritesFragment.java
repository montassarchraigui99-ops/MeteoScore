package com.montassar.meteoscore.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.montassar.meteoscore.MainActivity;
import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.Place;
import com.montassar.meteoscore.util.PreferencesManager;

/** Favorites tab: locally saved cities that can be opened or removed. */
public class FavoritesFragment extends Fragment {

    private View root;
    private FavoriteAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        root = view;

        RecyclerView recycler = view.findViewById(R.id.favorites_recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new FavoriteAdapter(new FavoriteAdapter.Listener() {
            @Override
            public void onPlaceClick(Place place) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).selectCity(place);
                }
            }

            @Override
            public void onRemoveClick(Place place) {
                new PreferencesManager(requireContext()).removeFavorite(place);
                Toast.makeText(requireContext(), R.string.favorite_removed, Toast.LENGTH_SHORT).show();
                refresh();
            }
        });
        recycler.setAdapter(adapter);

        Button add = view.findViewById(R.id.button_add_favorite);
        add.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openCitySearch();
            }
        });

        refresh();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        root = null;
        adapter = null;
    }

    /** Re-reads favorites from local storage (also called when the tab becomes visible). */
    public void refresh() {
        if (root == null || adapter == null) {
            return;
        }
        java.util.List<Place> favorites = new PreferencesManager(requireContext()).getFavorites();
        adapter.setPlaces(favorites);
        TextView empty = root.findViewById(R.id.favorites_empty);
        empty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
