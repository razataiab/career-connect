package com.example.myapplication.Model;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents a reminder with details such as name, date, location, and time.
 * This class is serializable and can be used with Firestore.
 */
public class Reminder implements Serializable {
    private String id;
    private String name;
    private long date;
    private String location;
    private String time;

    /**
     * Default constructor for Firestore.
     */
    public Reminder() {
        // Default constructor for Firestore
    }

    /**
     * Constructs a Reminder instance with the specified details.
     *
     * @param id The unique identifier of the reminder.
     * @param name The name of the reminder.
     * @param date The date of the reminder in milliseconds.
     * @param location The location of the reminder.
     * @param time The time of the reminder.
     */
    public Reminder(String id, String name, long date, String location, String time) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.time = time;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}