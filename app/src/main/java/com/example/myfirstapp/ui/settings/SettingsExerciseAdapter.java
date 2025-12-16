package com.example.myfirstapp.ui.settings;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for exercise list in settings
 */
public class SettingsExerciseAdapter extends RecyclerView.Adapter<SettingsExerciseAdapter.ViewHolder> {

    private List<Exercise> exercises;
    private final OnExerciseActionListener editListener;
    private final OnExerciseActionListener deleteListener;

    public interface OnExerciseActionListener {
        void onAction(Exercise exercise);
    }

    public SettingsExerciseAdapter(List<Exercise> exercises,
                                  OnExerciseActionListener editListener,
                                  OnExerciseActionListener deleteListener) {
        this.exercises = exercises != null ? exercises : new ArrayList<>();
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void updateExercises(List<Exercise> newExercises) {
        this.exercises = newExercises != null ? newExercises : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.settings_exercise_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Exercise exercise = exercises.get(position);
        holder.bind(exercise);
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvExerciseName;
        TextView tvExerciseType;
        MaterialButton btnEdit;
        MaterialButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tvExerciseName);
            tvExerciseType = itemView.findViewById(R.id.tvExerciseType);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        void bind(Exercise exercise) {
            tvExerciseName.setText(exercise.getName());

            // Display type info
            String typeInfo;
            if (exercise.getType() == Exercise.Type.TIME) {
                typeInfo = "Type: Time (+" + exercise.getTimeIncrementSeconds() + "s per tap)";
            } else {
                typeInfo = "Type: Reps (count-based)";
            }
            tvExerciseType.setText(typeInfo);

            // Hide delete button for default exercises
            if (!exercise.isCustom()) {
                btnDelete.setVisibility(View.GONE);
            } else {
                btnDelete.setVisibility(View.VISIBLE);
            }

            btnEdit.setOnClickListener(v -> {
                if (editListener != null) {
                    editListener.onAction(exercise);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onAction(exercise);
                }
            });
        }
    }
}
