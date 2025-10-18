package com.example.myapplication.presentation;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.wear.widget.WearableRecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.WorkoutAdapter;
import com.example.myapplication.data.Workout;
import com.example.myapplication.utils.WorkoutStorage;

import java.util.List;

/**
 * Displays previously saved workout sessions in a scrollable Wearable list.
 * Provides click and long-click interactions via the adapter listener.
 */
public class ListWorkoutsActivity extends Activity implements WorkoutAdapter.OnWorkoutClickListener {
    private WearableRecyclerView recyclerView;
    private WorkoutAdapter adapter;
    private TextView txtEmptyState;
    private WorkoutStorage workoutStorage;

    /**
     * Initializes UI and loads workouts on creation.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listworkouts);

        initializeViews();
        setupRecyclerView();
        loadWorkouts();
    }

    /**
     * Binds view references and storage helper.
     */
    private void initializeViews() {
        recyclerView = findViewById(R.id.wrcWorkouts);
        workoutStorage = new WorkoutStorage(this);
    }

    /**
     * Sets adapter and layout manager; enables round-display-friendly behaviors.
     */
    private void setupRecyclerView() {
        adapter = new WorkoutAdapter(workoutStorage.getAllWorkouts());
        adapter.setOnWorkoutClickListener(this);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.setEdgeItemsCenteringEnabled(true);
        recyclerView.setCircularScrollingGestureEnabled(true);
    }

    /**
     * Fetches workouts and toggles empty-state visibility if needed.
     */
    private void loadWorkouts() {
        List<Workout> workouts = workoutStorage.getAllWorkouts();
        adapter.updateWorkouts(workouts);
        
        if (workouts.isEmpty()) {
            recyclerView.setVisibility(android.view.View.GONE);
            // You could add an empty state view here
        } else {
            recyclerView.setVisibility(android.view.View.VISIBLE);
        }
    }

    @Override
    /**
     * Opens the main screen with the clicked workout type prefilled.
     */
    public void onWorkoutClick(Workout workout) {
        // Handle workout click - could show details or start a new timer with same type
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("workout_type", workout.getWorkoutType());
        startActivity(intent);
        finish();
    }

    @Override
    /**
     * Deletes the long-pressed workout and refreshes the list.
     */
    public void onWorkoutLongClick(Workout workout) {
        // Handle long click - could show delete option
        workoutStorage.deleteWorkout(workout.getId());
        loadWorkouts(); // Refresh the list
    }

    @Override
    /**
     * Returns to the main screen for starting a new session.
     */
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}