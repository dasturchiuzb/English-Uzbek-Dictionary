package com.example.english_uzbek_dictionary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.english_uzbek_dictionary.adapter.WordAdapter;
import com.example.english_uzbek_dictionary.model.Word;
import com.l4digital.fastscroll.FastScrollRecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import android.graphics.Color;

public class EnglishUzbekFragment extends Fragment {
    FastScrollRecyclerView rv;
    WordAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_eu, container, false);

        FastScrollRecyclerView rv = view.findViewById(R.id.recyclerView);

        rv.setBubbleColor(Color.parseColor("#FF5722"));
        rv.setHandleColor(Color.parseColor("#FF5722"));

        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        String json = JsonUtils.loadJSON(getContext());
        ArrayList<Word> list = JsonUtils.parseJSON(json);

        Collections.sort(list, (a, b) ->
                a.getEnglish().compareToIgnoreCase(b.getEnglish()));
        adapter = new WordAdapter(requireContext(),list, true);
        rv.setAdapter(adapter);

        return view;
    }
    public void filter(String text) {
        if (adapter != null) {
            adapter.filter(text);
        }
    }
}