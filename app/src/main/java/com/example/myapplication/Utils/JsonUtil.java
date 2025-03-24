package com.example.myapplication.Utils;

import android.content.Context;
import com.example.myapplication.Model.Company;
import com.example.myapplication.Model.Event;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for JSON operations.
 * Provides methods to read JSON files from assets and parse them into model objects.
 */
public class JsonUtil {
    /**
     * Reads a file from the assets directory and returns its content as a string.
     *
     * @param context The application context.
     * @param fileName The name of the file to read.
     * @return The content of the file as a string.
     * @throws IOException If an error occurs while reading the file.
     */
    public static String readAssetFile(Context context, String fileName) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(context.getAssets().open(fileName)));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            stringBuilder.append(line);
        }
        bufferedReader.close();
        return stringBuilder.toString();
    }

    /**
     * Parses a JSON string into a list of Company objects.
     *
     * @param json The JSON string to parse.
     * @return A list of Company objects.
     * @throws JSONException If the JSON is malformed or missing required fields.
     */
    public static List<Company> parseCompanies(String json) throws JSONException {
        List<Company> companies = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(json);
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            Company company = new Company(
                    jsonObject.getString("id"),
                    jsonObject.getString("name"),
                    jsonObject.getString("description"),
                    jsonObject.getString("field"),
                    jsonObject.getString("applicationRequirements"),
                    jsonObject.getString("headquarters"),
                    jsonObject.getString("founded"),
                    jsonObject.getString("employees"),
                    jsonObject.getString("brief"),
                    jsonObject.getString("history"),
                    jsonObject.getString("companyFunctions"),
                    jsonObject.getString("website")
            );
            companies.add(company);
        }
        return companies;
    }

    /**
     * Parses a JSON string into a list of Event objects.
     *
     * @param json The JSON string to parse.
     * @return A list of Event objects.
     * @throws JSONException If the JSON is malformed or missing required fields.
     */
    public static List<Event> parseEvents(String json) throws JSONException {
        List<Event> events = new ArrayList<>();
        JSONArray jsonArray = new JSONArray(json);
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonEvent = jsonArray.getJSONObject(i);
            Event event = new Event();
            event.setId(jsonEvent.getString("id"));
            event.setName(jsonEvent.getString("name"));
            event.setDescription(jsonEvent.getString("description"));
            event.setDate(jsonEvent.getString("date"));
            event.setLocation(jsonEvent.getString("location"));
            JSONArray companiesArray = jsonEvent.getJSONArray("companies");
            List<String> companies = new ArrayList<>();
            for (int j = 0; j < companiesArray.length(); j++) {
                companies.add(companiesArray.getString(j));
            }
            event.setCompanies(companies);
            events.add(event);
        }
        return events;
    }
}