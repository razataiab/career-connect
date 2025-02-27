package com.example.myapplication.Model;

import java.io.Serializable;

public class Company implements Serializable {
    private String id;
    private String name;
    private String description;
    private String field;

    public Company(String id, String name, String description, String field) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.field = field;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getField() { return field; }
}