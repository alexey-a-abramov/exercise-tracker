package com.example.myfirstapp.ui.session;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutEntry;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.DateUtils;

import org.json.JSONException;

import java.util.List;

/**
 * ViewModel for Active Session screen
 * Manages workout session, timer, and exercise list
 */
public class ActiveSessionViewModel extends ViewModel {

    private final ExerciseRepository exerciseRepo;
    private final SessionRepository sessionRepo;

    // Session state
    private final MutableLiveData<WorkoutSession> activeSession = new MutableLiveData<>();
    private final MutableLiveData<String> elapsedTime = new MutableLiveData<>("00:00");
    private final MutableLiveData<List<Exercise>> availableExercises = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> sessionFinished = new MutableLiveData<>(false);

    // Timer
    private Handler timerHandler;
    private Runnable timerRunnable;
    private boolean timerRunning = false;

    public ActiveSessionViewModel(ExerciseRepository exerciseRepo, SessionRepository sessionRepo) {
        this.exerciseRepo = exerciseRepo;
        this.sessionRepo = sessionRepo;
        initializeTimer();
        loadAvailableExercises();
    }

    /**
     * Initialize or load active session
     */
    public void initializeSession() {
        try {
            WorkoutSession session;

            // Check if there's already an active session
            if (sessionRepo.hasActiveSession()) {
                session = sessionRepo.getActiveSession();
            } else {
                // Start a new session
                session = sessionRepo.startNewSession();
            }

            activeSession.setValue(session);
            startTimer();

        } catch (JSONException e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to initialize session: " + e.getMessage());
        }
    }

    /**
     * Load available exercises
     */
    private void loadAvailableExercises() {
        List<Exercise> exercises = exerciseRepo.loadExercises();
        availableExercises.setValue(exercises);
    }

    /**
     * Initialize timer
     */
    private void initializeTimer() {
        timerHandler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                updateElapsedTime();
                if (timerRunning) {
                    timerHandler.postDelayed(this, 1000); // Update every second
                }
            }
        };
    }

    /**
     * Start timer
     */
    private void startTimer() {
        if (!timerRunning) {
            timerRunning = true;
            timerHandler.post(timerRunnable);
        }
    }

    /**
     * Stop timer
     */
    private void stopTimer() {
        timerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
    }

    /**
     * Update elapsed time display
     */
    private void updateElapsedTime() {
        WorkoutSession session = activeSession.getValue();
        if (session != null) {
            long duration = session.getDurationMillis();
            String timeString = DateUtils.formatDuration(duration);
            elapsedTime.setValue(timeString);
        }
    }

    /**
     * Add exercise to session
     */
    public void addExercise(String exerciseId, String exerciseName, int count) {
        try {
            sessionRepo.addExerciseToActiveSession(exerciseId, exerciseName, count);

            // Reload active session to get updated data
            WorkoutSession session = sessionRepo.getActiveSession();
            activeSession.setValue(session);

        } catch (JSONException e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to add exercise: " + e.getMessage());
        }
    }

    /**
     * Update exercise count in session
     */
    public void updateExerciseCount(int entryIndex, int newCount) {
        try {
            sessionRepo.updateExerciseInActiveSession(entryIndex, newCount);

            // Reload active session
            WorkoutSession session = sessionRepo.getActiveSession();
            activeSession.setValue(session);

        } catch (JSONException e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to update exercise: " + e.getMessage());
        }
    }

    /**
     * Remove exercise from session
     */
    public void removeExercise(int entryIndex) {
        try {
            sessionRepo.removeExerciseFromActiveSession(entryIndex);

            // Reload active session
            WorkoutSession session = sessionRepo.getActiveSession();
            activeSession.setValue(session);

        } catch (JSONException e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to remove exercise: " + e.getMessage());
        }
    }

    /**
     * Finish session
     */
    public void finishSession() {
        try {
            stopTimer();
            sessionRepo.finishActiveSession();
            sessionFinished.setValue(true);

        } catch (JSONException e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to finish session: " + e.getMessage());
        }
    }

    /**
     * Cancel session
     */
    public void cancelSession() {
        stopTimer();
        sessionRepo.cancelActiveSession();
        sessionFinished.setValue(true);
    }

    /**
     * Get total reps in current session
     */
    public int getTotalReps() {
        WorkoutSession session = activeSession.getValue();
        return session != null ? session.getTotalReps() : 0;
    }

    /**
     * Get exercise count in current session
     */
    public int getExerciseCount() {
        WorkoutSession session = activeSession.getValue();
        return session != null ? session.getExerciseCount() : 0;
    }

    // Getters for LiveData

    public LiveData<WorkoutSession> getActiveSession() {
        return activeSession;
    }

    public LiveData<String> getElapsedTime() {
        return elapsedTime;
    }

    public LiveData<List<Exercise>> getAvailableExercises() {
        return availableExercises;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getSessionFinished() {
        return sessionFinished;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopTimer();
    }
}
