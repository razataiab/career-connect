package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.ReminderController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.Model.Reminder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CreateReminderActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private EditText editTextName, editTextDate, editTextLocation, editTextTime;
    private Button buttonSave;
    private BottomNavigationView bottomNavigationView;
    private ReminderController reminderController;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_reminder);

        editTextName = findViewById(R.id.editTextName);
        editTextDate = findViewById(R.id.editTextDate);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextTime = findViewById(R.id.editTextTime);
        buttonSave = findViewById(R.id.buttonSave);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        reminderController = new ReminderController();

        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_create_reminder);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Create Reminder");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        Event event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            editTextName.setText(event.getName());
            editTextDate.setText(dateFormat.format(event.getDate()));
            editTextLocation.setText(event.getLocation());
            editTextTime.setText(timeFormat.format(event.getDate()));
        }

        buttonSave.setOnClickListener(v -> saveReminder());
    }

    private void saveReminder() {
        String name = editTextName.getText().toString().trim();
        String dateStr = editTextDate.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String time = editTextTime.getText().toString().trim();

        if (name.isEmpty() || dateStr.isEmpty() || location.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Reminder reminder = new Reminder();

        try {
            Date parsedDate = dateFormat.parse(dateStr);
            reminder.setDate(parsedDate.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        reminder.setName(name);
        reminder.setLocation(location);
        reminder.setTime(time);

        reminderController.addReminder(reminder, new ReminderController.AddReminderCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(CreateReminderActivity.this, "Reminder saved", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(CreateReminderActivity.this, "Failed to save reminder: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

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