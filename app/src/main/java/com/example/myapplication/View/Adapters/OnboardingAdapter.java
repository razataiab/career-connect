package com.example.myapplication.View.Adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.myapplication.View.Fragments.OnboardingFragment1;
import com.example.myapplication.View.OnboardingFragment2;
import com.example.myapplication.View.OnboardingFragment3;
import com.example.myapplication.View.OnboardingFragment4;

public class OnboardingAdapter extends FragmentStateAdapter {
    private static final int PAGE_COUNT = 4;

    public OnboardingAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new OnboardingFragment1();
            case 1: return new OnboardingFragment2();
            case 2: return new OnboardingFragment3();
            case 3: return new OnboardingFragment4();
            default: return new OnboardingFragment1();
        }
    }

    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }
}