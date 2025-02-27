package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class EventSearchActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {
    private EventController eventController;
    private EditText editTextQuery, editTextLocation, editTextCompany;
    private Button buttonSearch;
    private RecyclerView recyclerViewResults;
    private EventAdapter adapter;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Search");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        eventController = new EventController(this);
        editTextQuery = findViewById(R.id.editTextQuery);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextCompany = findViewById(R.id.editTextCompany);
        buttonSearch = findViewById(R.id.buttonSearch);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_search);

        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));

        List<Event> allEvents = eventController.getAllEvents();
        adapter = new EventAdapter(allEvents);
        recyclerViewResults.setAdapter(adapter);

        buttonSearch.setOnClickListener(v -> {
            String query = editTextQuery.getText().toString().trim();
            String location = editTextLocation.getText().toString().trim();
            String company = editTextCompany.getText().toString().trim();
            List<Event> results = eventController.searchEvents(query, location, company);
            adapter = new EventAdapter(results);
            recyclerViewResults.setAdapter(adapter);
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
            startActivity(new Intent(EventSearchActivity.this, UserDashboardActivity.class));
            return true;
        } else if (itemId == R.id.navigation_search) {
            return true;
        } else if (itemId == R.id.navigation_create_reminder) {
            startActivity(new Intent(EventSearchActivity.this, CreateReminderActivity.class));
            return true;
        } else if (itemId == R.id.navigation_reminder_list) {
            startActivity(new Intent(EventSearchActivity.this, ReminderListActivity.class));
            return true;
        } else if (itemId == R.id.navigation_profile) {
            startActivity(new Intent(EventSearchActivity.this, ProfileActivity.class));
            return true;
        }

        return false;
    }
}