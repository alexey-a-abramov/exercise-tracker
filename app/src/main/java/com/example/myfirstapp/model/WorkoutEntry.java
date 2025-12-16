package com.example.myfirstapp.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Represents a single exercise entry within a workout session
 */
public class WorkoutEntry {
    private String exerciseId;
    private String exerciseName;
    private int count;

    public WorkoutEntry(String exerciseId, String exerciseName, int count) {
        this.exerciseId = exerciseId;
        this.exerciseName = exerciseName;
        this.count = count;
    }

    public String getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(String exerciseId) {
        this.exerciseId = exerciseId;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    // JSON serialization
    public JSONObject toJSON() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("exerciseId", exerciseId);
        json.put("exerciseName", exerciseName);
        json.put("count", count);
        return json;
    }

    public static WorkoutEntry fromJSON(JSONObject json) throws JSONException {
        String exerciseId = json.getString("exerciseId");
        String exerciseName = json.getString("exerciseName");
        int count = json.getInt("count");
        return new WorkoutEntry(exerciseId, exerciseName, count);
    }
}
