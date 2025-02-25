package com.example.myapplication.Controller;

import android.content.Context;
import com.example.myapplication.Model.Event;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventController {
    private Context context;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());

    public EventController(Context context) {
        this.context = context;
    }

    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        try {
            String json = readAssetFile("events.json");
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String id = jsonObject.getString("id");
                String name = jsonObject.getString("name");
                String description = jsonObject.getString("description");
                String dateStr = jsonObject.getString("date");
                Date date = dateFormat.parse(dateStr);
                String location = jsonObject.getString("location");
                JSONArray companiesArray = jsonObject.getJSONArray("companies");
                List<String> companies = new ArrayList<>();
                for (int j = 0; j < companiesArray.length(); j++) {
                    companies.add(companiesArray.getString(j));
                }
                Event event = new Event(id, name, description, date, location, companies);
                events.add(event);
            }
        } catch (IOException | JSONException | ParseException e) {
            e.printStackTrace();
        }
        return events;
    }

    public List<Event> getUpcomingEvents() {
        // Implement logic to filter upcoming events based on date
        List<Event> allEvents = getAllEvents();
        List<Event> upcoming = new ArrayList<>();
        Date now = new Date();
        for (Event event : allEvents) {
            if (event.getDate().after(now)) {
                upcoming.add(event);
            }
        }
        return upcoming;
    }

    public List<Event> getEventsNearby(String userLocation) {
        // Implement logic to filter nearby events based on location
        // For simplicity, returning all events for now
        return getAllEvents();
    }

    public List<Event> searchEvents(String query, String location, String company) {
        List<Event> allEvents = getAllEvents();
        List<Event> filtered = new ArrayList<>();
        for (Event event : allEvents) {
            boolean matches = true;
            if (query != null && !query.isEmpty()) {
                if (!event.getName().toLowerCase().contains(query.toLowerCase()) &&
                        !event.getDescription().toLowerCase().contains(query.toLowerCase())) {
                    matches = false;
                }
            }
            if (location != null && !location.isEmpty()) {
                if (!event.getLocation().toLowerCase().contains(location.toLowerCase())) {
                    matches = false;
                }
            }
            if (company != null && !company.isEmpty()) {
                boolean companyMatch = false;
                for (String c : event.getCompanies()) {
                    if (c.toLowerCase().contains(company.toLowerCase())) {
                        companyMatch = true;
                        break;
                    }
                }
                if (!companyMatch) {
                    matches = false;
                }
            }
            if (matches) {
                filtered.add(event);
            }
        }
        return filtered;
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

    public List<Event> getEventsInNextTenDays() {
        List<Event> allEvents = getAllEvents();
        List<Event> upcoming = new ArrayList<>();
        Date now = new Date();
        long TEN_DAYS_IN_MILLIS = 10L * 24 * 60 * 60 * 1000; // 10 days in millis
        Date tenDaysLater = new Date(now.getTime() + TEN_DAYS_IN_MILLIS);
        for (Event event : allEvents) {
            if (event.getDate().after(now) && event.getDate().before(tenDaysLater)) {
                upcoming.add(event);
            }
        }
        return upcoming;
    }
}