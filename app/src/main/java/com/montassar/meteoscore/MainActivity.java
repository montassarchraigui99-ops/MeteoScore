package com.montassar.meteoscore;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.montassar.meteoscore.data.ApiCallback;
import com.montassar.meteoscore.data.Place;
import com.montassar.meteoscore.data.WeatherBundle;
import com.montassar.meteoscore.data.WeatherRepository;
import com.montassar.meteoscore.ui.CitySearchActivity;
import com.montassar.meteoscore.ui.FavoritesFragment;
import com.montassar.meteoscore.ui.ForecastFragment;
import com.montassar.meteoscore.ui.JournalActivity;
import com.montassar.meteoscore.ui.TodayFragment;
import com.montassar.meteoscore.util.PreferencesManager;

import java.util.Arrays;

/** Hosts the three main tabs and coordinates weather loading for them. */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_PLACE = "place";

    private TodayFragment todayFragment;
    private ForecastFragment forecastFragment;
    private FavoritesFragment favoritesFragment;
    private MaterialToolbar toolbar;
    private ActivityResultLauncher<Intent> citySearchLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        citySearchLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Place place = (Place) result.getData().getSerializableExtra(EXTRA_PLACE);
                        if (place != null) {
                            selectCity(place);
                        }
                    }
                });

        todayFragment = new TodayFragment();
        forecastFragment = new ForecastFragment();
        favoritesFragment = new FavoritesFragment();
        getSupportFragmentManager().beginTransaction()
                .add(R.id.fragment_container, todayFragment, "today")
                .add(R.id.fragment_container, forecastFragment, "forecast")
                .add(R.id.fragment_container, favoritesFragment, "favorites")
                .hide(forecastFragment)
                .hide(favoritesFragment)
                .commit();

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_today) {
                showFragment(todayFragment);
            } else if (id == R.id.nav_forecast) {
                showFragment(forecastFragment);
            } else if (id == R.id.nav_favorites) {
                favoritesFragment.refresh();
                showFragment(favoritesFragment);
            }
            return true;
        });

        loadWeather();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            openCitySearch();
            return true;
        }
        if (id == R.id.action_journal) {
            startActivity(new Intent(this, JournalActivity.class));
            return true;
        }
        if (id == R.id.action_refresh) {
            loadWeather();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFragment(Fragment target) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        for (Fragment fragment : Arrays.asList(todayFragment, forecastFragment, favoritesFragment)) {
            if (fragment == target) {
                transaction.show(fragment);
            } else {
                transaction.hide(fragment);
            }
        }
        transaction.commit();
    }

    /** Loads weather for the selected city and updates both weather tabs. */
    public void loadWeather() {
        Place place = new PreferencesManager(this).getSelectedPlace();
        if (toolbar != null) {
            toolbar.setTitle(getString(R.string.app_name));
            toolbar.setSubtitle(place.getDisplayName());
        }
        todayFragment.showLoading();
        forecastFragment.showLoading();

        new WeatherRepository(this).loadWeather(place, new ApiCallback<WeatherBundle>() {
            @Override
            public void onSuccess(WeatherBundle bundle) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                todayFragment.render(bundle);
                forecastFragment.render(bundle);
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                todayFragment.showError(message);
                forecastFragment.showError(message);
            }
        });
    }

    public void openCitySearch() {
        citySearchLauncher.launch(new Intent(this, CitySearchActivity.class));
    }

    public void selectCity(Place place) {
        new PreferencesManager(this).setSelectedPlace(place);
        loadWeather();
    }

    public PreferencesManager getPreferencesManager() {
        return new PreferencesManager(this);
    }
}
