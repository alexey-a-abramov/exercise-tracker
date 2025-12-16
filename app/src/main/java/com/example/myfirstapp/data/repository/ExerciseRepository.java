package com.example.myfirstapp.data.repository;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.util.DateUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Exercise management
 * Single source of truth for exercise data
 */
public class ExerciseRepository {

    private static final String KEY_EXERCISES = "exercises_list";
    private static final String KEY_COUNT_PREFIX = "count_";

    private final PreferencesManager prefs;

    public ExerciseRepository(PreferencesManager prefs) {
        this.prefs = prefs;
    }

    /**
     * Load all exercises
     */
    public List<Exercise> loadExercises() {
        List<Exercise> exercises = new ArrayList<>();

        String exercisesJson = prefs.getString(KEY_EXERCISES, null);

        if (exercisesJson != null && !exercisesJson.isEmpty()) {
            try {
                JSONArray jsonArray = new JSONArray(exercisesJson);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    Exercise exercise = Exercise.fromJSON(jsonObject);
                    if (exercise != null) {
                        exercises.add(exercise);
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return exercises;
    }

    /**
     * Save exercises list
     */
    public void saveExercises(List<Exercise> exercises) {
        if (exercises == null) {
            return;
        }

        try {
            JSONArray jsonArray = new JSONArray();

            for (Exercise exercise : exercises) {
                if (exercise != null) {
                    JSONObject jsonObject = exercise.toJSON();
                    if (jsonObject != null) {
                        jsonArray.put(jsonObject);
                    }
                }
            }

            prefs.putString(KEY_EXERCISES, jsonArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Add a new exercise
     */
    public void addExercise(Exercise exercise) {
        if (exercise == null) {
            return;
        }

        List<Exercise> exercises = loadExercises();

        // Check if exercise with this ID already exists
        for (Exercise e : exercises) {
            if (e.getId().equals(exercise.getId())) {
                return; // Already exists
            }
        }

        exercises.add(exercise);
        saveExercises(exercises);
    }

    /**
     * Update an existing exercise
     */
    public void updateExercise(Exercise exercise) {
        if (exercise == null) {
            return;
        }

        List<Exercise> exercises = loadExercises();

        for (int i = 0; i < exercises.size(); i++) {
            if (exercises.get(i).getId().equals(exercise.getId())) {
                exercises.set(i, exercise);
                saveExercises(exercises);
                return;
            }
        }
    }

    /**
     * Delete an exercise
     */
    public void deleteExercise(String exerciseId) {
        if (exerciseId == null) {
            return;
        }

        List<Exercise> exercises = loadExercises();
        exercises.removeIf(e -> e.getId().equals(exerciseId));
        saveExercises(exercises);
    }

    /**
     * Get exercise by ID
     */
    public Exercise getExercise(String exerciseId) {
        if (exerciseId == null) {
            return null;
        }

        List<Exercise> exercises = loadExercises();
        for (Exercise e : exercises) {
            if (e.getId().equals(exerciseId)) {
                return e;
            }
        }

        return null;
    }

    /**
     * Check if exercises are initialized
     */
    public boolean hasExercises() {
        return !loadExercises().isEmpty();
    }

    /**
     * Initialize default exercises on first run
     */
    public void initializeDefaultExercises() {
        List<Exercise> defaultExercises = new ArrayList<>();
        defaultExercises.add(new Exercise("pushups", "Push-ups", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("squats", "Squats", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("situps", "Sit-ups", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("plank", "Plank", false, Exercise.Type.TIME, 10)); // 10 seconds per increment
        defaultExercises.add(new Exercise("jumping_jacks", "Jumping Jacks", false, Exercise.Type.REPS, 1));

        saveExercises(defaultExercises);
    }

    // ========================
    // Legacy count operations (for backward compatibility during migration)
    // These will be deprecated in favor of session-based tracking
    // ========================

    /**
     * Get count for a specific exercise for today
     * @deprecated Use SessionRepository for session-based tracking
     */
    @Deprecated
    public int getCountForToday(String exerciseId) {
        if (exerciseId == null) {
            return 0;
        }
        String key = KEY_COUNT_PREFIX + DateUtils.getCurrentDateKey() + "_" + exerciseId;
        return prefs.getInt(key, 0);
    }

    /**
     * Save count for a specific exercise for today
     * @deprecated Use SessionRepository for session-based tracking
     */
    @Deprecated
    public void saveCountForToday(String exerciseId, int count) {
        if (exerciseId == null) {
            return;
        }
        String key = KEY_COUNT_PREFIX + DateUtils.getCurrentDateKey() + "_" + exerciseId;
        prefs.putInt(key, count);
    }

    /**
     * Get count for a specific exercise for a specific date
     * Used for migration and backward compatibility
     */
    public int getCountForDate(String exerciseId, String dateKey) {
        if (exerciseId == null || dateKey == null) {
            return 0;
        }
        String key = KEY_COUNT_PREFIX + dateKey + "_" + exerciseId;
        return prefs.getInt(key, 0);
    }
}
