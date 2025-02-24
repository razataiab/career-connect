package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;

public class CreateReminderActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_reminder);

        // Initialize bottom navigation
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(this);

        // Set the create reminder item as selected
        bottomNavigationView.setSelectedItemId(R.id.navigation_create_reminder);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.navigation_home) {
            startActivity(new Intent(CreateReminderActivity.this, UserDashboardActivity.class));
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(CreateReminderActivity.this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            // Already on create reminder
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(CreateReminderActivity.this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(CreateReminderActivity.this, ProfileActivity.class));
            return true;
        }

        return false;
    }
}