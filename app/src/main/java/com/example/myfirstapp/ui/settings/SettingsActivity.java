package com.example.myfirstapp.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.ExerciseTrackerApp;
import com.example.myfirstapp.R;
import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings activity for managing exercises and configuration
 */
public class SettingsActivity extends AppCompatActivity {

    private ExerciseRepository exerciseRepo;
    private PreferencesManager prefsManager;

    private RecyclerView rvExercises;
    private MaterialButton btnAddExercise;
    private TextInputEditText etApiKey;
    private MaterialButton btnSaveApiKey;

    private SettingsExerciseAdapter adapter;
    private List<Exercise> exercises;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Set action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize repositories
        ExerciseTrackerApp app = (ExerciseTrackerApp) getApplication();
        exerciseRepo = app.getExerciseRepository();
        prefsManager = app.getPreferencesManager();

        // Initialize views
        rvExercises = findViewById(R.id.rvExercises);
        btnAddExercise = findViewById(R.id.btnAddExercise);
        etApiKey = findViewById(R.id.etApiKey);
        btnSaveApiKey = findViewById(R.id.btnSaveApiKey);

        // Load exercises
        loadExercises();

        // Setup RecyclerView
        adapter = new SettingsExerciseAdapter(
                exercises,
                this::onEditExercise,
                this::onDeleteExercise
        );
        rvExercises.setLayoutManager(new LinearLayoutManager(this));
        rvExercises.setAdapter(adapter);

        // Load API key
        String apiKey = prefsManager.getString("openai_api_key", "");
        etApiKey.setText(apiKey);

        // Setup listeners
        btnAddExercise.setOnClickListener(v -> showAddExerciseDialog());
        btnSaveApiKey.setOnClickListener(v -> saveApiKey());
    }

    private void loadExercises() {
        exercises = exerciseRepo.loadExercises();
        if (exercises == null) {
            exercises = new ArrayList<>();
        }
    }

    private void showAddExerciseDialog() {
        showExerciseDialog(null);
    }

    private void onEditExercise(Exercise exercise) {
        showExerciseDialog(exercise);
    }

    private void showExerciseDialog(Exercise existingExercise) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_exercise, null);

        EditText etName = dialogView.findViewById(R.id.etExerciseName);
        Spinner spinnerType = dialogView.findViewById(R.id.spinnerExerciseType);
        EditText etTimeIncrement = dialogView.findViewById(R.id.etTimeIncrement);
        View timeIncrementLayout = dialogView.findViewById(R.id.timeIncrementLayout);

        // Setup type spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Reps (count-based)", "Time (seconds)"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        // Show/hide time increment based on type
        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                timeIncrementLayout.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        // Populate fields if editing
        if (existingExercise != null) {
            etName.setText(existingExercise.getName());
            spinnerType.setSelection(existingExercise.getType() == Exercise.Type.TIME ? 1 : 0);
            etTimeIncrement.setText(String.valueOf(existingExercise.getTimeIncrementSeconds()));
        } else {
            etTimeIncrement.setText("10");
        }

        builder.setView(dialogView)
                .setTitle(existingExercise == null ? "Add Exercise" : "Edit Exercise")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Exercise.Type type = spinnerType.getSelectedItemPosition() == 1 ?
                            Exercise.Type.TIME : Exercise.Type.REPS;

                    int timeIncrement = 1;
                    if (type == Exercise.Type.TIME) {
                        try {
                            timeIncrement = Integer.parseInt(etTimeIncrement.getText().toString());
                            if (timeIncrement <= 0) timeIncrement = 10;
                        } catch (NumberFormatException e) {
                            timeIncrement = 10;
                        }
                    }

                    if (existingExercise == null) {
                        // Add new exercise
                        String id = name.toLowerCase().replace(" ", "_").replace("[^a-z0-9_]", "");
                        Exercise newExercise = new Exercise(id, name, true, type, timeIncrement);
                        exerciseRepo.addExercise(newExercise);
                    } else {
                        // Update existing exercise
                        existingExercise.setName(name);
                        existingExercise.setType(type);
                        existingExercise.setTimeIncrementSeconds(timeIncrement);
                        exerciseRepo.updateExercise(existingExercise);
                    }

                    refreshExercises();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void onDeleteExercise(Exercise exercise) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Exercise")
                .setMessage("Delete " + exercise.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    exerciseRepo.deleteExercise(exercise.getId());
                    refreshExercises();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshExercises() {
        loadExercises();
        adapter.updateExercises(exercises);
    }

    private void saveApiKey() {
        String apiKey = etApiKey.getText().toString().trim();
        prefsManager.putString("openai_api_key", apiKey);
        Toast.makeText(this, "API Key saved", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
