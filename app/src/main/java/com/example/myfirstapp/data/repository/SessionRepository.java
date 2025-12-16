package com.example.myfirstapp.data.repository;

import com.example.myfirstapp.data.local.SessionDataSource;
import com.example.myfirstapp.model.WorkoutEntry;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.DateUtils;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * High-level repository for workout session operations
 * Provides business logic and aggregations
 */
public class SessionRepository {

    private final SessionDataSource dataSource;

    public SessionRepository(SessionDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ========================
    // Basic CRUD Operations
    // ========================

    /**
     * Save a workout session
     */
    public void saveSession(WorkoutSession session) throws JSONException {
        dataSource.saveSession(session);
    }

    /**
     * Get a session by ID
     */
    public WorkoutSession getSession(String sessionId) throws JSONException {
        return dataSource.getSession(sessionId);
    }

    /**
     * Delete a session
     */
    public void deleteSession(String sessionId) {
        dataSource.deleteSession(sessionId);
    }

    /**
     * Get all sessions sorted by start time (newest first)
     */
    public List<WorkoutSession> getAllSessions() {
        List<WorkoutSession> sessions = dataSource.getAllSessions();
        Collections.sort(sessions, new Comparator<WorkoutSession>() {
            @Override
            public int compare(WorkoutSession s1, WorkoutSession s2) {
                return Long.compare(s2.getStartTimeMillis(), s1.getStartTimeMillis());
            }
        });
        return sessions;
    }

    // ========================
    // Active Session Management
    // ========================

    /**
     * Start a new workout session
     */
    public WorkoutSession startNewSession() throws JSONException {
        WorkoutSession session = new WorkoutSession();
        dataSource.saveSession(session);
        dataSource.setActiveSessionId(session.getId());
        return session;
    }

    /**
     * Get active session
     */
    public WorkoutSession getActiveSession() throws JSONException {
        return dataSource.getActiveSession();
    }

    /**
     * Check if there's an active session
     */
    public boolean hasActiveSession() {
        return dataSource.hasActiveSession();
    }

    /**
     * Add exercise to active session
     */
    public void addExerciseToActiveSession(String exerciseId, String exerciseName, int count) throws JSONException {
        WorkoutSession session = dataSource.getActiveSession();
        if (session == null) {
            throw new IllegalStateException("No active session");
        }

        WorkoutEntry entry = new WorkoutEntry(exerciseId, exerciseName, count);
        session.getEntries().add(entry);
        dataSource.saveSession(session);
    }

    /**
     * Update exercise in active session
     */
    public void updateExerciseInActiveSession(int entryIndex, int newCount) throws JSONException {
        WorkoutSession session = dataSource.getActiveSession();
        if (session == null) {
            throw new IllegalStateException("No active session");
        }

        if (entryIndex >= 0 && entryIndex < session.getEntries().size()) {
            session.getEntries().get(entryIndex).setCount(newCount);
            dataSource.saveSession(session);
        }
    }

    /**
     * Remove exercise from active session
     */
    public void removeExerciseFromActiveSession(int entryIndex) throws JSONException {
        WorkoutSession session = dataSource.getActiveSession();
        if (session == null) {
            throw new IllegalStateException("No active session");
        }

        if (entryIndex >= 0 && entryIndex < session.getEntries().size()) {
            session.getEntries().remove(entryIndex);
            dataSource.saveSession(session);
        }
    }

    /**
     * Finish active session
     */
    public WorkoutSession finishActiveSession() throws JSONException {
        WorkoutSession session = dataSource.getActiveSession();
        if (session == null) {
            throw new IllegalStateException("No active session");
        }

        session.setEndTimeMillis(System.currentTimeMillis());
        dataSource.saveSession(session);
        dataSource.clearActiveSession();
        return session;
    }

    /**
     * Cancel active session
     */
    public void cancelActiveSession() {
        String activeId = dataSource.getActiveSessionId();
        if (activeId != null) {
            dataSource.deleteSession(activeId);
        }
    }

    // ========================
    // Query & Aggregation
    // ========================

    /**
     * Get sessions for today
     */
    public List<WorkoutSession> getTodaySessions() {
        long startOfDay = DateUtils.getStartOfDay(System.currentTimeMillis());
        long endOfDay = DateUtils.getEndOfDay(System.currentTimeMillis());
        return dataSource.getSessionsInRange(startOfDay, endOfDay);
    }

    /**
     * Get sessions for a specific date
     */
    public List<WorkoutSession> getSessionsForDate(long dateMillis) {
        long startOfDay = DateUtils.getStartOfDay(dateMillis);
        long endOfDay = DateUtils.getEndOfDay(dateMillis);
        return dataSource.getSessionsInRange(startOfDay, endOfDay);
    }

    /**
     * Get sessions for current week
     */
    public List<WorkoutSession> getWeekSessions() {
        long startOfWeek = DateUtils.getStartOfWeek(System.currentTimeMillis());
        long endOfWeek = DateUtils.getEndOfWeek(System.currentTimeMillis());
        return dataSource.getSessionsInRange(startOfWeek, endOfWeek);
    }

    /**
     * Get total reps for today
     */
    public int getTodayTotalReps() {
        List<WorkoutSession> todaySessions = getTodaySessions();
        int total = 0;
        for (WorkoutSession session : todaySessions) {
            total += session.getTotalReps();
        }
        return total;
    }

    /**
     * Get total duration for today (in milliseconds)
     */
    public long getTodayTotalDuration() {
        List<WorkoutSession> todaySessions = getTodaySessions();
        long total = 0;
        for (WorkoutSession session : todaySessions) {
            if (!session.isInProgress()) {
                total += session.getDurationMillis();
            }
        }
        return total;
    }

    /**
     * Get exercise counts for today
     * Returns map of exercise name -> total count
     */
    public Map<String, Integer> getTodayExerciseCounts() {
        List<WorkoutSession> todaySessions = getTodaySessions();
        Map<String, Integer> counts = new HashMap<>();

        for (WorkoutSession session : todaySessions) {
            for (WorkoutEntry entry : session.getEntries()) {
                String name = entry.getExerciseName();
                int current = counts.containsKey(name) ? counts.get(name) : 0;
                counts.put(name, current + entry.getCount());
            }
        }

        return counts;
    }

    /**
     * Get weekly statistics
     * Returns array of 7 days (Mon-Sun) with total reps for each day
     */
    public int[] getWeeklyRepsStats() {
        int[] stats = new int[7];
        long now = System.currentTimeMillis();

        for (int i = 0; i < 7; i++) {
            // Calculate day offset (0 = today, -1 = yesterday, etc.)
            long dayMillis = now - (i * 24 * 60 * 60 * 1000);
            List<WorkoutSession> daySessions = getSessionsForDate(dayMillis);

            int totalReps = 0;
            for (WorkoutSession session : daySessions) {
                totalReps += session.getTotalReps();
            }

            stats[6 - i] = totalReps; // Reverse order so [0] = oldest, [6] = today
        }

        return stats;
    }

    /**
     * Get weekly duration statistics (in minutes)
     */
    public int[] getWeeklyDurationStats() {
        int[] stats = new int[7];
        long now = System.currentTimeMillis();

        for (int i = 0; i < 7; i++) {
            long dayMillis = now - (i * 24 * 60 * 60 * 1000);
            List<WorkoutSession> daySessions = getSessionsForDate(dayMillis);

            long totalMillis = 0;
            for (WorkoutSession session : daySessions) {
                if (!session.isInProgress()) {
                    totalMillis += session.getDurationMillis();
                }
            }

            stats[6 - i] = (int) (totalMillis / (60 * 1000)); // Convert to minutes
        }

        return stats;
    }

    /**
     * Get recent sessions (last N sessions)
     */
    public List<WorkoutSession> getRecentSessions(int limit) {
        List<WorkoutSession> all = getAllSessions();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }

    /**
     * Get total number of sessions
     */
    public int getTotalSessionCount() {
        return dataSource.getSessionIds().size();
    }

    /**
     * Check if any sessions exist
     */
    public boolean hasSessions() {
        return getTotalSessionCount() > 0;
    }
}
