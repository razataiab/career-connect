package com.example.myapplication.View;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.CompanyController;
import com.example.myapplication.Model.Company;
import com.example.myapplication.View.Adapters.CompanyAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity for displaying a list of companies.
 * This activity presents companies in a RecyclerView and includes navigation options via a toolbar and bottom navigation.
 */
public class CompanyListActivity extends AppCompatActivity {
    private RecyclerView recyclerViewCompanies;
    private CompanyAdapter adapter;
    private CompanyController companyController;

    /**
     * Called when the activity is first created.
     * Initializes UI components, configures the toolbar and bottom navigation, and loads company data from the intent.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the most recent data supplied in onSaveInstanceState(Bundle).
     *                           Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_list);
        recyclerViewCompanies = findViewById(R.id.recyclerViewCompanies);
        recyclerViewCompanies.setLayoutManager(new LinearLayoutManager(this));

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.white));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Configure the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Companies");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setTitleTextColor(getResources().getColor(R.color.black));
        Drawable backIcon = ContextCompat.getDrawable(this, R.drawable.arrow_left);
        backIcon.setTint(getResources().getColor(R.color.black));
        toolbar.setNavigationIcon(backIcon);
        toolbar.setBackgroundColor(getResources().getColor(R.color.white));

        // Set up bottom navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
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
        });

        companyController = new CompanyController(this);
        // Load companies based on names provided in the intent
        List<String> companyNames = getIntent().getStringArrayListExtra("companies");
        List<Company> companies = new ArrayList<>();

        if (companyNames != null) {
            for (String name : companyNames) {
                Company company = companyController.getCompanyByName(name);
                if (company != null) {
                    companies.add(company);
                }
            }
        }

        adapter = new CompanyAdapter(companies, company -> {
            Intent intent = new Intent(CompanyListActivity.this, CompanyDetailsActivity.class);
            intent.putExtra("company", company);
            startActivity(intent);
        });
        recyclerViewCompanies.setAdapter(adapter);
    }

    /**
     * Handles selection of options menu items.
     * Processes the back button press in the toolbar to finish the activity.
     *
     * @param item The menu item that was selected.
     * @return true if the event was handled, false to allow further processing.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}