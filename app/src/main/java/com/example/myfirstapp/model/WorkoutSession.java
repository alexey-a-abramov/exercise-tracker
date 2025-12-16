package com.example.myfirstapp.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a workout session with start/end time and list of exercises
 */
public class WorkoutSession {
    private String id;
    private long startTimeMillis;
    private long endTimeMillis;  // 0 if in progress
    private List<WorkoutEntry> entries;

    public WorkoutSession() {
        this.id = UUID.randomUUID().toString();
        this.startTimeMillis = System.currentTimeMillis();
        this.endTimeMillis = 0;
        this.entries = new ArrayList<>();
    }

    public WorkoutSession(String id, long startTimeMillis, long endTimeMillis, List<WorkoutEntry> entries) {
        this.id = id;
        this.startTimeMillis = startTimeMillis;
        this.endTimeMillis = endTimeMillis;
        this.entries = entries != null ? entries : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public void setStartTimeMillis(long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    public long getEndTimeMillis() {
        return endTimeMillis;
    }

    public void setEndTimeMillis(long endTimeMillis) {
        this.endTimeMillis = endTimeMillis;
    }

    public List<WorkoutEntry> getEntries() {
        return entries;
    }

    public void setEntries(List<WorkoutEntry> entries) {
        this.entries = entries;
    }

    // Computed properties
    public long getDurationMillis() {
        if (endTimeMillis == 0) {
            // Session still in progress
            return System.currentTimeMillis() - startTimeMillis;
        }
        return endTimeMillis - startTimeMillis;
    }

    public boolean isInProgress() {
        return endTimeMillis == 0;
    }

    public int getTotalReps() {
        int total = 0;
        for (WorkoutEntry entry : entries) {
            total += entry.getCount();
        }
        return total;
    }

    public int getExerciseCount() {
        return entries.size();
    }

    // JSON serialization
    public JSONObject toJSON() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("startTimeMillis", startTimeMillis);
        json.put("endTimeMillis", endTimeMillis);

        JSONArray entriesArray = new JSONArray();
        for (WorkoutEntry entry : entries) {
            entriesArray.put(entry.toJSON());
        }
        json.put("entries", entriesArray);

        return json;
    }

    public static WorkoutSession fromJSON(JSONObject json) throws JSONException {
        String id = json.getString("id");
        long startTimeMillis = json.getLong("startTimeMillis");
        long endTimeMillis = json.getLong("endTimeMillis");

        List<WorkoutEntry> entries = new ArrayList<>();
        JSONArray entriesArray = json.getJSONArray("entries");
        for (int i = 0; i < entriesArray.length(); i++) {
            JSONObject entryJson = entriesArray.getJSONObject(i);
            entries.add(WorkoutEntry.fromJSON(entryJson));
        }

        return new WorkoutSession(id, startTimeMillis, endTimeMillis, entries);
    }
}
