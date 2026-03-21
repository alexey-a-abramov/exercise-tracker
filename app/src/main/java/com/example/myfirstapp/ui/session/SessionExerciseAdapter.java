package com.example.myfirstapp.ui.session;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.R;
import com.example.myfirstapp.model.WorkoutEntry;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView adapter for exercises in active session
 */
public class SessionExerciseAdapter extends RecyclerView.Adapter<SessionExerciseAdapter.ViewHolder> {

    private List<WorkoutEntry> entries;
    private Map<String, Exercise> exerciseMap; // Map exercise ID to Exercise
    private final OnExerciseActionListener incrementListener;
    private final OnExerciseActionListener decrementListener;
    private final OnExerciseActionListener removeListener;

    public interface OnExerciseActionListener {
        void onAction(int position);
    }

    public SessionExerciseAdapter(List<WorkoutEntry> entries,
                                 List<Exercise> exercises,
                                 OnExerciseActionListener incrementListener,
                                 OnExerciseActionListener decrementListener,
                                 OnExerciseActionListener removeListener) {
        this.entries = entries != null ? entries : new ArrayList<>();
        this.exerciseMap = new HashMap<>();
        if (exercises != null) {
            for (Exercise ex : exercises) {
                exerciseMap.put(ex.getId(), ex);
            }
        }
        this.incrementListener = incrementListener;
        this.decrementListener = decrementListener;
        this.removeListener = removeListener;
    }

    public void updateEntries(List<WorkoutEntry> newEntries) {
        this.entries = newEntries != null ? newEntries : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void updateExercises(List<Exercise> exercises) {
        this.exerciseMap.clear();
        if (exercises != null) {
            for (Exercise ex : exercises) {
                exerciseMap.put(ex.getId(), ex);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.session_exercise_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutEntry entry = entries.get(position);
        holder.bind(entry, position);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivExerciseIcon;
        TextView tvExerciseName;
        TextView tvCount;
        MaterialButton btnIncrement;
        MaterialButton btnDecrement;
        MaterialButton btnRemove;

        ViewHolder(View itemView) {
            super(itemView);
            ivExerciseIcon = itemView.findViewById(R.id.ivExerciseIcon);
            tvExerciseName = itemView.findViewById(R.id.tvExerciseName);
            tvCount = itemView.findViewById(R.id.tvCount);
            btnIncrement = itemView.findViewById(R.id.btnIncrement);
            btnDecrement = itemView.findViewById(R.id.btnDecrement);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        void bind(WorkoutEntry entry, int position) {
            tvExerciseName.setText(entry.getExerciseName());

            if (ivExerciseIcon != null) {
                com.example.myfirstapp.util.ExerciseAnimationHelper.applyAnimation(ivExerciseIcon, entry.getExerciseId());
            }

            // Format count based on exercise type
            Exercise exercise = exerciseMap.get(entry.getExerciseId());
            if (exercise != null) {
                tvCount.setText(exercise.formatCount(entry.getCount()));

                // Update button text to show increment unit
                if (exercise.getType() == Exercise.Type.TIME) {
                    btnIncrement.setText("+" + exercise.getTimeIncrementSeconds() + "s");
                } else {
                    btnIncrement.setText("+");
                }
            } else {
                // Fallback if exercise not found
                tvCount.setText(entry.getCount() + " reps");
                btnIncrement.setText("+");
            }

            btnIncrement.setOnClickListener(v -> {
                if (incrementListener != null) {
                    incrementListener.onAction(position);
                }
            });

            btnDecrement.setOnClickListener(v -> {
                if (decrementListener != null) {
                    decrementListener.onAction(position);
                }
            });

            btnRemove.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onAction(position);
                }
            });
        }
    }
}
