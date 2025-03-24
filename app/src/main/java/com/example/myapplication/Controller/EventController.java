package com.example.myapplication.Controller;

import android.content.Context;
import com.example.myapplication.Utils.JsonUtil;
import com.example.myapplication.Model.Event;
import org.json.JSONException;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Controller class for managing event data.
 * This class handles loading event data from a JSON file and provides various methods to access and filter events.
 */
public class EventController {
    private List<Event> events;
    private Context context;

    /**
     * Constructs an EventController instance.
     *
     * @param context The application context used to access assets.
     */
    public EventController(Context context) {
        this.context = context;
        loadEvents();
    }

    /**
     * Loads event data from a JSON file located in the assets directory.
     * The JSON file is expected to be named "events.json".
     *
     * This method reads the JSON file, parses it, and populates the events list.
     * If an error occurs during reading or parsing, it prints the stack trace.
     */
    private void loadEvents() {
        try {
            String json = JsonUtil.readAssetFile(context, "events.json");
            events = JsonUtil.parseEvents(json);
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the list of all events.
     *
     * @return A list of Event objects.
     */
    public List<Event> getAllEvents() {
        return events;
    }

    /**
     * Retrieves the list of upcoming events.
     * An event is considered upcoming if its date is after the current date.
     *
     * @return A list of upcoming Event objects.
     */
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

    /**
     * Retrieves the list of events near a specified location.
     *
     * @param userLocation The location to search for nearby events.
     * @return A list of Event objects whose location contains the specified userLocation.
     */
    public List<Event> getEventsNearby(String userLocation) {
        List<Event> nearbyEvents = new ArrayList<>();
        for (Event event : events) {
            if (event.getLocation().contains(userLocation)) {
                nearbyEvents.add(event);
            }
        }
        return nearbyEvents;
    }

    /**
     * Searches for events based on various criteria.
     *
     * @param query The search query to match against event names.
     * @param location The location to filter events by.
     * @param company The company to filter events by.
     * @param startDate The start date to filter events by (inclusive).
     * @param endDate The end date to filter events by (inclusive).
     * @return A list of Event objects that match the specified criteria.
     */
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

    /**
     * Retrieves an event by its ID.
     *
     * @param id The ID of the event to find.
     * @return The Event object if found, otherwise null.
     */
    public Event getEventById(String id) {
        for (Event event : events) {
            if (event.getId().equals(id)) {
                return event;
            }
        }
        return null;
    }
}