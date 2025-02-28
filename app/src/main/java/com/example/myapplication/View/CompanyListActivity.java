package com.example.myapplication.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.Controller.CompanyController;
import com.example.myapplication.Model.Company;
import com.example.myapplication.View.Adapters.CompanyAdapter;
import java.util.ArrayList;
import java.util.List;

public class CompanyListActivity extends AppCompatActivity {
    private RecyclerView recyclerViewCompanies;
    private CompanyAdapter adapter;
    private CompanyController companyController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Companies at " + getIntent().getStringExtra("eventName"));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerViewCompanies = findViewById(R.id.recyclerViewCompanies);
        recyclerViewCompanies.setLayoutManager(new LinearLayoutManager(this));

        companyController = new CompanyController(this);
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}