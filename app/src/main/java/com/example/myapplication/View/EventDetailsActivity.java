package com.example.myapplication.View;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapplication.R;
import com.example.myapplication.Model.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    private TextView textViewName, textViewDate, textViewLocation, textViewDescription;
    private Event event;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        textViewName = findViewById(R.id.textViewEventName);
        textViewDate = findViewById(R.id.textViewDate);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewDescription = findViewById(R.id.textViewEventDescription);

        event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            textViewName.setText(event.getName());
            textViewDate.setText(dateFormat.format(event.getDate()));
            textViewLocation.setText(event.getLocation());
            textViewDescription.setText(event.getDescription());
        }

        textViewDate.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailsActivity.this, CreateReminderActivity.class);
            intent.putExtra("event", event);
            startActivity(intent);
        });

        textViewLocation.setOnClickListener(v -> {
            String location = event.getLocation();
            String uri = "geo:0,0?q=" + Uri.encode(location);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(EventDetailsActivity.this, "Google Maps not installed", Toast.LENGTH_SHORT).show();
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

    public void onViewCompaniesClick(View view) {
        Intent intent = new Intent(EventDetailsActivity.this, CompanyListActivity.class);
        intent.putStringArrayListExtra("companies", new ArrayList<>(event.getCompanies()));
        intent.putExtra("eventName", event.getName());
        startActivity(intent);
    }
}