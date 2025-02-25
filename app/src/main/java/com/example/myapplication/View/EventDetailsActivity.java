package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.CompanyAdapter;
import java.text.SimpleDateFormat;

public class EventDetailsActivity extends AppCompatActivity {
    private TextView textViewName, textViewDescription, textViewDate, textViewLocation;
    private RecyclerView recyclerViewCompanies;
    private Button buttonShare, buttonSetReminder, buttonSaveNotes;
    private EditText editTextNotes;
    private Event event;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        // Initialize SharedPreferences for note persistence
        prefs = getSharedPreferences("EventNotes", MODE_PRIVATE);

        event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            // Bind UI elements
            textViewName = findViewById(R.id.textViewName);
            textViewDescription = findViewById(R.id.textViewDescription);
            textViewDate = findViewById(R.id.textViewDate);
            textViewLocation = findViewById(R.id.textViewLocation);
            recyclerViewCompanies = findViewById(R.id.recyclerViewCompanies);
            buttonShare = findViewById(R.id.buttonShare);
            buttonSetReminder = findViewById(R.id.buttonSetReminder);
            buttonSaveNotes = findViewById(R.id.buttonSaveNotes);
            editTextNotes = findViewById(R.id.editTextNotes);

            // Set event details
            textViewName.setText(event.getName());
            textViewDescription.setText(event.getDescription());
            textViewDate.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(event.getDate()));
            textViewLocation.setText(event.getLocation());

            // Set up companies RecyclerView
            CompanyAdapter adapter = new CompanyAdapter(event.getCompanies());
            recyclerViewCompanies.setLayoutManager(new LinearLayoutManager(this));
            recyclerViewCompanies.setAdapter(adapter);

            // Load existing notes
            String savedNotes = prefs.getString(event.getId(), "");
            editTextNotes.setText(savedNotes);

            // Share event functionality
            buttonShare.setOnClickListener(v -> {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this event!");
                shareIntent.putExtra(Intent.EXTRA_TEXT, event.getName() + " on " +
                        new SimpleDateFormat("dd/MM/yyyy").format(event.getDate()) +
                        " at " + event.getLocation());
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            });

            // Set reminder functionality
            buttonSetReminder.setOnClickListener(v -> {
                Intent intent = new Intent(EventDetailsActivity.this, CreateReminderActivity.class);
                intent.putExtra("event", event);
                startActivity(intent);
            });

            // Save notes functionality
            buttonSaveNotes.setOnClickListener(v -> {
                String notes = editTextNotes.getText().toString().trim();
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(event.getId(), notes);
                editor.apply();
                Toast.makeText(this, "Notes saved", Toast.LENGTH_SHORT).show();
            });
        }
    }
}