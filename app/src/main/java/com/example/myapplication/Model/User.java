package com.example.myapplication.Model;

public class User {
    private String uid;
    private String name;
    private String aboutMe;
    private String interests;

    public User() {}

    public User(String uid, String name, String aboutMe, String interests) {
        this.uid = uid;
        this.name = name;
        this.aboutMe = aboutMe;
        this.interests = interests;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAboutMe() { return aboutMe; }
    public void setAboutMe(String aboutMe) { this.aboutMe = aboutMe; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
}