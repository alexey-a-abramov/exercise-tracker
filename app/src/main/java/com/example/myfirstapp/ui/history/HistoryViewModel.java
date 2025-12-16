package com.example.myfirstapp.ui.history;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutSession;

import java.util.List;

/**
 * ViewModel for History screen
 * Manages session history display and filtering
 */
public class HistoryViewModel extends ViewModel {

    private final SessionRepository sessionRepo;

    // LiveData
    private final MutableLiveData<List<WorkoutSession>> sessions = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isEmpty = new MutableLiveData<>(true);

    public HistoryViewModel(SessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
        loadSessions();
    }

    /**
     * Load all sessions
     */
    public void loadSessions() {
        try {
            List<WorkoutSession> allSessions = sessionRepo.getAllSessions();
            sessions.setValue(allSessions);
            isEmpty.setValue(allSessions.isEmpty());

        } catch (Exception e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to load sessions: " + e.getMessage());
        }
    }

    /**
     * Delete a session
     */
    public void deleteSession(String sessionId) {
        try {
            sessionRepo.deleteSession(sessionId);
            loadSessions(); // Reload after delete

        } catch (Exception e) {
            e.printStackTrace();
            errorMessage.setValue("Failed to delete session: " + e.getMessage());
        }
    }

    /**
     * Refresh session list
     */
    public void refresh() {
        loadSessions();
    }

    /**
     * Get total session count
     */
    public int getTotalSessionCount() {
        List<WorkoutSession> list = sessions.getValue();
        return list != null ? list.size() : 0;
    }

    // Getters for LiveData

    public LiveData<List<WorkoutSession>> getSessions() {
        return sessions;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsEmpty() {
        return isEmpty;
    }
}
