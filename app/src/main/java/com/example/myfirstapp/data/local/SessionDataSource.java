package com.example.myfirstapp.data.local;

import com.example.myfirstapp.model.WorkoutSession;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Data source for WorkoutSession CRUD operations
 * Uses Room Database for persistence and PreferencesManager for active session state
 */
public class SessionDataSource {

    private static final String KEY_ACTIVE_SESSION_ID = "active_session_id";

    private final WorkoutSessionDao workoutSessionDao;
    private final PreferencesManager prefs;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public SessionDataSource(WorkoutSessionDao workoutSessionDao, PreferencesManager prefs) {
        this.workoutSessionDao = workoutSessionDao;
        this.prefs = prefs;
    }

    /**
     * Save a workout session
     */
    public void saveSession(WorkoutSession session) {
        if (session == null || session.getId() == null) {
            throw new IllegalArgumentException("Session and session ID cannot be null");
        }
        executor.execute(() -> workoutSessionDao.insert(session));
    }

    /**
     * Get a session by ID
     */
    public WorkoutSession getSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        return workoutSessionDao.getById(sessionId);
    }

    /**
     * Get all sessions
     */
    public List<WorkoutSession> getAllSessions() {
        return workoutSessionDao.getAll();
    }

    /**
     * Delete a session
     */
    public void deleteSession(String sessionId) {
        if (sessionId == null) {
            return;
        }

        executor.execute(() -> {
            workoutSessionDao.deleteById(sessionId);
            
            // Clear active session if this was it
            if (sessionId.equals(getActiveSessionId())) {
                clearActiveSession();
            }
        });
    }

    /**
     * Get active session ID
     */
    public String getActiveSessionId() {
        return prefs.getString(KEY_ACTIVE_SESSION_ID, null);
    }

    /**
     * Get active session
     */
    public WorkoutSession getActiveSession() {
        String activeId = getActiveSessionId();
        if (activeId == null) {
            return null;
        }
        return getSession(activeId);
    }

    /**
     * Set active session ID
     */
    public void setActiveSessionId(String sessionId) {
        if (sessionId == null) {
            clearActiveSession();
        } else {
            prefs.putString(KEY_ACTIVE_SESSION_ID, sessionId);
        }
    }

    /**
     * Clear active session
     */
    public void clearActiveSession() {
        prefs.remove(KEY_ACTIVE_SESSION_ID);
    }

    /**
     * Check if there's an active session
     */
    public boolean hasActiveSession() {
        return getActiveSessionId() != null;
    }

    /**
     * Get sessions within a time range
     */
    public List<WorkoutSession> getSessionsInRange(long startMillis, long endMillis) {
        return workoutSessionDao.getInRange(startMillis, endMillis);
    }
}
