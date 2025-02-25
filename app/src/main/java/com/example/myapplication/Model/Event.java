package com.example.myapplication.Model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Event implements Serializable {
    private String id;
    private String name;
    private String description;
    private Date date;
    private String location;
    private List<String> companies;

    public Event(String id, String name, String description, Date date, String location, List<String> companies) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.date = date;
        this.location = location;
        this.companies = companies;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Date getDate() { return date; }
    public String getLocation() { return location; }
    public List<String> getCompanies() { return companies; }
}