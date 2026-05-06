package com.example.english_uzbek_dictionary.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.english_uzbek_dictionary.EnglishUzbekFragment;
import com.example.english_uzbek_dictionary.UzbekEnglishFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) return new EnglishUzbekFragment();
        else return new UzbekEnglishFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}