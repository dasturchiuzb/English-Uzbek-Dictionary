package com.example.english_uzbek_dictionary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.english_uzbek_dictionary.adapter.WordAdapter;
import com.example.english_uzbek_dictionary.model.Word;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class SearchActivity extends AppCompatActivity {

    EditText editText;
    ImageView imageView;
    RecyclerView recyclerView;
    WordAdapter adapter;
    ArrayList<Word> list;
    SharedPreferences sharedPreferences;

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
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationContentDescription(R.string.navigation_up);
        toolbar.setNavigationOnClickListener(v -> finish());

        editText = findViewById(R.id.edittext_ism);
        imageView = findViewById(R.id.imageview1);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String json = JsonUtils.loadJSON(this);
        list = JsonUtils.parseJSON(json);
        Collections.sort(list, (a, b) -> a.getEnglish().compareToIgnoreCase(b.getEnglish()));

        int tabPosition = getIntent().getIntExtra("tabPosition", 0);
        boolean isEnglishFirst = (tabPosition == 0);

        adapter = new WordAdapter(this, list, isEnglishFirst);
        recyclerView.setAdapter(adapter);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());

                if (s.length() == 0) {
                    // EditText bo'sh → fade out va gone
                    if (imageView.getVisibility() == View.VISIBLE) {
                        imageView.animate()
                                .alpha(0f)
                                .setDuration(300)
                                .withEndAction(() -> imageView.setVisibility(View.GONE))
                                .start();
                    }
                } else {
                    // EditTextga matn kirsa → fade in va visible
                    if (imageView.getVisibility() != View.VISIBLE) {
                        imageView.setAlpha(0f); // boshlang'ich alpha
                        imageView.setVisibility(View.VISIBLE);
                        imageView.animate()
                                .alpha(1f)
                                .setDuration(300)
                                .start();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        imageView.setOnClickListener(v -> {
            editText.setText("");
            adapter.filter("");
            Toast.makeText(this, "Tozalandi va MainActivityga qaytdi...", Toast.LENGTH_SHORT).show();
            imageView.setVisibility(View.GONE);
            // MainActivityga qaytish
            Intent intent = new Intent(SearchActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}