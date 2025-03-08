package com.example.myapplication.View;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Controller.UserController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.location.Address;
import android.location.Geocoder;

public class UserDashboardActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener, NavigationView.OnNavigationItemSelectedListener {
    private RecyclerView recyclerViewUpcoming, recyclerViewNearby;
    private EventAdapter upcomingAdapter, nearbyAdapter;
    private TextView textViewLocation, textViewSeeAllUpcoming, textViewSeeAllNearby, textViewNotificationBadge;
    private ImageView imageViewNotifications;
    private Button buttonInvite;
    private EventController eventController;
    private UserController userController;
    private BottomNavigationView bottomNavigationView;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private SharedPreferences sharedPreferences;
    private String userLocation = "Unknown Location";
    private FusedLocationProviderClient fusedLocationClient;
    private Geocoder geocoder;
    private FirebaseAuth mAuth;
    private boolean hasNotifications = false;
    private Set<String> savedEventIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.align_left);

        navigationView.setNavigationItemSelectedListener(this);

        imageViewNotifications = findViewById(R.id.imageViewNotifications);
        textViewNotificationBadge = findViewById(R.id.textViewNotificationBadge);
        buttonInvite = findViewById(R.id.buttonInvite);

        mAuth = FirebaseAuth.getInstance();
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewNearby = findViewById(R.id.recyclerViewNearby);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewSeeAllUpcoming = findViewById(R.id.textViewSeeAllUpcoming);
        textViewSeeAllNearby = findViewById(R.id.textViewSeeAllNearby);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        eventController = new EventController(this);
        userController = new UserController();
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        geocoder = new Geocoder(this);

        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewNearby.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        bottomNavigationView.setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        List<Event> upcomingEvents = eventController.getUpcomingEvents();
        upcomingAdapter = new EventAdapter(upcomingEvents, R.layout.item_event_dashboard);
        upcomingAdapter.setOnSaveClickListener((event, imageView, position) -> userController.saveEvent(event.getId(),
                new UserController.SaveEventCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserDashboardActivity.this, "Event saved", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(UserDashboardActivity.this, "Failed to save event: " + error, Toast.LENGTH_SHORT).show();
                    }
                }));
        recyclerViewUpcoming.setAdapter(upcomingAdapter);

        userLocation = sharedPreferences.getString("userLocation", "Unknown Location");
        textViewLocation.setText(userLocation);
        loadEventsForLocation(userLocation);

        textViewSeeAllUpcoming.setOnClickListener(v -> {
            Intent intent = new Intent(this, UpcomingEventsActivity.class);
            startActivity(intent);
        });

        textViewSeeAllNearby.setOnClickListener(v -> {
            Intent intent = new Intent(this, NearbyEventsActivity.class);
            intent.putExtra("userLocation", userLocation);
            startActivity(intent);
        });

        imageViewNotifications.setOnClickListener(v -> {
            startActivity(new Intent(this, NotificationActivity.class));
        });

        if (hasNotifications) {
            textViewNotificationBadge.setVisibility(View.VISIBLE);
        } else {
            textViewNotificationBadge.setVisibility(View.GONE);
        }

        textViewLocation.setOnClickListener(v -> showLocationSelectionDialog());

        buttonInvite.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "Join Career Connect");
            intent.putExtra(Intent.EXTRA_TEXT, "Check out this app for career events");
            startActivity(Intent.createChooser(intent, "Invite Friends"));
        });

        upcomingAdapter.setSavedEventIds(savedEventIds);
        nearbyAdapter.setSavedEventIds(savedEventIds);
    }

    private void showLocationSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Location");

        String[] cities = getResources().getStringArray(R.array.uk_cities);
        String[] options = new String[cities.length + 1];
        System.arraycopy(cities, 0, options, 0, cities.length);
        options[cities.length] = "Use GPS";

        builder.setItems(options, (dialog, which) -> {
            if (which == options.length - 1) {
                getCurrentLocation();
            } else {
                String selectedCity = options[which];
                updateLocation(selectedCity);
            }
        });

        builder.show();
    }

    private void updateLocation(String location) {
        userLocation = location;
        textViewLocation.setText(location);
        sharedPreferences.edit().putString("userLocation", location).apply();
        loadEventsForLocation(location);
        Toast.makeText(this, "Location updated to " + location, Toast.LENGTH_SHORT).show();
    }

    private void loadEventsForLocation(String location) {
        List<Event> nearbyEvents = eventController.getEventsNearby(location);
        nearbyAdapter = new EventAdapter(nearbyEvents, R.layout.item_event_dashboard);
        nearbyAdapter.setOnSaveClickListener((event, imageView, position) -> userController.saveEvent(event.getId(),
                new UserController.SaveEventCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(UserDashboardActivity.this, "Event saved", Toast.LENGTH_SHORT).show();
                        savedEventIds.add(event.getId());
                        upcomingAdapter.setSavedEventIds(savedEventIds);
                        nearbyAdapter.setSavedEventIds(savedEventIds);
                        upcomingAdapter.notifyDataSetChanged();
                        nearbyAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(UserDashboardActivity.this, "Failed to save event: " + error, Toast.LENGTH_SHORT).show();
                    }
                }));
        recyclerViewNearby.setAdapter(nearbyAdapter);
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                try {
                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (!addresses.isEmpty()) {
                        String newLocation = addresses.get(0).getLocality() != null ? addresses.get(0).getLocality() : "Unknown Location";
                        updateLocation(newLocation);
                    } else {
                        Toast.makeText(this, "Unable to determine location", Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    Toast.makeText(this, "Error getting location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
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
        } else if (itemId == R.id.nav_saved_events) {
            startActivity(new Intent(this, SavedEventsActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (itemId == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }
        return false;
    }
}