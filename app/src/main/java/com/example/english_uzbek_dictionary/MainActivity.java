package com.example.english_uzbek_dictionary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.example.english_uzbek_dictionary.adapter.ViewPagerAdapter;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    ViewPager2 viewPager;
    TabLayout tabLayout;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ActionBarDrawerToggle toggle;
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
        setContentView(R.layout.activity_main);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(getString(R.string.app_name));

        // Drawer Layout
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Drawer item click
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            item.setChecked(false);
            if (id == R.id.nav_settings) {
                item.setChecked(true);
                Intent intent = new Intent(this,SettingsActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_favorite) {
                item.setChecked(true);
                Intent intent = new Intent(this,FavoriteActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_share) {
                shareApk();
            } else if (id == R.id.nav_exit) {
                showExitDialog();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // ViewPager & Tabs
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        int[] titles = {R.string.tab_en_uz, R.string.tab_uz_en};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(getString(titles[position]))
        ).attach();
    }
    private void shareApk() {
        try {
            ApplicationInfo app = getApplicationContext().getApplicationInfo();
            String apkPath = app.sourceDir;

            // Yangi nom bilan nusxa olish
            File originalApk = new File(apkPath);
            File newApk = new File(getExternalCacheDir(), "English-O'zbek-lug'at.Apk");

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
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Download English-O'zbek-lug'at app!");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share English-O'zbek-lug'at"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Search menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.search_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            int tabPosition = viewPager.getCurrentItem();
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            intent.putExtra("tabPosition", tabPosition);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle(R.string.app_name);
        builder.setIcon(R.drawable.ic_launcher_background);
        builder.setMessage(getString(R.string.exit))
                .setCancelable(false)
                .setPositiveButton(getString(R.string.yes), (dialog, which) -> finish())
                .setNegativeButton(getString(R.string.no), (dialog, which) -> dialog.cancel());

        AlertDialog alertDialog = builder.create();

        alertDialog.setCanceledOnTouchOutside(false);

        alertDialog.setOnShowListener(d -> {
            // Buttonlarni olish
            Button positiveButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            // Rang berish
            positiveButton.setTextColor((getResources().getColor(android.R.color.holo_red_dark)));
            negativeButton.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        });

        alertDialog.show();
    }
    @Override
    public boolean onSupportNavigateUp() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            finish();
        }
        return true;
    }
}