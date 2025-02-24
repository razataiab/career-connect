package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class UpcomingEventsActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private EventController eventController;
    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upcoming_events);

        // Initialize components
        eventController = new EventController(this);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize bottom navigation
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set the home item as selected first
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        // Then set the listener
        bottomNavigationView.setOnItemSelectedListener(this);

        List<Event> upcomingEvents = eventController.getEventsInNextTenDays();
        adapter = new EventAdapter(upcomingEvents);
        recyclerView.setAdapter(adapter);
    }

    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.navigation_home) {
            // Do nothing if already in home section
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(UpcomingEventsActivity.this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(UpcomingEventsActivity.this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(UpcomingEventsActivity.this, ProfileActivity.class));
            return true;
        }

        return false;
    }
}