package com.example.myfirstapp.data.repository;

import androidx.lifecycle.LiveData;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.data.local.ExerciseDao;
import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.util.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Repository for Exercise management
 * Single source of truth for exercise data
 */
public class ExerciseRepository {

    private static final String KEY_EXERCISES_INITIALIZED = "exercises_initialized";
    private static final String KEY_COUNT_PREFIX = "count_";

    private final ExerciseDao exerciseDao;
    private final PreferencesManager prefs;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public ExerciseRepository(ExerciseDao exerciseDao, PreferencesManager prefs) {
        this.exerciseDao = exerciseDao;
        this.prefs = prefs;
    }

    /**
     * Load all exercises
     */
    public List<Exercise> loadExercises() {
        return exerciseDao.getAll();
    }

    /**
     * Load all exercises as LiveData
     */
    public LiveData<List<Exercise>> loadExercisesLiveData() {
        return exerciseDao.getAllLiveData();
    }

    /**
     * Save exercises list
     */
    public void saveExercises(List<Exercise> exercises) {
        executor.execute(() -> exerciseDao.insertAll(exercises));
    }

    /**
     * Add a new exercise
     */
    public void addExercise(Exercise exercise) {
        executor.execute(() -> exerciseDao.insert(exercise));
    }

    /**
     * Update an existing exercise
     */
    public void updateExercise(Exercise exercise) {
        executor.execute(() -> exerciseDao.update(exercise));
    }

    /**
     * Delete an exercise
     */
    public void deleteExercise(String exerciseId) {
        executor.execute(() -> exerciseDao.deleteById(exerciseId));
    }

    /**
     * Get exercise by ID
     */
    public Exercise getExercise(String exerciseId) {
        return exerciseDao.getById(exerciseId);
    }

    /**
     * Check if exercises are initialized
     */
    public boolean hasExercises() {
        return prefs.getBoolean(KEY_EXERCISES_INITIALIZED, false);
    }

    /**
     * Initialize default exercises on first run
     */
    public void initializeDefaultExercises() {
        List<Exercise> defaultExercises = new ArrayList<>();
        // Core exercises
        defaultExercises.add(new Exercise("pushups", "Push-ups", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("squats", "Squats", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("situps", "Sit-ups", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("plank", "Plank", false, Exercise.Type.TIME, 1));
        defaultExercises.add(new Exercise("jumping_jacks", "Jumping Jacks", false, Exercise.Type.REPS, 1));
        
        // Additional home bodyweight exercises
        defaultExercises.add(new Exercise("lunges", "Lunges", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("burpees", "Burpees", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("mountain_climbers", "Mountain Climbers", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("dips", "Tricep Dips", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("wall_sit", "Wall Sit", false, Exercise.Type.TIME, 1));
        defaultExercises.add(new Exercise("glute_bridge", "Glute Bridge", false, Exercise.Type.REPS, 1));
        defaultExercises.add(new Exercise("superman", "Superman", false, Exercise.Type.REPS, 1));

        executor.execute(() -> {
            exerciseDao.insertAll(defaultExercises);
            prefs.putBoolean(KEY_EXERCISES_INITIALIZED, true);
        });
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
