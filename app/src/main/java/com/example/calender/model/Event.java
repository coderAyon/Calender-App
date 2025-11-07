package com.example.calender.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;
import io.realm.annotations.Required;
import java.util.UUID;

@RealmClass
public class Event extends RealmObject {
    @PrimaryKey
    private String id = UUID.randomUUID().toString();
    
    @Required
    private String title = "";
    private String description = "";
    private long eventDateTime; // timestamp

    // Required empty constructor
    public Event() {}

    public Event(String title, String description, long eventDateTime) {
        this.title = title;
        this.description = description;
        this.eventDateTime = eventDateTime;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getEventDateTime() {
        return eventDateTime;
    }

    public void setEventDateTime(long eventDateTime) {
        this.eventDateTime = eventDateTime;
    }
}
