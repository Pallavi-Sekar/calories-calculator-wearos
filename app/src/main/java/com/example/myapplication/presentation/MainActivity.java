package com.example.myapplication.presentation;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.data.Workout;
import com.example.myapplication.utils.WorkoutStorage;

import java.util.concurrent.TimeUnit;

/**
 * Main screen for starting, stopping, and saving workout sessions on Wear OS.
 *
 * Responsible for:
 * - Managing a simple timer (start/stop, UI updates)
 * - Computing calories burned per session using a MET-based formula
 * - Persisting sessions in {@link com.example.myapplication.utils.WorkoutStorage}
 * - Navigating to the history list after stopping
 */
public class MainActivity extends Activity {
    private EditText edtWorkoutType;
    private Button btnTimer;
    private Button btnSaveWorkout;
    private Button btnViewHistory;
    private TextView txtTimer;
    private Handler handler;
    private Runnable timerRunnable;
    private boolean isTimerRunning = false;
    private long startTime = 0;
    private long elapsedTime = 0;
    private WorkoutStorage workoutStorage;

    /**
     * Lifecycle entry point. Initializes view bindings, timer infrastructure,
     * and applies any deep-link intent data (e.g., pre-filled workout type).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        workoutStorage = new WorkoutStorage(this);
        initializeViews();
        setupTimer();
        handleIntent();
    }

    /**
     * Wires up UI elements and click listeners for timer, save, and history actions.
     */
    private void initializeViews() {
        edtWorkoutType = findViewById(R.id.edtWorkoutType);
        btnTimer = findViewById(R.id.btnTimer);
        btnSaveWorkout = findViewById(R.id.btnSaveWorkout);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        txtTimer = findViewById(R.id.txtTimer);

        btnTimer.setOnClickListener(v -> toggleTimer());
        btnSaveWorkout.setOnClickListener(v -> saveWorkout());
        btnViewHistory.setOnClickListener(v -> openWorkoutHistory());
    }

    /**
     * Applies incoming intent extras (e.g., selected workout type from history).
     */
    private void handleIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("workout_type")) {
            String workoutType = intent.getStringExtra("workout_type");
            edtWorkoutType.setText(workoutType);
        }
    }

    /**
     * Prepares timer handler and runnable to tick every second while running.
     */
    private void setupTimer() {
        handler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isTimerRunning) {
                    elapsedTime = System.currentTimeMillis() - startTime;
                    updateTimerDisplay();
                    handler.postDelayed(this, 1000);
                }
            }
        };
    }

    /**
     * Starts or stops the timer depending on current state.
     */
    private void toggleTimer() {
        if (!isTimerRunning) {
            startTimer();
        } else {
            stopTimer();
        }
    }

    /**
     * Starts or resumes the timer and hides the save button while running.
     */
    private void startTimer() {
        startTime = System.currentTimeMillis() - elapsedTime;
        isTimerRunning = true;
        btnTimer.setText(R.string.stop_timer);
        btnSaveWorkout.setVisibility(View.GONE);
        handler.post(timerRunnable);
    }

    /**
     * Stops the timer, computes and saves the session, navigates to history,
     * and resets the timer back to 00:00:00.
     */
    private void stopTimer() {
        isTimerRunning = false;
        btnTimer.setText(R.string.start_timer);
        btnSaveWorkout.setVisibility(View.VISIBLE);
        handler.removeCallbacks(timerRunnable);

        // Compute calories using MET formula and save immediately
        saveCurrentSessionAndOpenHistory();

        // Reset to 00:00:00
        elapsedTime = 0;
        updateTimerDisplay();
    }

    /**
     * Updates the on-screen timer text in HH:mm:ss format based on elapsed millis.
     */
    private void updateTimerDisplay() {
        long totalSeconds = TimeUnit.MILLISECONDS.toSeconds(elapsedTime);
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        txtTimer.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }

    /**
     * Explicit save action (not strictly needed after Stop). Validates inputs,
     * persists the session and resets timer state.
     */
    private void saveWorkout() {
        String workoutType = edtWorkoutType.getText().toString().trim();
        if (workoutType.isEmpty()) {
            Toast.makeText(this, "Please enter workout type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (elapsedTime == 0) {
            Toast.makeText(this, "No workout to save", Toast.LENGTH_SHORT).show();
            return;
        }

        Workout workout = new Workout(workoutType, elapsedTime);
        workout.setCalories(calculateCalories(workoutType, elapsedTime));
        workoutStorage.saveWorkout(workout);
        
        Toast.makeText(this, "Workout saved!", Toast.LENGTH_SHORT).show();
        
        // Reset timer
        elapsedTime = 0;
        updateTimerDisplay();
        btnSaveWorkout.setVisibility(View.GONE);
    }

    /**
     * Convenience helper used by Stop: save the current in-memory session and
     * open the history screen. No-op if there is no elapsed time.
     */
    private void saveCurrentSessionAndOpenHistory() {
        String workoutType = edtWorkoutType.getText().toString().trim();
        if (workoutType.isEmpty()) {
            workoutType = "Workout";
        }
        if (elapsedTime > 0) {
            Workout workout = new Workout(workoutType, elapsedTime);
            workout.setCalories(calculateCalories(workoutType, elapsedTime));
            workoutStorage.saveWorkout(workout);
        }
        openWorkoutHistory();
    }

    /**
     * Computes calories burned for a session using the MET formula and a fixed
     * weight of 70kg as per assignment requirements:
     *   caloriesPerMinute = MET * 3.5 * weightKg / 200
     *   totalCalories = caloriesPerMinute * minutes
     * Supported METs: Cycling 3.5, Swimming 9.8, Boxing 11.5, default 5.0.
     */
    private double calculateCalories(String workoutType, long durationMs) {
        // METs: Cycling 3.5, Swimming 9.8, Boxing 11.5. Default moderate 5.0.
        double met = 5.0;
        String t = workoutType.toLowerCase();
        if (t.contains("cycl")) met = 3.5;
        else if (t.contains("swim")) met = 9.8;
        else if (t.contains("box")) met = 11.5;

        double weightKg = 70.0;
        double calPerMinute = met * 3.5 * weightKg / 200.0;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs);
        return calPerMinute * minutes;
    }

    private void openWorkoutHistory() {
        Intent intent = new Intent(this, ListWorkoutsActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) {
            handler.removeCallbacks(timerRunnable);
        }
    }
}