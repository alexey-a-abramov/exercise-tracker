package com.example.myfirstapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DataManager dataManager;
    private List<Exercise> exerciseList;
    private HashMap<String, Integer> todayCounts;
    private ExerciseAdapter adapter;
    private RecyclerView recyclerView;
    private String lastLoadedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_main);

            // Set title for the built-in action bar
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Daily Exercise Tracker");
            }

            // Initialize DataManager
            dataManager = new DataManager(this);

            // Load exercises and initialize defaults if needed
            exerciseList = dataManager.loadExercises();
            if (exerciseList == null || exerciseList.isEmpty()) {
                dataManager.initializeDefaultExercises();
                exerciseList = dataManager.loadExercises();
            }

            // Ensure exerciseList is not null
            if (exerciseList == null) {
                exerciseList = new java.util.ArrayList<>();
            }

            // Load counts for today
            loadCountsForToday();

            // Setup RecyclerView
            recyclerView = findViewById(R.id.exerciseRecyclerView);
            if (recyclerView != null) {
                adapter = new ExerciseAdapter(exerciseList, todayCounts, this::onCountChanged);
                recyclerView.setAdapter(adapter);
            }

            // Setup FAB
            FloatingActionButton fab = findViewById(R.id.fabAddExercise);
            if (fab != null) {
                fab.setOnClickListener(v -> showAddExerciseDialog());
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Show detailed error dialog
            ErrorDialog.show(this, "Startup Error", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check if date has changed (e.g., user left app open overnight)
        String currentDate = getCurrentDate();
        if (lastLoadedDate != null && !currentDate.equals(lastLoadedDate)) {
            loadCountsForToday();
            adapter.notifyDataSetChanged();
        }
    }

    private void loadCountsForToday() {
        try {
            todayCounts = new HashMap<>();
            if (exerciseList != null) {
                for (Exercise exercise : exerciseList) {
                    if (exercise != null && exercise.getId() != null) {
                        int count = dataManager.getCountForToday(exercise.getId());
                        todayCounts.put(exercise.getId(), count);
                    }
                }
            }
            lastLoadedDate = getCurrentDate();
        } catch (Exception e) {
            e.printStackTrace();
            todayCounts = new HashMap<>();
        }
    }

    private void onCountChanged(String exerciseId, int newCount) {
        try {
            if (exerciseId != null && todayCounts != null) {
                todayCounts.put(exerciseId, newCount);
            }
            if (dataManager != null && exerciseId != null) {
                dataManager.saveCountForToday(exerciseId, newCount);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAddExerciseDialog() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_exercise, null);
            EditText exerciseNameInput = dialogView.findViewById(R.id.exerciseNameInput);

            builder.setView(dialogView)
                    .setTitle(R.string.add_exercise_title)
                    .setPositiveButton(R.string.add, (dialog, which) -> {
                        try {
                            String name = exerciseNameInput.getText().toString().trim();
                            if (!name.isEmpty()) {
                                addCustomExercise(name);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            android.widget.Toast.makeText(this, "Error adding exercise",
                                android.widget.Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        } catch (Exception e) {
            e.printStackTrace();
            android.widget.Toast.makeText(this, "Error showing dialog",
                android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void addCustomExercise(String name) {
        try {
            if (name == null || name.isEmpty()) {
                return;
            }

            // Generate unique ID from name
            String id = name.toLowerCase().replace(" ", "_");

            // Check if exercise with this ID already exists
            if (exerciseList != null) {
                for (Exercise exercise : exerciseList) {
                    if (exercise != null && exercise.getId() != null && exercise.getId().equals(id)) {
                        // Exercise already exists, show a message
                        android.widget.Toast.makeText(this, "Exercise already exists",
                            android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
            }

            // Create new Exercise
            Exercise newExercise = new Exercise(id, name, true);

            // Add to list and save
            if (exerciseList != null) {
                exerciseList.add(newExercise);
            }
            if (dataManager != null) {
                dataManager.saveExercises(exerciseList);
            }

            // Initialize count to 0
            if (todayCounts != null) {
                todayCounts.put(id, 0);
            }

            // Notify adapter
            if (adapter != null && exerciseList != null) {
                adapter.notifyItemInserted(exerciseList.size() - 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
            android.widget.Toast.makeText(this, "Error adding exercise: " + e.getMessage(),
                android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return dateFormat.format(new Date());
    }
}
