package com.example.myapplication.Model;

import java.io.Serializable;

/**
 * Represents a company with various details such as name, description, field, etc.
 * This class is serializable.
 */
public class Company implements Serializable {
    private String id;
    private String name;
    private String description;
    private String field;
    private String applicationRequirements;
    private String headquarters;
    private String founded;
    private String employees;
    private String brief;
    private String history;
    private String companyFunctions;
    private String website;

    /**
     * Constructs a Company instance with the specified details.
     *
     * @param id The unique identifier of the company.
     * @param name The name of the company.
     * @param description A description of the company.
     * @param field The field or industry of the company.
     * @param applicationRequirements Requirements for applying to the company.
     * @param headquarters The location of the company's headquarters.
     * @param founded The founding date or year of the company.
     * @param employees The number of employees in the company.
     * @param brief A brief overview of the company.
     * @param history The history of the company.
     * @param companyFunctions The functions or services provided by the company.
     * @param website The company's website URL.
     */
    public Company(String id, String name, String description, String field, String applicationRequirements,
                   String headquarters, String founded, String employees, String brief, String history,
                   String companyFunctions, String website) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.field = field;
        this.applicationRequirements = applicationRequirements;
        this.headquarters = headquarters;
        this.founded = founded;
        this.employees = employees;
        this.brief = brief;
        this.history = history;
        this.companyFunctions = companyFunctions;
        this.website = website;
    }

    // Getters and setters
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
    public String getFounded() { return founded; }
    public void setFounded(String founded) { this.founded = founded; }
    public String getEmployees() { return employees; }
    public void setEmployees(String employees) { this.employees = employees; }
    public String getBrief() { return brief; }
    public void setBrief(String brief) { this.brief = brief; }
    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }
    public String getCompanyFunctions() { return companyFunctions; }
    public void setCompanyFunctions(String companyFunctions) { this.companyFunctions = companyFunctions; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
}