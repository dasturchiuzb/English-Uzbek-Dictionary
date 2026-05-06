package com.example.english_uzbek_dictionary;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.english_uzbek_dictionary.adapter.WordAdapter;
import com.example.english_uzbek_dictionary.model.Word;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class FavoriteActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    LinearLayout emptyLayout;

    ArrayList<Word> list;
    WordAdapter adapter;
    SharedPreferences sharedPreferences;
    private ArrayList<Word> deletedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sharedPreferences = getSharedPreferences("settings", MODE_PRIVATE);
        // 🔥 QO‘SHISH KERAK (LANGUAGE)
        String lang = sharedPreferences.getString("lang", "uz");
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.favorite));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationContentDescription(getString(R.string.close));
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        emptyLayout = findViewById(R.id.emptyLayout);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();

        loadFavorites();

        adapter = new WordAdapter(this, list, true);
        recyclerView.setAdapter(adapter);

        updateEmptyState();
    }

    // 🔥 MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.favorite_delete, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_delete_all) {
            if (list == null || list.isEmpty()) {
                showEmptyAlert();
            } else {
                showDeleteConfirmation();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    private void showEmptyAlert() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.favorite))
                .setMessage(getString(R.string.Emptyfavorite))
                .setPositiveButton(getString(R.string.close), (d, w) -> d.dismiss())
                .create();

        dialog.setCanceledOnTouchOutside(false);

        dialog.show();

        // Rangni sozlash
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
    }

    // 🔥 EMPTY CHECK
    private void updateEmptyState() {
        if (list.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // 🔥 LOAD DATA
    private void loadFavorites() {
        SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
        String json = prefs.getString("data", "[]");

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                list.add(new Word(
                        "",
                        obj.getString("title"),
                        obj.getString("subtitle"),
                        obj.getString("type"),
                        ""
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔥 DELETE CONFIRM
    private void showDeleteConfirmation() {

        if (list == null || list.isEmpty()) return;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.Confirmation))
                .setMessage(getString(R.string.alldeletefav))
                .setPositiveButton(getString(R.string.del), (d, w) -> clearFavorites())
                .setNegativeButton(getString(R.string.close), null)
                .create();

        dialog.setCanceledOnTouchOutside(false);

        dialog.show();

        // 🎨 ranglar
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(android.R.color.holo_red_dark));

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
    }

    // 🔥 CLEAR
    private void clearFavorites() {

        // 🔥 backup (qaytarish uchun)
        deletedList.clear();
        deletedList.addAll(list);

        // 🔥 vaqtincha o‘chirish (UI dan)
        list.clear();
        adapter.notifyDataSetChanged();
        updateEmptyState();

        // 🔥 Snackbar
        com.google.android.material.snackbar.Snackbar.make(
                recyclerView,
                getString(R.string.alldeletefav),
                com.google.android.material.snackbar.Snackbar.LENGTH_LONG
        ).setAction(getString(R.string.recovery), v -> {

            // 🔁 qaytarish
            list.clear();
            list.addAll(deletedList);
            adapter.notifyDataSetChanged();
            updateEmptyState();

        }).show();

        // 🔥 final o‘chirish (SharedPreferences)
        recyclerView.postDelayed(() -> {
            if (list.isEmpty()) {
                SharedPreferences prefs = getSharedPreferences("favorites", MODE_PRIVATE);
                prefs.edit().remove("data").apply();
            }
        }, 3000); // 3 sekund kutadi
    }
}