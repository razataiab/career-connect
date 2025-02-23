package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.R;

public class CreateReminderActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_reminder);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

//        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
//            switch (item.getItemId()) {
//                case R.id.navigation_home:
//                    startActivity(new Intent(CreateReminderActivity.this, UserDashboardActivity.class));
//                    return true;
//                case R.id.navigation_search:
//                    startActivity(new Intent(CreateReminderActivity.this, EventSearchActivity.class));
//                    return true;
//                case R.id.navigation_create_reminder:
//                    // Already on create reminder
//                    return true;
//                case R.id.navigation_reminder_list:
//                    startActivity(new Intent(CreateReminderActivity.this, ReminderListActivity.class));
//                    return true;
//                case R.id.navigation_profile:
//                    startActivity(new Intent(CreateReminderActivity.this, ProfileActivity.class));
//                    return true;
//                default:
//                    return false;
//            }
//        });
//        bottomNavigationView.setSelectedItemId(R.id.navigation_create_reminder);
    }
}