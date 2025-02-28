package com.example.myapplication.View;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private Switch switchScreenReader;
    private AccessibilityManager accessibilityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        accessibilityManager = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        switchScreenReader = findViewById(R.id.switchScreenReader);

        // Set initial state based on TalkBack status
        switchScreenReader.setChecked(isTalkBackEnabled());

        switchScreenReader.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Prompt user to enable TalkBack via system settings
                Toast.makeText(this, "Please enable TalkBack in Accessibility settings", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            } else {
                // Inform user TalkBack is disabled (cannot disable programmatically without root)
                Toast.makeText(this, "TalkBack can only be disabled in Accessibility settings", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            }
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
    protected void onResume() {
        super.onResume();
        // Update switch state when returning from settings
        switchScreenReader.setChecked(isTalkBackEnabled());
    }
}