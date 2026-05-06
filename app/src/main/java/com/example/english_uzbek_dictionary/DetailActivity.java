package com.example.english_uzbek_dictionary;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DetailActivity extends AppCompatActivity {

    TextView txtEnglish, txtUzbek;
    ImageView btnCopy,btnShare,btnFav;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        txtEnglish = findViewById(R.id.txtEnglish);
        txtUzbek = findViewById(R.id.txtUzbek);

        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnFav = findViewById(R.id.btnFav);

        String word1 = getIntent().getStringExtra("word1");
        String word2 = getIntent().getStringExtra("word2");


        if (word1 != null) txtEnglish.setText(word1);
        if (word2 != null) txtUzbek.setText(word2);

        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);

            ClipData data = ClipData.newPlainText("word", word1 + " - " + word2);
            cm.setPrimaryClip(data);

            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
        });

        // 📤 SHARE
        btnShare.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, word1 + " - " + word2);
            startActivity(Intent.createChooser(intent, "Share"));
        });

        // ⭐ FAV
        btnFav.setOnClickListener(v -> {
            btnFav.setImageResource(R.drawable.ic_star);
            Toast.makeText(this, "Added to favourites", Toast.LENGTH_SHORT).show();
        });
    }
}