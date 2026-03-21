package com.example.myfirstapp;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.HashMap;
import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ViewHolder> {

    private List<Exercise> exercises;
    private HashMap<String, Integer> counts;
    private OnCountChangedListener listener;

    public interface OnCountChangedListener {
        void onCountChanged(String exerciseId, int newCount);
    }

    public ExerciseAdapter(List<Exercise> exercises, HashMap<String, Integer> counts, OnCountChangedListener listener) {
        this.exercises = exercises;
        this.counts = counts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.exercise_item, parent, false);
        return new ViewHolder(view, counts, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            if (exercises != null && position >= 0 && position < exercises.size()) {
                Exercise exercise = exercises.get(position);
                if (exercise != null) {
                    holder.bind(exercise);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView exerciseIcon;
        TextView exerciseNameText;
        Button decrementButton;
        EditText countEditText;
        Button incrementButton;

        HashMap<String, Integer> counts;
        OnCountChangedListener listener;
        String currentExerciseId;
        boolean isUpdatingProgrammatically;
        CustomTextWatcher textWatcher;

        public ViewHolder(@NonNull View itemView, HashMap<String, Integer> counts, OnCountChangedListener listener) {
            super(itemView);
            this.counts = counts;
            this.listener = listener;
            this.isUpdatingProgrammatically = false;

            exerciseIcon = itemView.findViewById(R.id.exerciseIcon);
            exerciseNameText = itemView.findViewById(R.id.exerciseNameText);
            decrementButton = itemView.findViewById(R.id.decrementButton);
            countEditText = itemView.findViewById(R.id.countEditText);
            incrementButton = itemView.findViewById(R.id.incrementButton);

            incrementButton.setOnClickListener(this);
            decrementButton.setOnClickListener(this);

            textWatcher = new CustomTextWatcher(this);
        }

        public void bind(Exercise exercise) {
            try {
                if (exercise == null) {
                    return;
                }

                currentExerciseId = exercise.getId();
                if (currentExerciseId == null) {
                    return;
                }

                Integer count = counts != null ? counts.get(currentExerciseId) : 0;
                if (count == null) {
                    count = 0;
                }

                String exerciseName = exercise.getName();
                if (exerciseName != null && exerciseNameText != null) {
                    exerciseNameText.setText(exerciseName);
                }

                if (exerciseIcon != null) {
                    com.example.myfirstapp.util.ExerciseAnimationHelper.applyAnimation(exerciseIcon, currentExerciseId);
                }

                if (countEditText != null) {
                    isUpdatingProgrammatically = true;
                    countEditText.setText(String.valueOf(count));
                    isUpdatingProgrammatically = false;

                    if (textWatcher != null) {
                        countEditText.removeTextChangedListener(textWatcher);
                        countEditText.addTextChangedListener(textWatcher);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onClick(View v) {
            try {
                if (v == null || currentExerciseId == null) {
                    return;
                }

                int id = v.getId();
                Integer count = counts != null ? counts.get(currentExerciseId) : 0;
                if (count == null) {
                    count = 0;
                }

                if (id == R.id.incrementButton) {
                    count++;
                    if (count > 9999) {
                        count = 9999;
                    }
                } else if (id == R.id.decrementButton) {
                    count--;
                    if (count < 0) {
                        count = 0;
                    }
                }

                if (counts != null) {
                    counts.put(currentExerciseId, count);
                }

                if (countEditText != null) {
                    isUpdatingProgrammatically = true;
                    countEditText.setText(String.valueOf(count));
                    isUpdatingProgrammatically = false;
                }

                if (listener != null) {
                    listener.onCountChanged(currentExerciseId, count);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        void handleTextChanged(String text) {
            try {
                if (isUpdatingProgrammatically || currentExerciseId == null) {
                    return;
                }

                if (text == null) {
                    text = "";
                }

                String input = text.trim();
                if (input.isEmpty()) {
                    input = "0";
                }

                try {
                    int count = Integer.parseInt(input);
                    if (count < 0) {
                        count = 0;
                    }
                    if (count > 9999) {
                        count = 9999;
                    }

                    if (counts != null) {
                        counts.put(currentExerciseId, count);
                    }

                    if (listener != null) {
                        listener.onCountChanged(currentExerciseId, count);
                    }
                } catch (NumberFormatException e) {
                    // Invalid input, reset to 0
                    if (countEditText != null) {
                        isUpdatingProgrammatically = true;
                        countEditText.setText("0");
                        isUpdatingProgrammatically = false;
                    }

                    if (counts != null) {
                        counts.put(currentExerciseId, 0);
                    }

                    if (listener != null) {
                        listener.onCountChanged(currentExerciseId, 0);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    static class CustomTextWatcher implements TextWatcher {
        ViewHolder holder;

        CustomTextWatcher(ViewHolder holder) {
            this.holder = holder;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            holder.handleTextChanged(s.toString());
        }
    }
}
