package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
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
    private TextView textViewLocation, textViewSeeAll, textViewSeeAllNearby;
    private BottomNavigationView bottomNavigationView;
    private String userLocation = "San Francisco, CA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Dashboard");

        ImageView settingsIcon = findViewById(R.id.settingsIcon);
        settingsIcon.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        eventController = new EventController(this);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewSeeAll = findViewById(R.id.textViewSeeAll);
        textViewSeeAllNearby = findViewById(R.id.textViewSeeAllNearby);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewNearby = findViewById(R.id.recyclerViewNearby);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNearby.setLayoutManager(new LinearLayoutManager(this));

        textViewLocation.setText("Current Location: " + userLocation);

        List<Event> upcomingEvents = eventController.getUpcomingEvents();
        upcomingAdapter = new EventAdapter(upcomingEvents);
        recyclerViewUpcoming.setAdapter(upcomingAdapter);

        List<Event> nearbyEvents = eventController.getEventsNearby(userLocation);
        nearbyAdapter = new EventAdapter(nearbyEvents);
        recyclerViewNearby.setAdapter(nearbyAdapter);

        textViewSeeAll.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UpcomingEventsActivity.class);
            startActivity(intent);
        });

        textViewSeeAllNearby.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, NearbyEventsActivity.class);
            intent.putExtra("userLocation", userLocation);
            startActivity(intent);
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.navigation_home) {
            return true;
        } else if (itemId == R.id.navigation_search) {
            startActivity(new Intent(this, EventSearchActivity.class));
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return false;
    }
}