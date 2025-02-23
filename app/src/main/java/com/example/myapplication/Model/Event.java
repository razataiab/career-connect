package com.example.myapplication.Model;

import java.util.Date;

public class Event {
    private String id;
    private String name;
    private Date date;
    private String location;
    private String company;

    public Event(String id, String name, Date date, String location, String company) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.company = company;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Date getDate() { return date; }
    public String getLocation() { return location; }
    public String getCompany() { return company; }
}