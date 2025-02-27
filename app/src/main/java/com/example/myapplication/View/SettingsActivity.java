package com.example.myapplication.View;

import android.os.Bundle;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.R;

public class SettingsActivity extends AppCompatActivity {
    private Switch switchScreenReader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchScreenReader = findViewById(R.id.switchScreenReader);
        switchScreenReader.setOnCheckedChangeListener((buttonView, isChecked) -> {
        });
    }
}