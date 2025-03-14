package com.example.myapplication.Controller;

import android.content.Context;
import com.example.myapplication.Model.Event;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class EventController {
    private List<Event> events;
    private Context context;

    public EventController(Context context) {
        this.context = context;
        loadEvents();
    }

    private void loadEvents() {
        events = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(context.getAssets().open("events.json")));
            StringBuilder jsonString = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }
            reader.close();

            JSONArray jsonArray = new JSONArray(jsonString.toString());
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
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    public List<Event> getAllEvents() {
        return events;
    }

    public List<Event> getUpcomingEvents() {
        List<Event> upcomingEvents = new ArrayList<>();
        Date now = new Date();
        for (Event event : events) {
            if (event.hasValidDate() && event.getDate().after(now)) {
                upcomingEvents.add(event);
            }
        }
        return upcomingEvents;
    }

    public List<Event> getEventsNearby(String userLocation) {
        List<Event> nearbyEvents = new ArrayList<>();
        for (Event event : events) {
            if (event.getLocation().contains(userLocation)) {
                nearbyEvents.add(event);
            }
        }
        return nearbyEvents;
    }

    public List<Event> searchEvents(String query, String location, String company, String startDate, String endDate) {
        List<Event> results = new ArrayList<>();
        for (Event event : events) {
            boolean matchesQuery = query.isEmpty() || event.getName().toLowerCase().contains(query.toLowerCase());
            boolean matchesLocation = location.isEmpty() || event.getLocation().toLowerCase().contains(location.toLowerCase());
            boolean matchesCompany = company.isEmpty() || event.getCompanies().stream().anyMatch(c -> c.toLowerCase().contains(company.toLowerCase()));

            boolean matchesDate = true;
            if (!startDate.isEmpty() || !endDate.isEmpty()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date eventDate = event.getDate();

                try {
                    Date start = startDate.isEmpty() ? null : dateFormat.parse(startDate);
                    Date end = endDate.isEmpty() ? null : dateFormat.parse(endDate);

                    if (start != null && eventDate.before(start)) {
                        matchesDate = false;
                    }
                    if (end != null && eventDate.after(end)) {
                        matchesDate = false;
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }

            if (matchesQuery && matchesLocation && matchesCompany && matchesDate) {
                results.add(event);
            }
        }
        return results;
    }

    public Event getEventById(String id) {
        for (Event event : events) {
            if (event.getId().equals(id)) {
                return event;
            }
        }
        return null;
    }
}