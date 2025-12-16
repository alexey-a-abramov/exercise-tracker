package com.example.myfirstapp.ui.stats;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myfirstapp.data.repository.SessionRepository;

/**
 * ViewModel for Statistics screen
 * Provides weekly/monthly statistics and chart data
 */
public class StatsViewModel extends ViewModel {

    private final SessionRepository sessionRepo;

    // LiveData
    private final MutableLiveData<int[]> weeklyRepsData = new MutableLiveData<>();
    private final MutableLiveData<int[]> weeklyDurationData = new MutableLiveData<>();
    private final MutableLiveData<Integer> weekTotalReps = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> weekTotalSessions = new MutableLiveData<>(0);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public StatsViewModel(SessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
        loadStats();
    }

    /**
     * Load all statistics
     */
    public void loadStats() {
        try {
            // Get weekly data for charts
            int[] repsData = sessionRepo.getWeeklyRepsStats();
            int[] durationData = sessionRepo.getWeeklyDurationStats();

            weeklyRepsData.setValue(repsData);
            weeklyDurationData.setValue(durationData);

            // Calculate totals
            int totalReps = 0;
            for (int reps : repsData) {
                totalReps += reps;
            }
            weekTotalReps.setValue(totalReps);

            // Get session count for the week
            int sessionCount = sessionRepo.getWeekSessions().size();
            weekTotalSessions.setValue(sessionCount);

        } catch (Exception e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to load statistics: " + e.getMessage());
        }
    }

    /**
     * Refresh statistics
     */
    public void refresh() {
        loadStats();
    }

    /**
     * Get average reps per day for the week
     */
    public int getWeekAverageRepsPerDay() {
        Integer total = weekTotalReps.getValue();
        if (total == null || total == 0) {
            return 0;
        }
        return total / 7;
    }

    /**
     * Get average duration per session for the week (in minutes)
     */
    public int getWeekAverageDurationPerSession() {
        int[] durationData = weeklyDurationData.getValue();
        Integer sessions = weekTotalSessions.getValue();

        if (durationData == null || sessions == null || sessions == 0) {
            return 0;
        }

        int totalMinutes = 0;
        for (int minutes : durationData) {
            totalMinutes += minutes;
        }

        return totalMinutes / sessions;
    }

    /**
     * Get day labels for charts (Mon, Tue, Wed, etc.)
     */
    public String[] getDayLabels() {
        return new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    }

    // Getters for LiveData

    public LiveData<int[]> getWeeklyRepsData() {
        return weeklyRepsData;
    }

    public LiveData<int[]> getWeeklyDurationData() {
        return weeklyDurationData;
    }

    public LiveData<Integer> getWeekTotalReps() {
        return weekTotalReps;
    }

    public LiveData<Integer> getWeekTotalSessions() {
        return weekTotalSessions;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
}
