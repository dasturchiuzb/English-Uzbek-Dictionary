package com.example.english_uzbek_dictionary.adapter;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.english_uzbek_dictionary.R;
import com.example.english_uzbek_dictionary.model.Word;
import com.l4digital.fastscroll.FastScroller;

import java.util.ArrayList;
import java.util.Locale;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.ViewHolder>implements  FastScroller.SectionIndexer {

    ArrayList<Word> list;
    Context context;
    boolean isEnglishFirst;
    ArrayList<Word> originalList;

    public WordAdapter(Context context, ArrayList<Word> list, boolean isEnglishFirst) {
        this.context = context;
        this.list =new ArrayList<>(list);
        this.originalList = new ArrayList<>(list);
        this.isEnglishFirst = isEnglishFirst;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvEnglish, tvUzbek;

        public ViewHolder(View itemView) {
            super(itemView);

            tvEnglish = itemView.findViewById(R.id.tvEnglish);
            tvUzbek = itemView.findViewById(R.id.tvUzbek);
        }
    }
    public void filter(String text) {
        list.clear();
        if (text.isEmpty()) {
            list.addAll(originalList);
        } else {
            text = text.toLowerCase();
            for (Word w : originalList) {
                if (isEnglishFirst) {
                    if (w.getEnglish().toLowerCase().contains(text)) {
                        list.add(w);
                    }
                } else {
                    if (w.getUzbek().toLowerCase().contains(text)) {
                        list.add(w);
                    }
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_word, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {

        Word w = list.get(pos);

        String first = isEnglishFirst ? w.getEnglish() : w.getUzbek();
        String second = isEnglishFirst ? w.getUzbek() : w.getEnglish();

        h.tvEnglish.setText(first);
        h.tvUzbek.setText(second);

        // 👉 ITEM BOSILSA → DETAIL
        h.itemView.setOnClickListener(v -> {
            Dialog dialog = new Dialog(h.itemView.getContext());
            dialog.setContentView(R.layout.dialog_word);
            dialog.setCanceledOnTouchOutside(false);


            // Dialog o'lchamini sozlash (ekranning 90% kengligida)
            Window window = dialog.getWindow();
            if (window != null) {
                window.setLayout(
                        (int) (h.itemView.getResources().getDisplayMetrics().widthPixels * 0.9),
                        WindowManager.LayoutParams.WRAP_CONTENT
                );
                // Orqa foni shaffof bo'lishi uchun (agar xml'da radius bergan bo'lsangiz)
                window.setBackgroundDrawableResource(android.R.color.transparent);
            }

            // Elementlarni bog'lash
            TextView tvTitle = dialog.findViewById(R.id.tvTitle);
            TextView tvSubtitle = dialog.findViewById(R.id.tvSubtitle);
            TextView tvType = dialog.findViewById(R.id.tvType);
            Button btnCopy = dialog.findViewById(R.id.btnCopy);
            Button btnClose = dialog.findViewById(R.id.btnClose);
            ImageView ivVolume = dialog.findViewById(R.id.ivVolume);
            ImageView ivFavorite = dialog.findViewById(R.id.ivFavorite);

            ivFavorite.setOnClickListener(v1 -> {

                SharedPreferences prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE);
                String json = prefs.getString("data", "[]");

                try {
                    org.json.JSONArray array = new org.json.JSONArray(json);

                    boolean found = false;

                    // 🔍 tekshirish
                    for (int i = 0; i < array.length(); i++) {
                        org.json.JSONObject obj = array.getJSONObject(i);

                        if (obj.getString("title").equals(first)) {
                            array.remove(i); // ❌ o‘chirish
                            found = true;

                            ivFavorite.setImageResource(R.drawable.ic_favorite_border);
                            playSound(R.raw.like);
                            Toast.makeText(context, context.getString(R.string.toast_removed), Toast.LENGTH_SHORT).show();
                            break;
                        }
                    }

                    // ➕ agar topilmasa qo‘shadi
                    if (!found) {
                        org.json.JSONObject obj = new org.json.JSONObject();
                        obj.put("title", first);
                        obj.put("subtitle", second);
                        obj.put("type", w.getType());

                        array.put(obj);

                        ivFavorite.setImageResource(R.drawable.ic_favorite);
                        playSound(R.raw.like);
                        Toast.makeText(context, context.getString(R.string.toast_added), Toast.LENGTH_SHORT).show();
                    }

                    prefs.edit().putString("data", array.toString()).apply();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            btnCopy.setOnClickListener(v2 -> {

                String text = tvTitle.getText().toString() + "\n"
                        + tvSubtitle.getText().toString() + "\n"
                        + tvType.getText().toString();

                android.content.ClipboardManager clipboard =
                        (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);

                android.content.ClipData clip =
                        android.content.ClipData.newPlainText("word", text);

                clipboard.setPrimaryClip(clip);

                Toast.makeText(context, context.getString(R.string.btn_copy), Toast.LENGTH_SHORT).show();
            });

            // Ma'lumotlarni joylash
            tvTitle.setText(first);
            tvSubtitle.setText(second);

            String typeText = w.getType() + " : " + w.getTranscript();

            updateFavoriteIcon(ivFavorite, first);

            tvType.setText(typeText);

            final TextToSpeech[] tts = new TextToSpeech[1];

            tts[0] = new TextToSpeech(h.itemView.getContext(), status -> {
                if (status != TextToSpeech.ERROR) {
                    if (isEnglishFirst) tts[0].setLanguage(Locale.ENGLISH);
                    else tts[0].setLanguage(new Locale("uz"));
                }
            });

            // Volume icon bosilganda gapiradi
            ivVolume.setOnClickListener(view -> tts[0].speak(first, TextToSpeech.QUEUE_FLUSH, null, null));

            btnClose.setOnClickListener(view -> {
                tts[0].stop();
                tts[0].shutdown();
                dialog.dismiss();
            });

            // Yopish tugmasi
            btnClose.setOnClickListener(view -> dialog.dismiss());

            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
    private boolean isFavorite(String title) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE);
            String json = prefs.getString("data", "[]");

            org.json.JSONArray array = new org.json.JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                if (array.getJSONObject(i).getString("title").equals(title)) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // 🔥 ICON UPDATE
    private void updateFavoriteIcon(ImageView ivFavorite, String title) {
        if (isFavorite(title)) {
            ivFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            ivFavorite.setImageResource(R.drawable.ic_favorite_border);
        }
    }
    // 🔥 MUHIM: harf qaytaradi
    @Override
    public CharSequence getSectionText(int position) {
        return String.valueOf(list.get(position).getEnglish().charAt(0));
    }
    private void playSound(int soundResId) {
        MediaPlayer mp = MediaPlayer.create(context, soundResId);
        if (mp != null) {
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }
}