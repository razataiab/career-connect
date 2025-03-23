package com.example.myapplication.View;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.widget.SwitchCompat;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.myapplication.R;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat switchLargeText, switchHighContrast, switchBatteryPreservation, switchDarkMode;
    private MaterialButton buttonViewPrivacyPolicy, buttonRequestDataDeletion;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("darkMode", false)) {
            setTheme(R.style.Theme_MyApplication_Dark);
        } else {
            setTheme(R.style.Theme_MyApplication);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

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
            Toast.makeText(this, "Restart app to apply text size changes", Toast.LENGTH_SHORT).show();
        });

        switchHighContrast.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("highContrast", isChecked);
            editor.apply();
            Toast.makeText(this, "Restart app to apply high contrast mode", Toast.LENGTH_SHORT).show();
        });

        switchBatteryPreservation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("batteryPreservation", isChecked);
            editor.apply();
            if (isChecked) {
                getWindow().setWindowAnimations(0);
            } else {
                getWindow().setWindowAnimations(android.R.style.Animation_Activity);
            }
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("darkMode", isChecked);
            editor.apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            recreate();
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}