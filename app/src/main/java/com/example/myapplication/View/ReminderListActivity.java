package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.ReminderController;
import com.example.myapplication.Model.Reminder;
import com.example.myapplication.View.Adapters.ReminderAdapter;
import java.util.List;

public class ReminderListActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private RecyclerView recyclerViewUpcoming, recyclerViewPast;
    private ReminderAdapter upcomingAdapter, pastAdapter;
    private BottomNavigationView bottomNavigationView;
    private ReminderController reminderController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewPast = findViewById(R.id.recyclerViewPast);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        reminderController = new ReminderController();

        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_reminder_list);

        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewPast.setLayoutManager(new LinearLayoutManager(this));

        loadReminders();
    }

    private void loadReminders() {
        // Clear previous adapters
        upcomingAdapter = null;
        pastAdapter = null;

        reminderController.getUpcomingReminders(new ReminderController.ReminderCallback() {
            @Override
            public void onSuccess(List<Reminder> reminders) {
                upcomingAdapter = new ReminderAdapter(reminders);
                recyclerViewUpcoming.setAdapter(upcomingAdapter);
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(ReminderListActivity.this, "Failed to load upcoming reminders: " + error, Toast.LENGTH_SHORT).show();
            }
        });

        reminderController.getPastReminders(new ReminderController.ReminderCallback() {
            @Override
            public void onSuccess(List<Reminder> reminders) {
                pastAdapter = new ReminderAdapter(reminders);
                recyclerViewPast.setAdapter(pastAdapter);
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(ReminderListActivity.this, "Failed to load past reminders: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.navigation_home) {
            startActivity(new Intent(this, UserDashboardActivity.class));
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReminders(); // Reload reminders
    }
}