package com.example.myapplication.View;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Controller.UserController;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputLayout;
import com.example.myapplication.R;
import com.example.myapplication.Controller.EventController;
import com.example.myapplication.Model.Event;
import com.example.myapplication.View.Adapters.EventAdapter;
import java.util.List;

public class EventSearchActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {
    private EventController eventController;
    private EditText editTextSearch;
    private RecyclerView recyclerViewResults;
    private EventAdapter adapter;
    private BottomNavigationView bottomNavigationView;
    private String locationFilter = "";
    private String companyFilter = "";
    private String startDateFilter = "";
    private String endDateFilter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_search);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Search Events");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        eventController = new EventController(this);
        TextInputLayout searchLayout = findViewById(R.id.searchLayout);
        editTextSearch = findViewById(R.id.editTextSearch);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.navigation_search);

        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));

        List<Event> allEvents = eventController.getAllEvents();
        adapter = new EventAdapter(allEvents, R.layout.item_event);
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
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                searchEvents(s.toString(), locationFilter, companyFilter, startDateFilter, endDateFilter);
            }
        });

        // Set click listener for filter icon
        searchLayout.setEndIconOnClickListener(v -> showFilterDialog());
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_filters, null);
        builder.setView(view);

        EditText editTextStartDate = view.findViewById(R.id.editTextStartDate);
        EditText editTextEndDate = view.findViewById(R.id.editTextEndDate);
        EditText editTextLocation = view.findViewById(R.id.editTextLocation);
        TextView editTextCompany = view.findViewById(R.id.editTextCompany);
        Button buttonCancel = view.findViewById(R.id.buttonCancel);
        Button buttonApply = view.findViewById(R.id.buttonApply);

        // Set current filter values
        editTextStartDate.setText(startDateFilter);
        editTextEndDate.setText(endDateFilter);
        editTextLocation.setText(locationFilter);
        editTextCompany.setText(companyFilter);

        AlertDialog dialog = builder.create();

        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        buttonApply.setOnClickListener(v -> {
            startDateFilter = editTextStartDate.getText().toString();
            endDateFilter = editTextEndDate.getText().toString();
            locationFilter = editTextLocation.getText().toString();
            companyFilter = editTextCompany.getText().toString();
            searchEvents(editTextSearch.getText().toString(), locationFilter, companyFilter, startDateFilter, endDateFilter);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void searchEvents(String query, String location, String company, String startDate, String endDate) {
        List<Event> results = eventController.searchEvents(query, location, company, startDate, endDate);
        adapter = new EventAdapter(results, R.layout.item_event);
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