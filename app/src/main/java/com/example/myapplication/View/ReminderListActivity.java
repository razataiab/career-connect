package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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

/**
 * Activity for displaying a list of reminders.
 * Allows users to view upcoming or past reminders with filtering options and navigation capabilities.
 */
public class ReminderListActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private RecyclerView recyclerViewReminders;
    private ReminderAdapter adapter;
    private BottomNavigationView bottomNavigationView;
    private ReminderController reminderController;
    private boolean isUpcomingSelected = true;
    private TextView textEmptyState;

    /**
     * Called when the activity is first created.
     * Sets up UI components, toolbar, bottom navigation, filter buttons, and loads initial reminders.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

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

        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_reminder_list);

        recyclerViewReminders.setLayoutManager(new LinearLayoutManager(this));

        setupFilterButtons();
        loadReminders();
    }

    /**
     * Configures click listeners for filter buttons to toggle between upcoming and past reminders.
     */
    private void setupFilterButtons() {
        findViewById(R.id.buttonUpcoming).setOnClickListener(v -> {
            isUpcomingSelected = true;
            loadReminders();
        });

        findViewById(R.id.buttonPast).setOnClickListener(v -> {
            isUpcomingSelected = false;
            loadReminders();
        });
    }

    /**
     * Inflates the options menu for the activity.
     *
     * @param menu The menu to inflate.
     * @return true to display the menu.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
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

    /**
     * Loads reminders based on the current filter (upcoming or past) and updates the UI.
     */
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

    /**
     * Handles navigation item selection from the bottom navigation view.
     *
     * @param item The selected menu item.
     * @return true if the selection was handled, false otherwise.
     */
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

    /**
     * Called when the activity resumes.
     * Reloads reminders to ensure the list is up-to-date.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadReminders();
    }

    /**
     * Updates the UI based on the provided list of reminders.
     * Displays the RecyclerView if reminders exist, otherwise shows an empty state message.
     *
     * @param reminders The list of reminders to display.
     */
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