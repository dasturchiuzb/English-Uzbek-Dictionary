package com.example.english_uzbek_dictionary;

import android.content.Context;

import com.example.english_uzbek_dictionary.model.Word;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;

public class JsonUtils {

    public static String loadJSON(Context context) {
        String json = null;
        try {
            InputStream is = context.getAssets().open("dictionary.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            json = new String(buffer, "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return json;
    }

    public static ArrayList<Word> parseJSON(String json) {
        ArrayList<Word> list = new ArrayList<>();

        try {
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                list.add(new Word(
                        obj.getString("id"),
                        obj.getString("english"),
                        obj.getString("uzbek"),
                        obj.getString("type"),
                        obj.getString("transcript")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}