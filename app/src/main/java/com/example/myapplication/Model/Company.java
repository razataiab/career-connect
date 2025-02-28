package com.example.myapplication.Model;

import java.io.Serializable;

public class Company implements Serializable {
    private String id;
    private String name;
    private String description;
    private String field;
    private String applicationRequirements;
    private String headquarters;

    public Company(String id,
     String name,
     String description,
     String field,
     String applicationRequirements,
     String headquarters)
    {
        this.id = id;
        this.name = name;
        this.headquarters = headquarters;
        this.field = field;
        this.description = description;
        this.applicationRequirements = applicationRequirements;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
    public String getApplicationRequirements() { return applicationRequirements; }
    public void setApplicationRequirements(String applicationRequirements) { this.applicationRequirements = applicationRequirements; }
    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }
}