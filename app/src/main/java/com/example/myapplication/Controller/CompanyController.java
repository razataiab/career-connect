package com.example.myapplication.Controller;

import android.content.Context;
import com.example.myapplication.Model.Company;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CompanyController {
    private Context context;
    private List<Company> companies;

    public CompanyController(Context context) {
        this.context = context;
        loadCompanies();
    }

    private void loadCompanies() {
        companies = new ArrayList<>();
        try {
            String json = readAssetFile("companies.json");
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String id = jsonObject.getString("id");
                String name = jsonObject.getString("name");
                String description = jsonObject.getString("description");
                String field = jsonObject.getString("field");
                String applicationRequirements = jsonObject.getString("applicationRequirements");
                String headquarters = jsonObject.getString("headquarters");
                String founded = jsonObject.getString("founded");
                String employees = jsonObject.getString("employees");
                String brief = jsonObject.getString("brief");
                String history = jsonObject.getString("history");
                String companyFunctions = jsonObject.getString("companyFunctions");
                String website = jsonObject.getString("website");
                Company company = new Company(id, name, description, field, applicationRequirements, headquarters,
                        founded, employees, brief, history, companyFunctions, website);
                companies.add(company);
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    public List<Company> getAllCompanies() {
        return companies;
    }

    public Company getCompanyByName(String name) {
        for (Company company : companies) {
            if (company.getName().equalsIgnoreCase(name)) {
                return company;
            }
        }
        return null;
    }

    private String readAssetFile(String fileName) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        InputStream inputStream = context.getAssets().open(fileName);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            stringBuilder.append(line);
        }
        bufferedReader.close();
        return stringBuilder.toString();
    }
}