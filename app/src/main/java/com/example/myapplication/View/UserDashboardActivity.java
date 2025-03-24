package com.example.myapplication.View;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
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
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import android.location.Address;
import android.location.Geocoder;
import android.text.TextPaint;

/**
 * The main user dashboard activity that displays upcoming events, nearby events,
 * and provides navigation to other parts of the application.
 *
 * This activity serves as the central hub for users to:
 * - View upcoming career-related events
 * - Discover nearby events based on location
 * - Access profile settings
 * - Manage reminders and notifications
 * - Search for events with filters
 *
 * It implements the BottomNavigationView.OnNavigationItemSelectedListener and
 * NavigationView.OnNavigationItemSelectedListener interfaces to handle navigation
 * between different parts of the application.
 */
public class UserDashboardActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener, NavigationView.OnNavigationItemSelectedListener {

    private RecyclerView recyclerViewUpcoming;

    private RecyclerView recyclerViewNearby;
    private EventAdapter upcomingAdapter;
    private EventAdapter nearbyAdapter;
    private TextView textViewLocation;
    private TextView textViewSeeAllUpcoming;
    private TextView textViewSeeAllNearby;
    private TextView textViewNotificationBadge;
    private TextView textViewEmptyNearby;
    private ImageView imageViewNotifications;
    private Button buttonInvite;
    private EventController eventController;
    private UserController userController;
    private BottomNavigationView bottomNavigationView;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private SharedPreferences sharedPreferences;
    private String userLocation = "Select a Location";

    private FusedLocationProviderClient fusedLocationClient;

    private Geocoder geocoder;
    private FirebaseAuth mAuth;
    private boolean hasNotifications = false;
    private Set<String> savedEventIds = new HashSet<>();

    /**
     * Initializes the activity, sets up the UI components, and loads initial data.
     *
     * This method:
     * - Sets up the navigation drawer and toolbar
     * - Initializes RecyclerViews for displaying events
     * - Sets up click listeners for navigation and user interactions
     * - Loads upcoming events and nearby events based on user location
     * - Configures the bottom navigation and navigation drawer
     * - Displays a welcome dialog for first-time users
     *
     * @param savedInstanceState The previous instance state bundle
     */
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

