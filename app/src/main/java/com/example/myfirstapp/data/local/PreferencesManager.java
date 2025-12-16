package com.example.myfirstapp.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Set;

/**
 * Low-level wrapper around SharedPreferences
 * Provides type-safe access to key-value storage
 */
public class PreferencesManager {

    private static final String PREFS_NAME = "ExerciseTrackerPrefs";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // String operations
    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }

    public void putString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    // Int operations
    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }

    public void putInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }

    // Long operations
    public long getLong(String key, long defaultValue) {
        return prefs.getLong(key, defaultValue);
    }

    public void putLong(String key, long value) {
        prefs.edit().putLong(key, value).apply();
    }

    // Boolean operations
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    // Float operations
    public float getFloat(String key, float defaultValue) {
        return prefs.getFloat(key, defaultValue);
    }

    public void putFloat(String key, float value) {
        prefs.edit().putFloat(key, value).apply();
    }

    // StringSet operations
    public Set<String> getStringSet(String key, Set<String> defaultValue) {
        return prefs.getStringSet(key, defaultValue);
    }

    public void putStringSet(String key, Set<String> value) {
        prefs.edit().putStringSet(key, value).apply();
    }

    // Utility operations
    public boolean contains(String key) {
        return prefs.contains(key);
    }

    public void remove(String key) {
        prefs.edit().remove(key).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    /**
     * Get all keys in preferences
     * Useful for migration and debugging
     */
    public Set<String> getAllKeys() {
        return prefs.getAll().keySet();
    }

    /**
     * Batch operations - begin transaction
     * Call commit() to save all changes at once
     */
    public Editor edit() {
        return new Editor(prefs.edit());
    }

    /**
     * Editor wrapper for batch operations
     */
    public static class Editor {
        private final SharedPreferences.Editor editor;

        private Editor(SharedPreferences.Editor editor) {
            this.editor = editor;
        }

        public Editor putString(String key, String value) {
            editor.putString(key, value);
            return this;
        }

        public Editor putInt(String key, int value) {
            editor.putInt(key, value);
            return this;
        }

        public Editor putLong(String key, long value) {
            editor.putLong(key, value);
            return this;
        }

        public Editor putBoolean(String key, boolean value) {
            editor.putBoolean(key, value);
            return this;
        }

        public Editor putFloat(String key, float value) {
            editor.putFloat(key, value);
            return this;
        }

        public Editor putStringSet(String key, Set<String> value) {
            editor.putStringSet(key, value);
            return this;
        }

        public Editor remove(String key) {
            editor.remove(key);
            return this;
        }

        public Editor clear() {
            editor.clear();
            return this;
        }

        public void apply() {
            editor.apply();
        }

        public boolean commit() {
            return editor.commit();
        }
    }
}
