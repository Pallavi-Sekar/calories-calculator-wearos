package com.example.myapplication.data;

import java.util.Date;

/**
 * Immutable-like data model representing a single workout session.
 * Stores type, duration, timestamp, id, and computed calories.
 */
public class Workout {
    private String workoutType;
    private long duration; // in milliseconds
    private Date date;
    private int id;
    private double calories; // total calories burned for the session

    /** No-arg constructor required for JSON deserialization. */
    public Workout() {
        this.date = new Date();
    }

    /**
     * Creates a new workout with the provided type and duration (millis).
     * The date is initialized to "now"; id and calories are set later.
     */
    public Workout(String workoutType, long duration) {
        this.workoutType = workoutType;
        this.duration = duration;
        this.date = new Date();
    }

    public String getWorkoutType() {
        return workoutType;
    }

    public void setWorkoutType(String workoutType) {
        this.workoutType = workoutType;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Returns human-readable HH:mm:ss for UI display. */
    public String getFormattedDuration() {
        long totalSeconds = duration / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /** Returns a compact date/time string appropriate for small displays. */
    public String getFormattedDate() {
        return android.text.format.DateFormat.format("MMM dd, HH:mm", date).toString();
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }
}
