package com.example.english_uzbek_dictionary;

import android.app.Application;
import android.content.Context;

public class MyApp extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        String lang = SharedPrefHelper.getLanguage(base);
        super.attachBaseContext(LocaleHelper.setLocale(base, lang));
    }
}