package com.example.myapplication.View;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.myapplication.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateReminderActivity extends AppCompatActivity {

    private Calendar selectedDateTime;
    private TextView textViewDate;
    private TextView textViewTime;
    private Toolbar toolbar;
    private Button buttonSave;
    private EditText editTextLocation;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_reminder);

        // Initialize views using findViewById
        toolbar = findViewById(R.id.toolbar);
        textViewDate = findViewById(R.id.textViewDate);
        textViewTime = findViewById(R.id.textViewTime);
        buttonSave = findViewById(R.id.buttonSave);
        editTextLocation = findViewById(R.id.editTextLocation);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Create Reminder");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));
        selectedDateTime = Calendar.getInstance();

        // Setup Bottom Navigation
        bottomNavigationView.setOnNavigationItemSelectedListener(this::onNavigationItemSelected);

        // Date Picker
        if (textViewDate != null) {
            textViewDate.setOnClickListener(v -> {
                Calendar currentDate = Calendar.getInstance();
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        this,
                        (view, year, month, dayOfMonth) -> {
                            selectedDateTime.set(year, month, dayOfMonth);
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                            textViewDate.setText(sdf.format(selectedDateTime.getTime()));
                        },
                        currentDate.get(Calendar.YEAR),
                        currentDate.get(Calendar.MONTH),
                        currentDate.get(Calendar.DAY_OF_MONTH)
                );
                datePickerDialog.show();
            });
        } else {
            // Add logging to check if textViewDate is null
            System.out.println("textViewDate is null");
        }

        // Time Picker
        if (textViewTime != null) {
            textViewTime.setOnClickListener(v -> {
                Calendar currentTime = Calendar.getInstance();
                TimePickerDialog timePickerDialog = new TimePickerDialog(
                        this,
                        (view, hourOfDay, minute) -> {
                            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                            selectedDateTime.set(Calendar.MINUTE, minute);
                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
                            textViewTime.setText(sdf.format(selectedDateTime.getTime()));
                        },
                        currentTime.get(Calendar.HOUR_OF_DAY),
                        currentTime.get(Calendar.MINUTE),
                        true // Use 24-hour format
                );
                timePickerDialog.show();
            });
        } else {
            // Add logging to check if textViewTime is null
            System.out.println("textViewTime is null");
        }

        buttonSave.setOnClickListener(v -> saveReminder());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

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
            startActivity(new Intent(this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return false;
    }

    private void saveReminder() {
        String location = editTextLocation.getText().toString().trim();
        if (textViewDate.getText().toString().equals("Select Date") ||
                textViewTime.getText().toString().equals("Select Time") ||
                location.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Rest of your existing code to save to calendar
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_CALENDAR}, 1);
            return;
        }

        ContentResolver cr = getContentResolver();
        ContentValues values = new ContentValues();
        values.put(CalendarContract.Events.DTSTART, selectedDateTime.getTimeInMillis());
        values.put(CalendarContract.Events.DTEND, selectedDateTime.getTimeInMillis() + 60 * 60 * 1000); // 1 hour duration
        values.put(CalendarContract.Events.TITLE, "Event Reminder");
        values.put(CalendarContract.Events.DESCRIPTION, "Location: " + location);
        values.put(CalendarContract.Events.CALENDAR_ID, 1); // Default calendar
        values.put(CalendarContract.Events.EVENT_TIMEZONE, Calendar.getInstance().getTimeZone().getID());

        cr.insert(CalendarContract.Events.CONTENT_URI, values);
        Toast.makeText(this, "Reminder saved to Google Calendar", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            saveReminder();
        }
    }
}