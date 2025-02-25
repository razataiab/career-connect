package com.example.myapplication.Model;

public class User {
    private String name;
    private String aboutMe;
    private String interests;

    public User() {
        // Default constructor for Firestore
    }

    public User(String name, String aboutMe, String interests) {
        this.name = name;
        this.aboutMe = aboutMe;
        this.interests = interests;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAboutMe() { return aboutMe; }
    public void setAboutMe(String aboutMe) { this.aboutMe = aboutMe; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
}