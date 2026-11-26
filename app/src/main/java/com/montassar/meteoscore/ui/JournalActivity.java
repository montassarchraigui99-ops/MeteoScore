package com.montassar.meteoscore.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.montassar.meteoscore.R;
import com.montassar.meteoscore.util.PreferencesManager;

/** Local journal of planned outings. */
public class JournalActivity extends AppCompatActivity {

    private JournalAdapter adapter;
    private TextView empty;
    private PreferencesManager preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        preferences = new PreferencesManager(this);
        empty = findViewById(R.id.journal_empty);
        RecyclerView recycler = findViewById(R.id.journal_recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JournalAdapter(position -> {
            preferences.removeJournalEntry(position);
            refresh();
        });
        recycler.setAdapter(adapter);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void refresh() {
        adapter.setEntries(preferences.getJournalEntries());
        empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
