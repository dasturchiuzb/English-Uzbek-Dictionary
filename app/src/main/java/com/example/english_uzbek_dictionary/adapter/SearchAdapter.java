package com.example.english_uzbek_dictionary.adapter;

import android.content.Context;
import android.widget.ArrayAdapter;

import java.util.ArrayList;

public class SearchAdapter extends ArrayAdapter<String> {

    public SearchAdapter(Context context, ArrayList<String> list) {
        super(context, android.R.layout.simple_list_item_1, list);
    }
}