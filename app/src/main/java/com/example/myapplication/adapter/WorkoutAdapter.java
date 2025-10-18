package com.example.myapplication.adapter;

import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.wear.widget.WearableRecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.Workout;

import java.util.List;

/**
 * Adapter for rendering saved workout sessions inside a {@link WearableRecyclerView}.
 * Emits click and long-click events to a caller-provided listener.
 */
public class WorkoutAdapter extends WearableRecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {
    private List<Workout> workouts;
    private OnWorkoutClickListener listener;

    /** Listener for list item click interactions. */
    public interface OnWorkoutClickListener {
        void onWorkoutClick(Workout workout);
        void onWorkoutLongClick(Workout workout);
    }

    /** Creates an adapter with an initial snapshot of workouts. */
    public WorkoutAdapter(List<Workout> workouts) {
        this.workouts = workouts;
    }

    /** Registers a click listener to receive item callbacks. */
    public void setOnWorkoutClickListener(OnWorkoutClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    /** Inflates a compact single-line row optimized for round displays. */
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    /** Binds the workout at the requested position. */
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout workout = workouts.get(position);
        holder.bind(workout);
    }

    @Override
    /** Returns the number of persisted workouts. */
    public int getItemCount() {
        return workouts.size();
    }

    /** Replaces the backing list and refreshes the UI. */
    public void updateWorkouts(List<Workout> newWorkouts) {
        this.workouts = newWorkouts;
        notifyDataSetChanged();
    }

    /** ViewHolder holding the single-line text view for each row. */
    class WorkoutViewHolder extends RecyclerView.ViewHolder {
        private TextView txtLine;

        /** Wires up view references and click handlers. */
        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            txtLine = itemView.findViewById(R.id.txtLine);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onWorkoutClick(workouts.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onWorkoutLongClick(workouts.get(position));
                        return true;
                    }
                }
                return false;
            });
        }

        /** Formats and renders the workout as an underlined single line. */
        public void bind(Workout workout) {
            String line = formatLine(workout);
            SpannableString underlined = new SpannableString(line);
            underlined.setSpan(new UnderlineSpan(), 0, line.length(), 0);
            txtLine.setText(underlined);
        }
    }

    /**
     * Produces a concise one-liner matching the required visual spec:
     *   "<Type> - <minutes> minutes Calories Burned: <cal> Cal."
     */
    private String formatLine(Workout workout) {
        String type = workout.getWorkoutType();
        long minutes = workout.getDuration() / 60000L;
        int calories = (int) Math.round(workout.getCalories());
        return type + " - " + minutes + " minutes Calories Burned: " + calories + " Cal.";
    }

}

