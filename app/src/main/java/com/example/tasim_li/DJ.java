package com.example.tasim_li;

import java.util.ArrayList;
import java.util.List;

public class DJ {
    private String name;
    private String genre;
    private String location;
    private String bio;
    private float rating;
    private List<String> schedule;
    private List<String> feedback;

    public DJ(String name, String genre, String location, String bio, float rating) {
        this.name = name;
        this.genre = genre;
        this.location = location;
        this.bio = bio;
        this.rating = rating;
        this.schedule = new ArrayList<>();
        this.feedback = new ArrayList<>();
    }

    public String getName() { return name; }
    public String getGenre() { return genre; }
    public String getLocation() { return location; }
    public String getBio() { return bio; }
    public float getRating() { return rating; }
    public List<String> getSchedule() { return schedule; }
    public List<String> getFeedback() { return feedback; }

    public void addScheduleItem(String item) { this.schedule.add(item); }
    public void addFeedback(String comment) { this.feedback.add(comment); }
}
