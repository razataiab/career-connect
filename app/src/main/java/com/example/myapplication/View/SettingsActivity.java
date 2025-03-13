package com.example.myapplication.View;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private Switch switchScreenReader, switchDarkTheme;
    private Button buttonProfile;
    private android.view.accessibility.AccessibilityManager accessibilityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Settings");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        accessibilityManager = (android.view.accessibility.AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        switchScreenReader = findViewById(R.id.switchScreenReader);
        switchDarkTheme = findViewById(R.id.switchDarkTheme);
        buttonProfile = findViewById(R.id.buttonEditProfile);

        switchScreenReader.setChecked(isTalkBackEnabled());
        switchDarkTheme.setChecked(getSharedPreferences("settingsPrefs", MODE_PRIVATE).getBoolean("darkTheme", false));

        switchScreenReader.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "Please enable TalkBack in Accessibility settings", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            } else {
                Toast.makeText(this, "TalkBack can only be disabled in Accessibility settings", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            }
        });

        switchDarkTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            getSharedPreferences("settingsPrefs", MODE_PRIVATE).edit().putBoolean("darkTheme", isChecked).apply();
            recreate(); // Restart activity to apply theme
        });

        buttonProfile.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ProfileActivity.class));
        });
    }

    private boolean isTalkBackEnabled() {
        List<AccessibilityServiceInfo> enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_SPOKEN);
        for (AccessibilityServiceInfo service : enabledServices) {
            if ("com.google.android.marvin.talkback/.TalkBackService".equals(service.getId())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            Intent intent = new Intent(SettingsActivity.this, UserDashboardActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        switchScreenReader.setChecked(isTalkBackEnabled());
    }
}