package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.myapplication.R;
import com.example.myapplication.View.Adapters.OnboardingAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class OnboardingActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private ViewPager2 viewPager;
    private Button buttonNext, buttonFinish;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        buttonNext = findViewById(R.id.buttonNext);
        buttonFinish = findViewById(R.id.buttonFinish);
        TabLayout tabLayout = findViewById(R.id.tabLayout);

        OnboardingAdapter adapter = new OnboardingAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {}).attach();

        buttonNext.setOnClickListener(v -> {
            int nextItem = viewPager.getCurrentItem() + 1;
            if (nextItem < adapter.getItemCount()) {
                viewPager.setCurrentItem(nextItem);
            }
        });

        buttonFinish.setOnClickListener(v -> {
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_ONBOARDING_COMPLETED, true);
            editor.apply();
            startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
            finish();
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                buttonNext.setVisibility(position == adapter.getItemCount() - 1 ? android.view.View.GONE : android.view.View.VISIBLE);
                buttonFinish.setVisibility(position == adapter.getItemCount() - 1 ? android.view.View.VISIBLE : android.view.View.GONE);
            }
        });
    }
}