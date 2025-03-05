package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.Model.Event;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {
    private TextView textViewEventName, textViewEventDescription, textViewEventDate, textViewEventLocation, textViewEventCompanies;
    private Button buttonCreateReminder, buttonViewCompanies;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    private EditText editTextNotes;
    private Button buttonSaveNotes;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textViewEventName = findViewById(R.id.textViewEventName);
        textViewEventDescription = findViewById(R.id.textViewEventDescription);
        textViewEventDate = findViewById(R.id.textViewEventDate);
        textViewEventLocation = findViewById(R.id.textViewEventLocation);
        textViewEventCompanies = findViewById(R.id.textViewEventCompanies);
        buttonCreateReminder = findViewById(R.id.buttonCreateReminder);
        buttonViewCompanies = findViewById(R.id.buttonViewCompanies);
        editTextNotes = findViewById(R.id.editTextNotes);
        buttonSaveNotes = findViewById(R.id.buttonSaveNotes);
        prefs = getSharedPreferences("EventNotes", MODE_PRIVATE);

        Event event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            textViewEventName.setText(event.getName());
            textViewEventDescription.setText("Description: " + event.getDescription());
            textViewEventDate.setText("Date: " + dateFormat.format(event.getDate()));
            textViewEventLocation.setText("Location: " + event.getLocation());
            textViewEventCompanies.setText("Companies: " + String.join(", ", event.getCompanies()));
            String notes = prefs.getString(event.getId(), "");
            editTextNotes.setText(notes);

            buttonSaveNotes.setOnClickListener(v -> {
                String notesText = editTextNotes.getText().toString();
                prefs.edit().putString(event.getId(), notesText).apply();
                Toast.makeText(this, "Notes saved", Toast.LENGTH_SHORT).show();
            });
        }

        buttonCreateReminder.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailsActivity.this, CreateReminderActivity.class);
            intent.putExtra("event", event);
            startActivity(intent);
        });

        buttonViewCompanies.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailsActivity.this, CompanyListActivity.class);
            intent.putExtra("eventName", event.getName());
            intent.putStringArrayListExtra("companies", new ArrayList<>(event.getCompanies()));
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}