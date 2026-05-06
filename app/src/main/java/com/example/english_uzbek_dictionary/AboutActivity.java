package com.example.english_uzbek_dictionary;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Toolbar sozlash
        Toolbar toolbar = findViewById(R.id.toolbar_about);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.about_title);
        }

        // Orqaga tugma ishlashi (matn strings.xml dan olinadi)
        toolbar.setNavigationContentDescription(R.string.navigation_up);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Matnni chiqarish
        TextView tvAbout = findViewById(R.id.tv_about_text);
        tvAbout.setText(R.string.about_text);
    }
}
