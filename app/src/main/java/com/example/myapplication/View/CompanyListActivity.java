package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.CompanyController;
import com.example.myapplication.Model.Company;
import com.example.myapplication.View.Adapters.CompanyAdapter;
import java.util.List;

public class CompanyListActivity extends AppCompatActivity {
    private RecyclerView recyclerViewCompanies;
    private CompanyAdapter adapter;
    private List<String> companies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable back button

        String eventName = getIntent().getStringExtra("eventName");
        if (eventName != null) {
            setTitle("Companies for " + eventName);
        } else {
            setTitle("Companies");
        }

        recyclerViewCompanies = findViewById(R.id.recyclerViewCompanies);
        recyclerViewCompanies.setLayoutManager(new LinearLayoutManager(this));

        companies = getIntent().getStringArrayListExtra("companies");
        if (companies != null) {
            adapter = new CompanyAdapter(companies, companyName -> {
                CompanyController companyController = new CompanyController(this);
                Company company = companyController.getCompanyByName(companyName);
                if (company != null) {
                    Intent intent = new Intent(CompanyListActivity.this, CompanyDetailsActivity.class);
                    intent.putExtra("company", company);
                    startActivity(intent);
                } else {
                    Toast.makeText(CompanyListActivity.this, "Company details not found", Toast.LENGTH_SHORT).show();
                }
            });
            recyclerViewCompanies.setAdapter(adapter);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Go back to EventDetailsActivity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}