        // Make sidebar header clickable
        View headerView = navigationView.getHeaderView(0);
        headerView.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            drawerLayout.closeDrawer(GravityCompat.START);
        });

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
        textViewEmptyNearby = findViewById(R.id.textViewEmptyNearby);
        LinearLayout bubbleContainer = findViewById(R.id.categoryBubbles);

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

        // Search and Filter click listeners
        EditText editTextSearch = findViewById(R.id.editTextSearch);
        editTextSearch.setOnClickListener(v -> startActivity(new Intent(this, EventSearchActivity.class)));

        View filterButton = findViewById(R.id.filterButton);
        filterButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EventSearchActivity.class);
            intent.putExtra("openFilters", true);
            startActivity(intent);
        });

        userLocation = sharedPreferences.getString("userLocation", "Select a Location");
        textViewLocation.setText(userLocation);
        if (savedInstanceState == null && userLocation.equals("Select a Location")) {
//            showLocationPromptDialog();
        }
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

        for (int i = 0; i < bubbleContainer.getChildCount(); i++) {
            View view = bubbleContainer.getChildAt(i);
            if (view instanceof TextView) {
                TextView bubble = (TextView) view;
                bubble.setOnClickListener(v -> {
                    Intent intent = new Intent(UserDashboardActivity.this, EventSearchActivity.class);
                    intent.putExtra("industry", bubble.getText().toString());
                    startActivity(intent);
                });
            }
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            else if (id == R.id.nav_help) {
                startActivity(new Intent(this, HelpActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            else if (id == R.id.nav_saved) {
                startActivity(new Intent(this, SavedEventsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Set user's actual name in sidebar header
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            TextView nameTextView = navigationView.getHeaderView(0).findViewById(R.id.textViewUserName);
            nameTextView.setText(user.getDisplayName() != null ? user.getDisplayName() : "User");
        }


        showWelcomeDialog();
    }

    /**
     * Shows a welcome dialog for first-time users.
     */
    private void showWelcomeDialog() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean firstLaunch = prefs.getBoolean("first_launch", true);

        if(firstLaunch) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_welcome, null);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            MaterialButton btnNext = dialogView.findViewById(R.id.buttonNext);
            btnNext.setOnClickListener(v -> {
                dialog.dismiss();
                showLocationPromptDialog();
            });

            dialog.show();
            prefs.edit().putBoolean("first_launch", false).apply();
        }
    }

    /**
     * Shows a dialog prompting the user to select a location.
     */
    private void showLocationPromptDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_location_prompt, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        MaterialButton btnSkip = dialogView.findViewById(R.id.buttonSkip);
        MaterialButton btnSelect = dialogView.findViewById(R.id.buttonSelectLocation);

        btnSkip.setOnClickListener(v -> dialog.dismiss());
        btnSelect.setOnClickListener(v -> {
            dialog.dismiss();
            showLocationSelectionDialog();
        });

        dialog.show();
    }

    /**
     * Shows a dialog with location selection options.
     */
    private void showLocationSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_location_selection, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        dialog.show();

        ImageView closeIcon = dialogView.findViewById(R.id.closeIcon);
        closeIcon.setOnClickListener(v -> dialog.dismiss());

        Button buttonCurrentLocation = dialogView.findViewById(R.id.buttonCurrentLocation);
        EditText editTextSearchLocation = dialogView.findViewById(R.id.editTextSearchLocation);
        FlexboxLayout bubbleContainer = dialogView.findViewById(R.id.bubbleContainer);

        buttonCurrentLocation.setOnClickListener(v -> {
            getCurrentLocation();
            dialog.dismiss();
        });

        editTextSearchLocation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                String searchedLocation = editTextSearchLocation.getText().toString();
                updateLocation(searchedLocation);
                dialog.dismiss();
                return true;
            }
            return false;
        });

        String[] cities = getResources().getStringArray(R.array.uk_cities);

        for (String city : cities) {
            TextView bubble = new TextView(this);
            bubble.setText(city);

            // Increase padding (left, top, right, bottom)
            bubble.setPadding(48, 32, 48, 32);  // Increased internal padding
            bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);  // Use SP units

            // Set minimum touch target height (48dp recommended for accessibility)
            int minHeight = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics()
            );
            bubble.setMinHeight(minHeight);

            // Add background after setting padding
            bubble.setBackgroundResource(R.drawable.rounded_bubble);
            bubble.setTextColor(getResources().getColor(android.R.color.black));

            FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                    FlexboxLayout.LayoutParams.WRAP_CONTENT,
                    FlexboxLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(16, 16, 16, 16);
            bubble.setLayoutParams(params);

            // Existing click listeners
            bubble.setClickable(true);
            bubble.setOnClickListener(v -> {
                updateLocation(city);
                dialog.dismiss();
            });
            bubbleContainer.addView(bubble);
        }
    }

    /**
     * Shows a location alert dialog when no location is selected.
     */
    private void showLocationAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_location_alert, null);
        builder.setView(dialogView);

        TextView message = dialogView.findViewById(R.id.textViewMessage);
        message.setText("Please select a location to view nearby events.");

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        dialogView.findViewById(R.id.imageViewClose).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.buttonOk).setOnClickListener(v -> {
            showLocationSelectionDialog();
            dialog.dismiss();
        });

        dialog.show();
    }

    /**
     * Retrieves the device's current location.
     */
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                try {
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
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

    /**
     * Updates the user's location and refreshes nearby events.
     *
     * @param location The new location string
     */
    private void updateLocation(String location) {
        userLocation = location;
        textViewLocation.setText(location);
        sharedPreferences.edit().putString("userLocation", location).apply();
        loadEventsForLocation(location);
        Toast.makeText(this, "Location updated to " + location, Toast.LENGTH_SHORT).show();
    }

    /**
     * Loads nearby events based on the user's location.
     *
     * @param location The user's location string
     */
    private void loadEventsForLocation(String location) {
        List<Event> nearbyEvents = eventController.getEventsNearby(location);

        if (nearbyEvents.isEmpty()) {
            recyclerViewNearby.setVisibility(View.GONE);
            textViewEmptyNearby.setVisibility(View.VISIBLE);

            String text = "Nothing to show here. Click here to select a location.";
            SpannableString spannableString = new SpannableString(text);
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    showLocationSelectionDialog();
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(getResources().getColor(android.R.color.holo_blue_dark));
                    ds.setUnderlineText(false);
                }
            };
            int start = text.indexOf("Click here");
            int end = start + "Click here".length();
            spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            textViewEmptyNearby.setText(spannableString);
            textViewEmptyNearby.setMovementMethod(LinkMovementMethod.getInstance());
        } else {
            recyclerViewNearby.setVisibility(View.VISIBLE);
            textViewEmptyNearby.setVisibility(View.GONE);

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
            nearbyAdapter.setSavedEventIds(savedEventIds);
            recyclerViewNearby.setAdapter(nearbyAdapter);
        }

        if (upcomingAdapter == null) {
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
        }

        upcomingAdapter.setSavedEventIds(savedEventIds);
    }

    /**
     * Handles options item selection.
     *
     * @param item The menu item that was selected
     * @return true if the item was handled, false otherwise
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Handles navigation item selection from the bottom navigation view.
     *
     * @param item The menu item that was selected
     * @return true if the item was handled, false otherwise
     */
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