package com.example.myapplication.View;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;
import java.util.Locale;

import static android.Manifest.permission.ACCESS_FINE_LOCATION;

public class UserDashboardActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private Toolbar toolbar;
    private EventController eventController;
    private EventAdapter upcomingAdapter, nearbyAdapter;
    private RecyclerView recyclerViewUpcoming, recyclerViewNearby;
    private TextView textViewLocation, textViewSeeAll, textViewSeeAllNearby;
    private BottomNavigationView bottomNavigationView;
    private LinearLayout locationLayout;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private SharedPreferences sharedPreferences;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        toolbar = findViewById(R.id.toolbar);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewSeeAll = findViewById(R.id.textViewSeeAll);
        textViewSeeAllNearby = findViewById(R.id.textViewSeeAllNearby);
        recyclerViewUpcoming = findViewById(R.id.recyclerViewUpcoming);
        recyclerViewNearby = findViewById(R.id.recyclerViewNearby);
        locationLayout = findViewById(R.id.locationLayout);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Dashboard");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        eventController = new EventController(this);
        sharedPreferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        // Setup navigation drawer
        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_settings) {
                startActivity(new Intent(UserDashboardActivity.this, SettingsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            return false;
        });

        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        recyclerViewUpcoming.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewNearby.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        List<Event> upcomingEvents = eventController.getUpcomingEvents();
        upcomingAdapter = new EventAdapter(upcomingEvents);
        recyclerViewUpcoming.setAdapter(upcomingAdapter);

        String savedLocation = sharedPreferences.getString("userLocation", null);
        if (savedLocation != null) {
            textViewLocation.setText(savedLocation);
            loadEventsForLocation(savedLocation);
        } else {
            promptForLocation();
        }

        locationLayout.setOnClickListener(v -> showLocationOptions());

        textViewSeeAll.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UpcomingEventsActivity.class);
            startActivity(intent);
        });

        textViewSeeAllNearby.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, NearbyEventsActivity.class);
            intent.putExtra("userLocation", textViewLocation.getText().toString());
            startActivity(intent);
        });

        Button buttonInvite = findViewById(R.id.buttonInvite);
        buttonInvite.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out Career Connect: https://example.com/app");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        updateNotificationIcon(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        int id = item.getItemId();
        if (id == R.id.action_notifications) {
            startActivity(new Intent(this, NotificationActivity.class));
            updateNotificationIcon(toolbar.getMenu());
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateNotificationIcon(Menu menu) {
        MenuItem notificationItem = menu.findItem(R.id.action_notifications);
        boolean hasPending = sharedPreferences.getBoolean("hasPendingNotifications", false);
        if (hasPending) {
            notificationItem.setIcon(R.drawable.ic_notifications_dot);
        } else {
            notificationItem.setIcon(R.drawable.ic_notifications);
        }
    }

    private void promptForLocation() {
        requestLocationPermission();
    }

    private void showLocationOptions() {
        String[] options = {"Use Current Location", "Select City"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Select Location")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        requestLocationPermission();
                    } else {
                        showCitySelection();
                    }
                })
                .show();
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getCurrentLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager != null) {
            try {
                if (ActivityCompat.checkSelfPermission(this, ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (location != null) {
                        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                        List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                        if (addresses != null && !addresses.isEmpty()) {
                            String city = addresses.get(0).getLocality();
                            textViewLocation.setText(city);
                            sharedPreferences.edit().putString("userLocation", city).apply();
                            loadEventsForLocation(city);
                        }
                    } else {
                        Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "Error getting location: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showCitySelection() {
        String[] ukCities = {"London", "Manchester", "Birmingham", "Leeds", "Glasgow", "Liverpool", "Newcastle", "Sheffield", "Bristol", "Edinburgh"};
        new android.app.AlertDialog.Builder(this)
                .setTitle("Select City")
                .setItems(ukCities, (dialog, which) -> {
                    String selectedCity = ukCities[which];
                    textViewLocation.setText(selectedCity);
                    sharedPreferences.edit().putString("userLocation", selectedCity).apply();
                    loadEventsForLocation(selectedCity);
                })
                .show();
    }

    private void loadEventsForLocation(String location) {
        List<Event> nearbyEvents = eventController.getEventsNearby(location);
        nearbyAdapter = new EventAdapter(nearbyEvents);
        recyclerViewNearby.setAdapter(nearbyAdapter);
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