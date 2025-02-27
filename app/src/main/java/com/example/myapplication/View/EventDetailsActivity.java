package com.example.myapplication.View;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.CompanyController;
import com.example.myapplication.Model.Company;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.CompanyAdapter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class EventDetailsActivity extends AppCompatActivity {
    private TextView textViewName, textViewDescription, textViewDate, textViewLocation, textViewSeeAllCompanies;
    private RecyclerView recyclerViewCompanies;
    private Button buttonShare, buttonSetReminder, buttonSaveNotes;
    private EditText editTextNotes;
    private Event event;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = getSharedPreferences("EventNotes", MODE_PRIVATE);
        event = (Event) getIntent().getSerializableExtra("event");
        if (event != null) {
            textViewName = findViewById(R.id.textViewName);
            textViewDescription = findViewById(R.id.textViewDescription);
            textViewDate = findViewById(R.id.textViewDate);
            textViewLocation = findViewById(R.id.textViewLocation);
            recyclerViewCompanies = findViewById(R.id.recyclerViewCompanies);
            buttonShare = findViewById(R.id.buttonShare);
            buttonSetReminder = findViewById(R.id.buttonSetReminder);
            buttonSaveNotes = findViewById(R.id.buttonSaveNotes);
            editTextNotes = findViewById(R.id.editTextNotes);
            textViewSeeAllCompanies = findViewById(R.id.textViewSeeAllCompanies);

            textViewName.setText(event.getName());
            textViewDescription.setText(event.getDescription());
            textViewDate.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(event.getDate()));
            textViewLocation.setText(event.getLocation());

            CompanyAdapter adapter = new CompanyAdapter(event.getCompanies(), companyName -> {
                CompanyController companyController = new CompanyController(EventDetailsActivity.this);
                Company company = companyController.getCompanyByName(companyName);
                if (company != null) {
                    Intent intent = new Intent(EventDetailsActivity.this, CompanyDetailsActivity.class);
                    intent.putExtra("company", company);
                    startActivity(intent);
                } else {
                    Toast.makeText(EventDetailsActivity.this, "Company details not found", Toast.LENGTH_SHORT).show();
                }
            });
            recyclerViewCompanies.setLayoutManager(new LinearLayoutManager(this));
            recyclerViewCompanies.setAdapter(adapter);

            String savedNotes = prefs.getString(event.getId(), "");
            editTextNotes.setText(savedNotes);

            buttonShare.setOnClickListener(v -> {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this event!");
                shareIntent.putExtra(Intent.EXTRA_TEXT, event.getName() + " on " +
                        new SimpleDateFormat("dd/MM/yyyy").format(event.getDate()) +
                        " at " + event.getLocation());
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            });

            buttonSetReminder.setOnClickListener(v -> {
                Intent intent = new Intent(EventDetailsActivity.this, CreateReminderActivity.class);
                intent.putExtra("event", event);
                startActivity(intent);
            });

            buttonSaveNotes.setOnClickListener(v -> {
                String notes = editTextNotes.getText().toString().trim();
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(event.getId(), notes);
                editor.apply();
                Toast.makeText(this, "Notes saved", Toast.LENGTH_SHORT).show();
            });

            textViewSeeAllCompanies.setOnClickListener(v -> {
                Intent intent = new Intent(EventDetailsActivity.this, CompanyListActivity.class);
                intent.putStringArrayListExtra("companies", new ArrayList<>(event.getCompanies()));
                intent.putExtra("eventName", event.getName());
                startActivity(intent);
            });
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
}