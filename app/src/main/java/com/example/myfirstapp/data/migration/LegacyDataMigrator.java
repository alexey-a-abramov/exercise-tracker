package com.example.myfirstapp.data.migration;

import android.util.Log;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutEntry;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.DateUtils;

import org.json.JSONException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Migrates legacy daily count data to session-based format
 * Converts "count_YYYY-MM-DD_exerciseId" entries to WorkoutSession objects
 */
public class LegacyDataMigrator {

    private static final String TAG = "LegacyDataMigrator";
    private static final String KEY_MIGRATION_COMPLETED = "migration_completed";
    private static final String KEY_COUNT_PREFIX = "count_";

    private final PreferencesManager prefs;
    private final ExerciseRepository exerciseRepo;
    private final SessionRepository sessionRepo;

    public LegacyDataMigrator(PreferencesManager prefs,
                              ExerciseRepository exerciseRepo,
                              SessionRepository sessionRepo) {
        this.prefs = prefs;
        this.exerciseRepo = exerciseRepo;
        this.sessionRepo = sessionRepo;
    }

    /**
     * Check if migration has been completed
     */
    public boolean isMigrationCompleted() {
        return prefs.getBoolean(KEY_MIGRATION_COMPLETED, false);
    }

    /**
     * Mark migration as completed
     */
    private void markMigrationCompleted() {
        prefs.putBoolean(KEY_MIGRATION_COMPLETED, true);
        Log.i(TAG, "Migration marked as completed");
    }

    /**
     * Perform migration if not already done
     * @return true if migration was performed, false if already completed
     */
    public boolean migrateIfNeeded() {
        if (isMigrationCompleted()) {
            Log.i(TAG, "Migration already completed, skipping");
            return false;
        }

        Log.i(TAG, "Starting legacy data migration...");

        try {
            performMigration();
            markMigrationCompleted();
            Log.i(TAG, "Migration completed successfully");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Migration failed", e);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Perform the actual migration
     */
    private void performMigration() throws JSONException {
        // Step 1: Find all legacy count keys
        Set<String> allKeys = prefs.getAllKeys();
        Map<String, Map<String, Integer>> dateExerciseCounts = new HashMap<>();

        Log.i(TAG, "Scanning " + allKeys.size() + " preference keys");

        // Step 2: Parse legacy keys and group by date
        for (String key : allKeys) {
            if (key.startsWith(KEY_COUNT_PREFIX)) {
                LegacyCountKey parsed = parseLegacyKey(key);
                if (parsed != null && parsed.count > 0) {
                    // Group by date
                    if (!dateExerciseCounts.containsKey(parsed.dateKey)) {
                        dateExerciseCounts.put(parsed.dateKey, new HashMap<String, Integer>());
                    }
                    dateExerciseCounts.get(parsed.dateKey).put(parsed.exerciseId, parsed.count);
                }
            }
        }

        Log.i(TAG, "Found " + dateExerciseCounts.size() + " days with exercise data");

        // Step 3: Create sessions for each date
        int sessionCount = 0;
        for (Map.Entry<String, Map<String, Integer>> entry : dateExerciseCounts.entrySet()) {
            String dateKey = entry.getKey();
            Map<String, Integer> exerciseCounts = entry.getValue();

            WorkoutSession session = createSessionFromLegacyData(dateKey, exerciseCounts);
            if (session != null && session.getExerciseCount() > 0) {
                sessionRepo.saveSession(session);
                sessionCount++;
                Log.d(TAG, "Created session for " + dateKey + " with " +
                        session.getExerciseCount() + " exercises, " +
                        session.getTotalReps() + " total reps");
            }
        }

        Log.i(TAG, "Created " + sessionCount + " sessions from legacy data");
    }

    /**
     * Parse a legacy count key
     * Format: "count_YYYY-MM-DD_exerciseId"
     */
    private LegacyCountKey parseLegacyKey(String key) {
        try {
            // Remove "count_" prefix
            String remainder = key.substring(KEY_COUNT_PREFIX.length());

            // Split by "_" to separate date and exerciseId
            // Date format is YYYY-MM-DD, so we need to find the last underscore
            int lastUnderscore = remainder.lastIndexOf('_');
            if (lastUnderscore <= 0) {
                return null;
            }

            String dateKey = remainder.substring(0, lastUnderscore);
            String exerciseId = remainder.substring(lastUnderscore + 1);

            // Validate date format (YYYY-MM-DD)
            if (!isValidDateKey(dateKey)) {
                return null;
            }

            // Get count value
            int count = prefs.getInt(key, 0);

            LegacyCountKey result = new LegacyCountKey();
            result.dateKey = dateKey;
            result.exerciseId = exerciseId;
            result.count = count;
            return result;

        } catch (Exception e) {
            Log.w(TAG, "Failed to parse legacy key: " + key, e);
            return null;
        }
    }

    /**
     * Validate date key format (YYYY-MM-DD)
     */
    private boolean isValidDateKey(String dateKey) {
        if (dateKey == null || dateKey.length() != 10) {
            return false;
        }

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setLenient(false);

        try {
            format.parse(dateKey);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * Create a WorkoutSession from legacy data for a specific date
     */
    private WorkoutSession createSessionFromLegacyData(String dateKey,
                                                       Map<String, Integer> exerciseCounts) {
        try {
            // Parse date to get timestamp
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = format.parse(dateKey);
            if (date == null) {
                return null;
            }

            long dateMillis = date.getTime();

            // Create session with:
            // - Start time = midnight of that date
            // - End time = 11:59:59.999 PM of that date
            long startTime = DateUtils.getStartOfDay(dateMillis);
            long endTime = DateUtils.getEndOfDay(dateMillis);

            List<WorkoutEntry> entries = new ArrayList<>();

            // Load exercise list to get names
            List<Exercise> exercises = exerciseRepo.loadExercises();
            Map<String, String> exerciseNames = new HashMap<>();
            for (Exercise ex : exercises) {
                exerciseNames.put(ex.getId(), ex.getName());
            }

            // Create entries for each exercise with counts
            for (Map.Entry<String, Integer> entry : exerciseCounts.entrySet()) {
                String exerciseId = entry.getKey();
                int count = entry.getValue();

                if (count > 0) {
                    String exerciseName = exerciseNames.get(exerciseId);
                    if (exerciseName == null) {
                        exerciseName = exerciseId; // Fallback to ID if name not found
                    }

                    WorkoutEntry workoutEntry = new WorkoutEntry(exerciseId, exerciseName, count);
                    entries.add(workoutEntry);
                }
            }

            // Create session
            String sessionId = "legacy_" + dateKey;
            return new WorkoutSession(sessionId, startTime, endTime, entries);

        } catch (Exception e) {
            Log.e(TAG, "Failed to create session for " + dateKey, e);
            return null;
        }
    }

    /**
     * Helper class to hold parsed legacy key data
     */
    private static class LegacyCountKey {
        String dateKey;
        String exerciseId;
        int count;
    }

    /**
     * Force re-migration (for testing/debugging)
     * WARNING: This will create duplicate sessions if called multiple times
     */
    public void forceMigration() {
        prefs.putBoolean(KEY_MIGRATION_COMPLETED, false);
        migrateIfNeeded();
    }
}
