package com.example.myapplication.View;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.TextViewCompat;

import com.example.myapplication.R;
import com.google.android.material.button.MaterialButton;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat switchLargeText, switchHighContrast, switchBatteryPreservation, switchDarkMode;
    private MaterialButton buttonViewPrivacyPolicy, buttonRequestDataDeletion;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("darkMode", false)) {
            setTheme(R.style.Theme_MyApplication_Dark);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            setTheme(R.style.Theme_MyApplication);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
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

        switchLargeText = findViewById(R.id.switchLargeText);
        switchHighContrast = findViewById(R.id.switchHighContrast);
        switchBatteryPreservation = findViewById(R.id.switchBatteryPreservation);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        buttonViewPrivacyPolicy = findViewById(R.id.buttonViewPrivacyPolicy);
        buttonRequestDataDeletion = findViewById(R.id.buttonRequestDataDeletion);

        // Load saved preferences
        switchLargeText.setChecked(prefs.getBoolean("largeText", false));
        switchHighContrast.setChecked(prefs.getBoolean("highContrast", false));
        switchBatteryPreservation.setChecked(prefs.getBoolean("batteryPreservation", false));
        switchDarkMode.setChecked(prefs.getBoolean("darkMode", false));

        switchLargeText.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("largeText", isChecked);
            editor.apply();
            applyTextSizeChange(isChecked);
            Toast.makeText(this, "Text size changed", Toast.LENGTH_SHORT).show();
        });

        switchHighContrast.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("highContrast", isChecked);
            editor.apply();
            applyHighContrast(isChecked);
            Toast.makeText(this, "High contrast mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchBatteryPreservation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("batteryPreservation", isChecked);
            editor.apply();
            applyBatteryPreservation(isChecked);
            Toast.makeText(this, "Battery preservation mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("darkMode", isChecked);
            editor.apply();
            applyDarkMode(isChecked);
        });

        buttonViewPrivacyPolicy.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/privacy"));
            startActivity(intent);
        });

        buttonRequestDataDeletion.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Request Data Deletion")
                    .setMessage("Are you sure you want to request deletion of your data?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                        emailIntent.setData(Uri.parse("mailto:support@example.com"));
                        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Data Deletion Request");
                        emailIntent.putExtra(Intent.EXTRA_TEXT, "Please delete my data.");
                        try {
                            startActivity(Intent.createChooser(emailIntent, "Send email..."));
                        } catch (android.content.ActivityNotFoundException ex) {
                            Toast.makeText(this, "No email client installed.", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void applyTextSizeChange(boolean isChecked) {
        float scale = isChecked ? 1.25f : 1.0f;
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.fontScale = scale;
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());

        // Rebuild the UI with new text sizes
        recreate();
    }

    private void applyHighContrast(boolean isChecked) {
        // Implement high contrast mode changes
        // This could involve changing text colors, background colors, etc.
        // For demonstration, we'll just show a toast
        Toast.makeText(this, "High contrast mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
    }

    private void applyBatteryPreservation(boolean isChecked) {
        if (isChecked) {
            getWindow().setWindowAnimations(0);
        } else {
            getWindow().setWindowAnimations(android.R.style.Animation_Activity);
        }
    }

    private void applyDarkMode(boolean isChecked) {
        if (isChecked) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            setTheme(R.style.Theme_MyApplication_Dark);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            setTheme(R.style.Theme_MyApplication);
        }
        recreate();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}