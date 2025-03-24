package com.example.myapplication.Controller;

import android.content.Context;
import com.example.myapplication.Utils.JsonUtil;
import com.example.myapplication.Model.Company;
import org.json.JSONException;
import java.io.IOException;
import java.util.List;

/**
 * Controller class for managing company data.
 * This class handles loading company data from a JSON file and provides methods to access the company information.
 */
public class CompanyController {
    private Context context;
    private List<Company> companies;

    /**
     * Constructs a CompanyController instance.
     *
     * @param context The application context used to access assets.
     */
    public CompanyController(Context context) {
        this.context = context;
        loadCompanies();
    }

    /**
     * Loads company data from a JSON file located in the assets directory.
     * The JSON file is expected to be named "companies.json".
     *
     * This method reads the JSON file, parses it, and populates the companies list.
     * If an error occurs during reading or parsing, it prints the stack trace.
     */
    private void loadCompanies() {
        try {
            String json = JsonUtil.readAssetFile(context, "companies.json");
            companies = JsonUtil.parseCompanies(json);
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the list of all companies.
     *
     * @return A list of Company objects.
     */
    public List<Company> getAllCompanies() {
        return companies;
    }

    /**
     * Retrieves a company by its name.
     *
     * @param name The name of the company to find (case-insensitive).
     * @return The Company object if found, otherwise null.
     */
    public Company getCompanyByName(String name) {
        for (Company company : companies) {
            if (company.getName().equalsIgnoreCase(name)) {
                return company;
            }
        }
        return null;
    }
}