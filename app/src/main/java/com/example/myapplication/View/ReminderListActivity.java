package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.R;

public class ReminderListActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

//        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
//            switch (item.getItemId()) {
//                case R.id.navigation_home:
//                    startActivity(new Intent(ReminderListActivity.this, UserDashboardActivity.class));
//                    return true;
//                case R.id.navigation_search:
//                    startActivity(new Intent(ReminderListActivity.this, EventSearchActivity.class));
//                    return true;
//                case R.id.navigation_create_reminder:
//                    startActivity(new Intent(ReminderListActivity.this, CreateReminderActivity.class));
//                    return true;
//                case R.id.navigation_reminder_list:
//                    // Already on reminder list
//                    return true;
//                case R.id.navigation_profile:
//                    startActivity(new Intent(ReminderListActivity.this, ProfileActivity.class));
//                    return true;
//                default:
//                    return false;
//            }
//        });
//        bottomNavigationView.setSelectedItemId(R.id.navigation_reminder_list);
    }
}