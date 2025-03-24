package com.example.myapplication.Model;

/**
 * Represents a user with details such as name, about me, and interests.
 */
public class User {
    private String uid;
    private String name;
    private String aboutMe;
    private String interests;

    /**
     * Default constructor required for Firestore deserialization.
     */
    public User() {}

    /**
     * Constructs a User instance with the specified details.
     *
     * @param uid The unique identifier of the user.
     * @param name The name of the user.
     * @param aboutMe A brief description about the user.
     * @param interests The interests of the user.
     */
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