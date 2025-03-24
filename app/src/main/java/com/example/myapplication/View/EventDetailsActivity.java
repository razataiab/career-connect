package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;
import com.example.myapplication.Model.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    private TextView textViewName, textViewFormattedDate, textViewDayAndTime, textViewLocationName,
            textViewAddress, textViewDescription, textViewCompanyCount, textViewSeeAll;
    private ConstraintLayout dateSection, locationSection;
    private Event event;
    private EditText notesEditText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));


        // Initialize views
        textViewName = findViewById(R.id.textViewEventName);
        textViewFormattedDate = findViewById(R.id.textViewFormattedDate);
        textViewDayAndTime = findViewById(R.id.textViewDayAndTime);
        textViewLocationName = findViewById(R.id.textViewLocationName);
        textViewAddress = findViewById(R.id.textViewAddress);
        textViewDescription = findViewById(R.id.textViewEventDescription);
        dateSection = findViewById(R.id.dateSection);
        locationSection = findViewById(R.id.locationSection);

        TextView textViewCompanyCountNew = findViewById(R.id.textViewCompanyCountNew);
        TextView textViewSeeAllNew = findViewById(R.id.textViewSeeAllNew);

        // Get event data
        event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            textViewName.setText(event.getName());

            // Format date with ordinal suffix
            Date eventDate = event.getDate();
            textViewFormattedDate.setText(getFormattedDate(eventDate));
            SimpleDateFormat dayTimeFormat = new SimpleDateFormat("EEEE, HH:mm", Locale.getDefault());
            textViewDayAndTime.setText(dayTimeFormat.format(eventDate));

            // Location (using same value for name and address due to JSON limitation)
            textViewLocationName.setText(event.getLocation());
            textViewAddress.setText(event.getLocation());

            // Description
            textViewDescription.setText(event.getDescription());

            // Company count
            textViewCompanyCountNew.setText(String.valueOf(event.getCompanies().size()) + " Companies are Attending");
        }

        // Date section click listener
        dateSection.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailsActivity.this, CreateReminderActivity.class);
            intent.putExtra("event", event);
            startActivity(intent);
        });

        // Location section click listener
        locationSection.setOnClickListener(v -> {
            String location = event.getLocation();

            // Check if location is in coordinate format
            if (location.contains(",")) {
                try {
                    String[] parts = location.split(",");
                    double latitude = Double.parseDouble(parts[0].trim());
                    double longitude = Double.parseDouble(parts[1].trim());

                    String uri = "geo:" + latitude + "," + longitude;
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    mapIntent.setPackage("com.google.android.apps.maps");

                    if (mapIntent.resolveActivity(getPackageManager()) != null) {
                        startActivity(mapIntent);
                    } else {
                        Toast.makeText(EventDetailsActivity.this, "Google Maps not installed", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    // If not valid coordinates, fall back to search
                    openMapsSearch(location);
                }
            } else {
                openMapsSearch(location);
            }
        });

        // See All click listener
        textViewSeeAllNew.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailsActivity.this, CompanyListActivity.class);
            intent.putStringArrayListExtra("companies", new ArrayList<>(event.getCompanies()));
            intent.putExtra("eventName", event.getName());
            startActivity(intent);
        });

        notesEditText = findViewById(R.id.editTextNotes);
        String eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) eventId = "default_event"; // Fallback
        prefs = getSharedPreferences("notes", MODE_PRIVATE);
        String savedNotes = prefs.getString(eventId, "");
        notesEditText.setText(savedNotes);

        String finalEventId = eventId;
        notesEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                prefs.edit().putString(finalEventId, s.toString()).apply();
            }
        });
    }

    private void openMapsSearch(String location) {
        String uri = "geo:0,0?q=" + Uri.encode(location);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(EventDetailsActivity.this, "Google Maps not installed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Helper method to format date with ordinal suffix (e.g., "15th December 2025")
    private String getFormattedDate(Date date) {
        SimpleDateFormat dayFormat = new SimpleDateFormat("d", Locale.getDefault());
        String day = dayFormat.format(date);
        int dayNum = Integer.parseInt(day);
        String suffix;
        if (dayNum % 10 == 1 && dayNum != 11) {
            suffix = "st";
        } else if (dayNum % 10 == 2 && dayNum != 12) {
            suffix = "nd";
        } else if (dayNum % 10 == 3 && dayNum != 13) {
            suffix = "rd";
        } else {
            suffix = "th";
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("d'" + suffix + "' MMMM yyyy", Locale.getDefault());
        return dateFormat.format(date);
    }
}