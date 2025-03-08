package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Controller.UserController;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class EventSearchActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {
    private EventController eventController;
    private EditText editTextSearch;
    private Button buttonFilters;
    private RecyclerView recyclerViewResults;
    private EventAdapter adapter;
    private BottomNavigationView bottomNavigationView;
    private String locationFilter = "";
    private String companyFilter = "";
    private LinearLayout filtersLayout;
    private boolean filtersVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Event Search");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        eventController = new EventController(this);
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonFilters = findViewById(R.id.buttonFilters);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_search);

        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));

        List<Event> allEvents = eventController.getAllEvents();
        adapter = new EventAdapter(allEvents, R.layout.item_event_dashboard);
        adapter.setOnSaveClickListener((event, imageView, position) -> new UserController().saveEvent(event.getId(),
                new UserController.SaveEventCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(EventSearchActivity.this, "Event saved", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(EventSearchActivity.this, "Failed to save event: " + error, Toast.LENGTH_SHORT).show();
                    }
                }));
        recyclerViewResults.setAdapter(adapter);

        buttonFilters.setOnClickListener(v -> showFilterDialog());

        filtersLayout = findViewById(R.id.filtersLayout);

        buttonFilters.setOnClickListener(v -> {
            filtersVisible = !filtersVisible;
            filtersLayout.setVisibility(filtersVisible ? View.VISIBLE : View.GONE);
        });

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchEvents(s.toString(), locationFilter, companyFilter);
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchEvents(
                        s.toString(),
                        ((EditText) findViewById(R.id.editTextLocationFilter)).getText().toString(),
                        ((EditText) findViewById(R.id.editTextCompanyFilter)).getText().toString()
                );
            }
        });
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Filters");

        View view = getLayoutInflater().inflate(R.layout.dialog_filters, null);
        EditText editTextLocation = view.findViewById(R.id.editTextLocation);
        EditText editTextCompany = view.findViewById(R.id.editTextCompany);

        editTextLocation.setText(locationFilter);
        editTextCompany.setText(companyFilter);

        builder.setView(view);
        builder.setPositiveButton("Apply", (dialog, which) -> {
            locationFilter = editTextLocation.getText().toString().trim();
            companyFilter = editTextCompany.getText().toString().trim();
            searchEvents(editTextSearch.getText().toString(), locationFilter, companyFilter);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void searchEvents(String query, String location, String company) {
        List<Event> results = eventController.searchEvents(query, location, company);
        adapter = new EventAdapter(results, R.layout.item_event_dashboard);
        adapter.setOnSaveClickListener((event, imageView, position) -> new UserController().saveEvent(event.getId(),
                new UserController.SaveEventCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(EventSearchActivity.this, "Event saved", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(EventSearchActivity.this, "Failed to save event: " + error, Toast.LENGTH_SHORT).show();
                    }
                }));
        recyclerViewResults.setAdapter(adapter);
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