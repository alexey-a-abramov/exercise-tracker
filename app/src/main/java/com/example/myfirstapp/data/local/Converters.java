package com.example.myfirstapp.data.local;

import androidx.room.TypeConverter;

import com.example.myfirstapp.model.WorkoutEntry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Converters {

    @TypeConverter
    public static String fromWorkoutEntryList(List<WorkoutEntry> entries) {
        if (entries == null) {
            return null;
        }
        JSONArray array = new JSONArray();
        for (WorkoutEntry entry : entries) {
            try {
                array.put(entry.toJSON());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return array.toString();
    }

    @TypeConverter
    public static List<WorkoutEntry> toWorkoutEntryList(String entriesString) {
        if (entriesString == null) {
            return null;
        }
        List<WorkoutEntry> entries = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(entriesString);
            for (int i = 0; i < array.length(); i++) {
                entries.add(WorkoutEntry.fromJSON(array.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return entries;
    }
}
