package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private EventController eventController;
    private EventAdapter upcomingAdapter, nearbyAdapter;
    private RecyclerView recyclerViewUpcoming, recyclerViewNearby;
    private TextView textViewLocation, textViewSeeAll;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Dashboard");

        eventController = new EventController(this);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewSeeAll = findViewById(R.id.textViewSeeAll);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewNearby = findViewById(R.id.recyclerViewNearby);

        // Initialize bottom navigation
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(this);

        // Set the home item as selected
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNearby.setLayoutManager(new LinearLayoutManager(this));

        // Hardcoded location for now (can be replaced with location services)
        String userLocation = "San Francisco, CA";
        textViewLocation.setText("Current Location: " + userLocation);

        // Load upcoming events
        List<Event> upcomingEvents = eventController.getUpcomingEvents();
        upcomingAdapter = new EventAdapter(upcomingEvents);
        recyclerViewUpcoming.setAdapter(upcomingAdapter);

        // Load nearby events
        List<Event> nearbyEvents = eventController.getEventsNearby(userLocation);
        nearbyAdapter = new EventAdapter(nearbyEvents);
        recyclerViewNearby.setAdapter(nearbyAdapter);

        // Handle "See all" click
        textViewSeeAll.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UpcomingEventsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.navigation_home) {
            // Already on home
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(UserDashboardActivity.this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(UserDashboardActivity.this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(UserDashboardActivity.this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(UserDashboardActivity.this, ProfileActivity.class));
            return true;
        }

        return false;
    }
}

// when clicked on see all to view all the upcoming events , it takes you back to dashbaord instead of upcoming events activity page