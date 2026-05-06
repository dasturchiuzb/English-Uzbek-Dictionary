package com.example.english_uzbek_dictionary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    LinearLayout llAbout, llPrivacyPolicy, llShare,llLanguage;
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
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.settings));
            toolbar.setNavigationContentDescription(getString(R.string.close));
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        llAbout = findViewById(R.id.llAbout);
        llPrivacyPolicy = findViewById(R.id.llPrivacyPolicy);
        llShare = findViewById(R.id.llShare);
        llLanguage = findViewById(R.id.llLanguage);

        llLanguage.setOnClickListener(v -> showLanguageDialog());
        llShare.setOnClickListener(v -> shareApk());
        llAbout.setOnClickListener(v -> showAbout());
        llPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicy());
    }
    private void showLanguageDialog() {

        View view = getLayoutInflater().inflate(R.layout.dialog_language, null);

        LinearLayout l_uz = view.findViewById(R.id.l_uz);
        LinearLayout l_ru = view.findViewById(R.id.l_ru);
        LinearLayout l_en = view.findViewById(R.id.l_en);

        ImageView img1 = view.findViewById(R.id.img1);
        ImageView img2 = view.findViewById(R.id.img2);
        ImageView img3 = view.findViewById(R.id.img3);

        TextView ok = view.findViewById(R.id.ok);
        TextView title = view.findViewById(R.id.title);
        final String[] selectedLang = {sharedPreferences.getString("lang", "uz")};

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        updateDialogTitle(title, selectedLang[0]);
        if (selectedLang[0].equals("uz")) {
            img1.setImageResource(R.drawable.icon_radio_button_checked_round);
        } else if (selectedLang[0].equals("ru")) {
            img2.setImageResource(R.drawable.icon_radio_button_checked_round);
        } else if (selectedLang[0].equals("en")) {
            img3.setImageResource(R.drawable.icon_radio_button_checked_round);
        }

        // 🔹 SELECT UZ
        l_uz.setOnClickListener(v -> {
            selectedLang[0] = "uz";
            updateDialogTitle(title, selectedLang[0]);
            img1.setImageResource(R.drawable.icon_radio_button_checked_round);
            img2.setImageResource(R.drawable.icon_radio_button_unchecked_round);
            img3.setImageResource(R.drawable.icon_radio_button_unchecked_round);
        });

        // 🔹 SELECT RU
        l_ru.setOnClickListener(v -> {
            selectedLang[0] = "ru";
            updateDialogTitle(title, selectedLang[0]);
            img1.setImageResource(R.drawable.icon_radio_button_unchecked_round);
            img2.setImageResource(R.drawable.icon_radio_button_checked_round);
            img3.setImageResource(R.drawable.icon_radio_button_unchecked_round);
        });

        // 🔹 SELECT EN
        l_en.setOnClickListener(v -> {
            selectedLang[0] = "en";
            updateDialogTitle(title, selectedLang[0]);
            img1.setImageResource(R.drawable.icon_radio_button_unchecked_round);
            img2.setImageResource(R.drawable.icon_radio_button_unchecked_round);
            img3.setImageResource(R.drawable.icon_radio_button_checked_round);
        });

        // 🔹 OK BUTTON
        ok.setOnClickListener(v -> {

            saveLanguage(selectedLang[0]);
            setLocale(selectedLang[0]);
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

            dialog.dismiss();
        });

        dialog.show();
    }
    private void updateDialogTitle(TextView title, String lang) {

        Locale locale = new Locale(lang);

        Configuration configuration =
                new Configuration(getResources().getConfiguration());

        configuration.setLocale(locale);

        android.content.Context context =
                createConfigurationContext(configuration);

        title.setText(context.getString(R.string.language));
    }
    private void shareApk() {
        try {
            ApplicationInfo app = getApplicationContext().getApplicationInfo();
            String apkPath = app.sourceDir;

            // Yangi nom bilan nusxa olish
            File originalApk = new File(apkPath);
            File newApk = new File(getExternalCacheDir(), "English-Uzbek-dictionary.apk");

            InputStream in = new FileInputStream(originalApk);
            OutputStream out = new FileOutputStream(newApk);

            byte[] buffer = new byte[1024];

            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }

            in.close();
            out.close();

            // Share qilish
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("*/*");

            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    newApk
            );

            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Yuklab olish English-Uzbek-dictionary");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share English-Uzbek-dictionary"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void showAbout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.about_title))
                .setMessage(getString(R.string.about_text))
                .setCancelable(false)

                .setPositiveButton(getString(R.string.close), (dialog, which) -> {
                    dialog.dismiss();
                })

                .show();
    }
    private void showPrivacyPolicy() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(getString(R.string.app_name))
                .setMessage(getString(R.string.about_text))
                .setCancelable(false)

                .setPositiveButton(getString(R.string.close), (dialog, which) -> {
                    dialog.dismiss();
                })

                .show();
    }
    private void setLocale(String lang) {

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("lang", lang);
        editor.apply();

        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        // restart app
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    private void saveLanguage(String lang) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("lang", lang);
        editor.apply();
    }
}