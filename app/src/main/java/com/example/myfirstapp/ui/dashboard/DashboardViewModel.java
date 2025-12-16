package com.example.myfirstapp.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutSession;

import java.util.List;
import java.util.Map;

/**
 * ViewModel for Dashboard screen
 * Provides today's statistics and recent session data
 */
public class DashboardViewModel extends ViewModel {

    private final ExerciseRepository exerciseRepo;
    private final SessionRepository sessionRepo;

    // LiveData for UI
    private final MutableLiveData<Integer> todayTotalReps = new MutableLiveData<>(0);
    private final MutableLiveData<Long> todayTotalDuration = new MutableLiveData<>(0L);
    private final MutableLiveData<Integer> todaySessionCount = new MutableLiveData<>(0);
    private final MutableLiveData<List<WorkoutSession>> recentSessions = new MutableLiveData<>();
    private final MutableLiveData<Map<String, Integer>> todayExerciseCounts = new MutableLiveData<>();
    private final MutableLiveData<Boolean> hasActiveSession = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public DashboardViewModel(ExerciseRepository exerciseRepo, SessionRepository sessionRepo) {
        this.exerciseRepo = exerciseRepo;
        this.sessionRepo = sessionRepo;
        loadDashboardData();
    }

    /**
     * Load all dashboard data
     */
    public void loadDashboardData() {
        try {
            // Load today's statistics
            int totalReps = sessionRepo.getTodayTotalReps();
            long totalDuration = sessionRepo.getTodayTotalDuration();
            List<WorkoutSession> todaySessions = sessionRepo.getTodaySessions();
            Map<String, Integer> exerciseCounts = sessionRepo.getTodayExerciseCounts();

            todayTotalReps.setValue(totalReps);
            todayTotalDuration.setValue(totalDuration);
            todaySessionCount.setValue(todaySessions.size());
            todayExerciseCounts.setValue(exerciseCounts);

            // Load recent sessions (last 5)
            List<WorkoutSession> recent = sessionRepo.getRecentSessions(5);
            recentSessions.setValue(recent);

            // Check for active session
            boolean active = sessionRepo.hasActiveSession();
            hasActiveSession.setValue(active);

        } catch (Exception e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to load dashboard data: " + e.getMessage());
        }
    }

    /**
     * Refresh dashboard data
     */
    public void refresh() {
        loadDashboardData();
    }

    // Getters for LiveData

    public LiveData<Integer> getTodayTotalReps() {
        return todayTotalReps;
    }

    public LiveData<Long> getTodayTotalDuration() {
        return todayTotalDuration;
    }

    public LiveData<Integer> getTodaySessionCount() {
        return todaySessionCount;
    }

    public LiveData<List<WorkoutSession>> getRecentSessions() {
        return recentSessions;
    }

    public LiveData<Map<String, Integer>> getTodayExerciseCounts() {
        return todayExerciseCounts;
    }

    public LiveData<Boolean> getHasActiveSession() {
        return hasActiveSession;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Get display string for today's duration
     */
    public String getTodayDurationString() {
        Long duration = todayTotalDuration.getValue();
        if (duration == null || duration == 0) {
            return "0m";
        }

        long minutes = duration / (60 * 1000);
        if (minutes < 60) {
            return minutes + "m";
        }

        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        return hours + "h " + remainingMinutes + "m";
    }
}
