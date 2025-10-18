package com.example.myapplication.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.myapplication.data.Workout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple SharedPreferences-backed repository for persisting {@code Workout} sessions.
 * Stored as a JSON array for simplicity; suitable for small datasets on Wear OS.
 */
public class WorkoutStorage {
    private static final String PREFS_NAME = "workout_storage";
    private static final String WORKOUTS_KEY = "workouts";
    private SharedPreferences prefs;
    private Gson gson;

    /** Creates a storage helper bound to the app's private preferences. */
    public WorkoutStorage(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    /** Appends a workout to the list and persists the updated collection. */
    public void saveWorkout(Workout workout) {
        List<Workout> workouts = getAllWorkouts();
        workout.setId(generateId(workouts));
        workouts.add(workout);
        saveWorkouts(workouts);
    }

    /** Returns all stored workouts; returns an empty list if none exist. */
    public List<Workout> getAllWorkouts() {
        String workoutsJson = prefs.getString(WORKOUTS_KEY, "");
        if (workoutsJson.isEmpty()) {
            return new ArrayList<>();
        }
        
        Type listType = new TypeToken<List<Workout>>(){}.getType();
        return gson.fromJson(workoutsJson, listType);
    }

    /** Deletes a workout by its identifier, if present. */
    public void deleteWorkout(int workoutId) {
        List<Workout> workouts = getAllWorkouts();
        workouts.removeIf(workout -> workout.getId() == workoutId);
        saveWorkouts(workouts);
    }

    /** Serializes and writes the current list to preferences. */
    private void saveWorkouts(List<Workout> workouts) {
        String workoutsJson = gson.toJson(workouts);
        prefs.edit().putString(WORKOUTS_KEY, workoutsJson).apply();
    }

    /** Generates a monotonic integer id based on the current max id. */
    private int generateId(List<Workout> workouts) {
        int maxId = 0;
        for (Workout workout : workouts) {
            if (workout.getId() > maxId) {
                maxId = workout.getId();
            }
        }
        return maxId + 1;
    }
}
