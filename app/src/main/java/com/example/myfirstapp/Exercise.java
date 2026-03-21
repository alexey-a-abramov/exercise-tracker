package com.example.myfirstapp;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import org.json.JSONException;
import org.json.JSONObject;

@Entity(tableName = "exercises")
public class Exercise {

    public enum Type {
        REPS,  // Count-based (push-ups, squats, etc.)
        TIME   // Time-based (plank, etc.)
    }

    @PrimaryKey
    @NonNull
    private String id;
    private String name;
    private boolean isCustom;
    private Type type;
    private int timeIncrementSeconds; // For TIME type: how many seconds per increment

    public Exercise(@NonNull String id, String name, boolean isCustom) {
        this(id, name, isCustom, Type.REPS, 1);
    }

    public Exercise(@NonNull String id, String name, boolean isCustom, Type type, int timeIncrementSeconds) {
        this.id = id;
        this.name = name;
        this.isCustom = isCustom;
        this.type = type;
        this.timeIncrementSeconds = timeIncrementSeconds;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCustom(boolean custom) {
        isCustom = custom;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public int getTimeIncrementSeconds() {
        return timeIncrementSeconds;
    }

    public void setTimeIncrementSeconds(int timeIncrementSeconds) {
        this.timeIncrementSeconds = timeIncrementSeconds;
    }

    /**
     * Get display unit for this exercise
     */
    public String getDisplayUnit() {
        if (type == Type.TIME) {
            return timeIncrementSeconds + "s";
        } else {
            return "rep";
        }
    }

    /**
     * Format count for display
     */
    public String formatCount(int count) {
        if (type == Type.TIME) {
            int totalSeconds = count * timeIncrementSeconds;
            if (totalSeconds < 60) {
                return totalSeconds + "s";
            } else {
                int minutes = totalSeconds / 60;
                int seconds = totalSeconds % 60;
                return String.format("%d:%02d", minutes, seconds);
            }
        } else {
            return count + " reps";
        }
    }

    // Convert to JSON
    public JSONObject toJSON() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("isCustom", isCustom);
        json.put("type", type.name());
        json.put("timeIncrementSeconds", timeIncrementSeconds);
        return json;
    }

    // Create from JSON
    public static Exercise fromJSON(JSONObject json) throws JSONException {
        String id = json.getString("id");
        String name = json.getString("name");
        boolean isCustom = json.getBoolean("isCustom");

        // Handle legacy exercises without type field
        Type type = Type.REPS;
        int timeIncrementSeconds = 1;

        if (json.has("type")) {
            type = Type.valueOf(json.getString("type"));
        }
        if (json.has("timeIncrementSeconds")) {
            timeIncrementSeconds = json.getInt("timeIncrementSeconds");
        }

        return new Exercise(id, name, isCustom, type, timeIncrementSeconds);
    }
}
