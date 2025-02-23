package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.R;

public class ProfileActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;

//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_profile);

//        bottomNavigationView = findViewById(R.id.bottomNavigationView);

//        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
//            switch (item.getItemId()) {
//                case R.id.navigation_home:
//                    startActivity(new Intent(ProfileActivity.this, UserDashboardActivity.class));
//                    return true;
//                case R.id.navigation_search:
//                    startActivity(new Intent(ProfileActivity.this, EventSearchActivity.class));
//                    return true;
//                case R.id.navigation_create_reminder:
//                    startActivity(new Intent(ProfileActivity.this, CreateReminderActivity.class));
//                    return true;
//                case R.id.navigation_reminder_list:
//                    startActivity(new Intent(ProfileActivity.this, ReminderListActivity.class));
//                    return true;
//                case R.id.navigation_profile:
//                    // Already on profile
//                    return true;
//                default:
//                    return false;
//            }
//        });
//        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
//    }
}