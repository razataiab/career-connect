package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity {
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

        eventController = new EventController(this);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewSeeAll = findViewById(R.id.textViewSeeAll);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewNearby = findViewById(R.id.recyclerViewNearby);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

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

        // Set up bottom navigation
//        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
//            switch (item.getItemId()) {
//                case R.id.navigation_home:
//                    // Already on home
//                    return true;
//                case R.id.navigation_search:
//                    startActivity(new Intent(UserDashboardActivity.this, EventSearchActivity.class));
//                    return true;
//                case R.id.navigation_create_reminder:
//                    startActivity(new Intent(UserDashboardActivity.this, CreateReminderActivity.class));
//                    return true;
//                case R.id.navigation_reminder_list:
//                    startActivity(new Intent(UserDashboardActivity.this, ReminderListActivity.class));
//                    return true;
//                case R.id.navigation_profile:
//                    startActivity(new Intent(UserDashboardActivity.this, ProfileActivity.class));
//                    return true;
//                default:
//                    return false;
//            }
//        });
//        bottomNavigationView.setSelectedItemId(R.id.navigation_home);
    }

//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
//        return true;
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        switch (item.getItemId()) {
//            case R.id.action_notifications:
//                Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show();
//                return true;
//            case R.id.action_settings:
//                Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
//                return true;
//            default:
//                return super.onOptionsItemSelected(item);
//        }
//    }
}