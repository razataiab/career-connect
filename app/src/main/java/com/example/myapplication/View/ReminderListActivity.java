package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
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
    private RecyclerView recyclerViewReminders;
    private ReminderAdapter adapter;
    private BottomNavigationView bottomNavigationView;
    private ReminderController reminderController;
    private boolean isUpcomingSelected = true;
    private TextView textEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Reminders List");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));


        recyclerViewReminders = findViewById(R.id.recyclerViewReminders);
        textEmptyState = findViewById(R.id.textEmptyState);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        reminderController = new ReminderController();

        // Setup Bottom Navigation
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_reminder_list);

        // Setup RecyclerView
        recyclerViewReminders.setLayoutManager(new LinearLayoutManager(this));

        // Setup filter buttons
        setupFilterButtons();

        // Load initial reminders
        loadReminders();
    }

    private void setupFilterButtons() {
        findViewById(R.id.buttonUpcoming).setOnClickListener(v -> {
            loadReminders();
        });

        findViewById(R.id.buttonPast).setOnClickListener(v -> {
            loadReminders();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadReminders() {
        if (isUpcomingSelected) {
            reminderController.getUpcomingReminders(new ReminderController.ReminderCallback() {
                @Override
                public void onSuccess(List<Reminder> reminders) {
                    updateUI(reminders);
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(ReminderListActivity.this, "Failed to load upcoming reminders: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            reminderController.getPastReminders(new ReminderController.ReminderCallback() {
                @Override
                public void onSuccess(List<Reminder> reminders) {
                    updateUI(reminders);
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(ReminderListActivity.this, "Failed to load past reminders: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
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
        loadReminders(); // Reload reminders when returning to this activity
    }

    private void updateUI(List<Reminder> reminders) {
        runOnUiThread(() -> {
            if (reminders.isEmpty()) {
                recyclerViewReminders.setVisibility(View.GONE);
                textEmptyState.setVisibility(View.VISIBLE);
            } else {
                textEmptyState.setVisibility(View.GONE);
                recyclerViewReminders.setVisibility(View.VISIBLE);
                adapter = new ReminderAdapter(reminders);
                recyclerViewReminders.setAdapter(adapter);
            }
        });
    }
}