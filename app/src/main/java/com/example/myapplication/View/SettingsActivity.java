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
import com.example.myapplication.R;
import com.google.android.material.button.MaterialButton;

/**
 * Activity for managing user settings.
 * Provides options to adjust text size, contrast, battery usage, dark mode, and access privacy/data deletion features.
 */
public class SettingsActivity extends AppCompatActivity {
    private SwitchCompat switchLargeText, switchHighContrast, switchBatteryPreservation, switchDarkMode;
    private MaterialButton buttonViewPrivacyPolicy, buttonRequestDataDeletion;
    private SharedPreferences prefs;

    /**
     * Called when the activity is first created.
     * Initializes UI components, loads saved preferences, and sets up listeners for settings changes.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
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

    /**
     * Applies changes to text size based on the user's preference.
     *
     * @param isChecked True to increase text size, false to revert to default.
     */
    private void applyTextSizeChange(boolean isChecked) {
        float scale = isChecked ? 1.25f : 1.0f;
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.fontScale = scale;
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        recreate();
    }

    /**
     * Applies high contrast mode changes.
     * Currently a placeholder for future implementation.
     *
     * @param isChecked True to enable high contrast, false to disable.
     */
    private void applyHighContrast(boolean isChecked) {
        Toast.makeText(this, "High contrast mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
    }

    /**
     * Applies battery preservation settings by enabling/disabling window animations.
     *
     * @param isChecked True to disable animations for battery saving, false to enable them.
     */
    private void applyBatteryPreservation(boolean isChecked) {
        if (isChecked) {
            getWindow().setWindowAnimations(0);
        } else {
            getWindow().setWindowAnimations(android.R.style.Animation_Activity);
        }
    }

    /**
     * Applies dark mode settings and recreates the activity to reflect the change.
     *
     * @param isChecked True to enable dark mode, false to disable.
     */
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

    /**
     * Handles selection of options menu items.
     * Processes the back button press to finish the activity.
     *
     * @param item The menu item that was selected.
     * @return true if the event was handled, false to allow further processing.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}