package com.example.myapplication.Model;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Event implements Serializable {
    private String id;
    private String name;
    private String description;
    private Date date;
    private String location;
    private List<String> companies;
    private transient SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());

    public Event() {}

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Date getDate() { return date; }
    public String getLocation() { return location; }
    public List<String> getCompanies() { return companies; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setCompanies(List<String> companies) { this.companies = companies; }

    public void setDate(String date) {
        try {
            this.date = dateFormat.parse(date);
            if (this.date == null) {
                System.err.println("Failed to parse date: " + date);
            }
        } catch (ParseException e) {
            System.err.println("Date parsing error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean hasValidDate() {
        return this.date != null;
    }
}