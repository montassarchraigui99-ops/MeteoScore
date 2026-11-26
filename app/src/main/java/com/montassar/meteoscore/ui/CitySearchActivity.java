package com.montassar.meteoscore.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.montassar.meteoscore.MainActivity;
import com.montassar.meteoscore.R;
import com.montassar.meteoscore.data.ApiCallback;
import com.montassar.meteoscore.data.Place;
import com.montassar.meteoscore.data.WeatherRepository;

import java.util.List;

/** City search screen backed by the Open-Meteo geocoding API. */
public class CitySearchActivity extends AppCompatActivity {

    private EditText input;
    private ProgressBar progress;
    private TextView empty;
    private PlaceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_search);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        input = findViewById(R.id.city_input);
        progress = findViewById(R.id.search_progress);
        empty = findViewById(R.id.search_empty);

        RecyclerView recycler = findViewById(R.id.search_recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PlaceAdapter(this::returnPlace);
        recycler.setAdapter(adapter);

        findViewById(R.id.button_search).setOnClickListener(v ->
                search(input.getText().toString()));
        findViewById(R.id.quick_paris).setOnClickListener(v -> search("Paris"));
        findViewById(R.id.quick_tunis).setOnClickListener(v -> search("Tunis"));
        findViewById(R.id.quick_montreal).setOnClickListener(v -> search("Montréal"));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void search(String query) {
        if (query.trim().isEmpty()) {
            input.setError(getString(R.string.error_empty_city));
            return;
        }
        input.setError(null);
        progress.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);

        new WeatherRepository(this).searchPlaces(query, new ApiCallback<List<Place>>() {
            @Override
            public void onSuccess(List<Place> places) {
                progress.setVisibility(View.GONE);
                adapter.setPlaces(places);
                empty.setVisibility(places.isEmpty() ? View.VISIBLE : View.GONE);
                if (places.isEmpty()) {
                    empty.setText(R.string.no_city_found);
                }
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                adapter.setPlaces(java.util.Collections.emptyList());
                empty.setVisibility(View.VISIBLE);
                empty.setText(getString(R.string.error_weather, message));
                Toast.makeText(CitySearchActivity.this, R.string.error_search,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void returnPlace(Place place) {
        Intent result = new Intent();
        result.putExtra(MainActivity.EXTRA_PLACE, place);
        setResult(RESULT_OK, result);
        finish();
    }
}
