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
                String dateStr = jsonObject.getString("date");
                Date date = dateFormat.parse(dateStr);
                String location = jsonObject.getString("location");
                String company = jsonObject.getString("company");
                Event event = new Event(id, name, date, location, company);
                events.add(event);
            }
        } catch (IOException | JSONException | ParseException e) {
            e.printStackTrace();
        }
        return events;
    }

    public List<Event> getUpcomingEvents() {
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

    public List<Event> getEventsNearby(String location) {
        List<Event> allEvents = getAllEvents();
        List<Event> nearby = new ArrayList<>();
        for (Event event : allEvents) {
            if (event.getLocation().equalsIgnoreCase(location)) {
                nearby.add(event);
            }
        }
        return nearby;
    }

    public List<Event> getEventsInNextTenDays() {
        List<Event> allEvents = getAllEvents();
        List<Event> nextTenDays = new ArrayList<>();
        Date now = new Date();
        Date tenDaysLater = new Date(now.getTime() + 10 * 24 * 60 * 60 * 1000);
        for (Event event : allEvents) {
            Date eventDate = event.getDate();
            if (eventDate.after(now) && eventDate.before(tenDaysLater)) {
                nextTenDays.add(event);
            }
        }
        return nextTenDays;
    }

    public List<Event> searchEvents(String query, String location, String company) {
        List<Event> allEvents = getAllEvents();
        List<Event> filtered = new ArrayList<>();
        for (Event event : allEvents) {
            boolean matches = true;
            if (query != null && !query.isEmpty()) {
                if (!event.getName().toLowerCase().contains(query.toLowerCase()) &&
                        !event.getCompany().toLowerCase().contains(query.toLowerCase())) {
                    matches = false;
                }
            }
            if (location != null && !location.isEmpty()) {
                if (!event.getLocation().toLowerCase().contains(location.toLowerCase())) {
                    matches = false;
                }
            }
            if (company != null && !company.isEmpty()) {
                if (!event.getCompany().toLowerCase().contains(company.toLowerCase())) {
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
}