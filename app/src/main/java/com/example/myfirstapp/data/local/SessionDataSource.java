package com.example.myfirstapp.data.local;

import com.example.myfirstapp.model.WorkoutSession;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data source for WorkoutSession CRUD operations
 * Uses PreferencesManager for persistence
 */
public class SessionDataSource {

    private static final String KEY_SESSIONS_LIST = "sessions_list";
    private static final String KEY_SESSION_PREFIX = "session_";
    private static final String KEY_ACTIVE_SESSION_ID = "active_session_id";

    private final PreferencesManager prefs;

    public SessionDataSource(PreferencesManager prefs) {
        this.prefs = prefs;
    }

    /**
     * Save a workout session
     * Adds to sessions list if new, updates if existing
     */
    public void saveSession(WorkoutSession session) throws JSONException {
        if (session == null || session.getId() == null) {
            throw new IllegalArgumentException("Session and session ID cannot be null");
        }

        // Save session JSON
        String key = KEY_SESSION_PREFIX + session.getId();
        JSONObject json = session.toJSON();
        prefs.putString(key, json.toString());

        // Add to sessions list if not already present
        Set<String> sessionIds = getSessionIds();
        if (!sessionIds.contains(session.getId())) {
            sessionIds.add(session.getId());
            saveSessionIds(sessionIds);
        }
    }

    /**
     * Get a session by ID
     */
    public WorkoutSession getSession(String sessionId) throws JSONException {
        if (sessionId == null) {
            return null;
        }

        String key = KEY_SESSION_PREFIX + sessionId;
        String json = prefs.getString(key, null);

        if (json == null) {
            return null;
        }

        return WorkoutSession.fromJSON(new JSONObject(json));
    }

    /**
     * Get all session IDs
     */
    public Set<String> getSessionIds() {
        String json = prefs.getString(KEY_SESSIONS_LIST, null);

        if (json == null) {
            return new HashSet<>();
        }

        try {
            JSONArray array = new JSONArray(json);
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < array.length(); i++) {
                ids.add(array.getString(i));
            }
            return ids;
        } catch (JSONException e) {
            e.printStackTrace();
            return new HashSet<>();
        }
    }

    /**
     * Get all sessions
     */
    public List<WorkoutSession> getAllSessions() {
        List<WorkoutSession> sessions = new ArrayList<>();
        Set<String> sessionIds = getSessionIds();

        for (String id : sessionIds) {
            try {
                WorkoutSession session = getSession(id);
                if (session != null) {
                    sessions.add(session);
                }
            } catch (JSONException e) {
                e.printStackTrace();
                // Skip corrupted sessions
            }
        }

        return sessions;
    }

    /**
     * Delete a session
     */
    public void deleteSession(String sessionId) {
        if (sessionId == null) {
            return;
        }

        // Remove session data
        String key = KEY_SESSION_PREFIX + sessionId;
        prefs.remove(key);

        // Remove from sessions list
        Set<String> sessionIds = getSessionIds();
        if (sessionIds.remove(sessionId)) {
            saveSessionIds(sessionIds);
        }

        // Clear active session if this was it
        if (sessionId.equals(getActiveSessionId())) {
            clearActiveSession();
        }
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
    public WorkoutSession getActiveSession() throws JSONException {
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
     * Save session IDs list
     */
    private void saveSessionIds(Set<String> sessionIds) {
        try {
            JSONArray array = new JSONArray();
            for (String id : sessionIds) {
                array.put(id);
            }
            prefs.putString(KEY_SESSIONS_LIST, array.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Get sessions within a time range
     */
    public List<WorkoutSession> getSessionsInRange(long startMillis, long endMillis) {
        List<WorkoutSession> allSessions = getAllSessions();
        List<WorkoutSession> filtered = new ArrayList<>();

        for (WorkoutSession session : allSessions) {
            long sessionTime = session.getStartTimeMillis();
            if (sessionTime >= startMillis && sessionTime <= endMillis) {
                filtered.add(session);
            }
        }

        return filtered;
    }

    /**
     * Clear all sessions (use with caution)
     */
    public void clearAllSessions() {
        Set<String> sessionIds = getSessionIds();
        for (String id : sessionIds) {
            String key = KEY_SESSION_PREFIX + id;
            prefs.remove(key);
        }
        prefs.remove(KEY_SESSIONS_LIST);
        clearActiveSession();
    }
}
