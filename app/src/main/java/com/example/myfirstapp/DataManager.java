package com.example.myfirstapp;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DataManager {
    private static final String PREF_NAME = "ExerciseTrackerPrefs";
    private static final String KEY_EXERCISES = "exercises_list";
    private static final String KEY_COUNT_PREFIX = "count_";

    private SharedPreferences prefs;
    private Context context;

    public DataManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Get current date in yyyy-MM-dd format
    public String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return dateFormat.format(new Date());
    }

    // Load exercises from SharedPreferences
    public List<Exercise> loadExercises() {
        List<Exercise> exercises = new ArrayList<>();

        try {
            if (prefs == null) {
                return exercises;
            }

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
                    // Return empty list if JSON is corrupted
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return exercises;
    }

    // Save exercises to SharedPreferences
    public void saveExercises(List<Exercise> exercises) {
        try {
            if (prefs == null || exercises == null) {
                return;
            }

            JSONArray jsonArray = new JSONArray();

            for (Exercise exercise : exercises) {
                if (exercise != null) {
                    try {
                        JSONObject jsonObject = exercise.toJSON();
                        if (jsonObject != null) {
                            jsonArray.put(jsonObject);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        // Skip this exercise if it can't be converted
                    }
                }
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(KEY_EXERCISES, jsonArray.toString());
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get count for a specific exercise for today
    public int getCountForToday(String exerciseId) {
        try {
            if (prefs == null || exerciseId == null) {
                return 0;
            }
            String key = KEY_COUNT_PREFIX + getCurrentDate() + "_" + exerciseId;
            return prefs.getInt(key, 0);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Save count for a specific exercise for today
    public void saveCountForToday(String exerciseId, int count) {
        try {
            if (prefs == null || exerciseId == null) {
                return;
            }
            String key = KEY_COUNT_PREFIX + getCurrentDate() + "_" + exerciseId;
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt(key, count);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Initialize default exercises on first run
    public void initializeDefaultExercises() {
        List<Exercise> defaultExercises = new ArrayList<>();
        defaultExercises.add(new Exercise("pushups", "Push-ups", false));
        defaultExercises.add(new Exercise("squats", "Squats", false));
        defaultExercises.add(new Exercise("situps", "Sit-ups", false));
        defaultExercises.add(new Exercise("plank", "Plank (seconds)", false));
        defaultExercises.add(new Exercise("jumping_jacks", "Jumping Jacks", false));

        saveExercises(defaultExercises);
    }
}
