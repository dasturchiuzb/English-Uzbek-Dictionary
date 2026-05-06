package com.example.english_uzbek_dictionary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Locale;

public class SplashActivity extends AppCompatActivity {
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
        setContentView(R.layout.activity_splash);

        ImageView splashLogo = findViewById(R.id.splashLogo);
        TextView name = findViewById(R.id.name);
        TextView litle_name = findViewById(R.id.litle_name);
        TextView text = findViewById(R.id.text);

        name.setText(getString(R.string.app_name));
        text.setText("#Android");
        litle_name.setText(getString(R.string.splashLitle));

        // 2 soniyadan keyin MainActivity ga o'tadi
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 2000);
    }
}