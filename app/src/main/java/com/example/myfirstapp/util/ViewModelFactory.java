package com.example.myfirstapp.util;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.ui.dashboard.DashboardViewModel;
import com.example.myfirstapp.ui.history.HistoryViewModel;
import com.example.myfirstapp.ui.session.ActiveSessionViewModel;
import com.example.myfirstapp.ui.stats.StatsViewModel;

/**
 * Factory for creating ViewModels with repository dependencies
 * Implements ViewModel dependency injection
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final ExerciseRepository exerciseRepository;
    private final SessionRepository sessionRepository;

    public ViewModelFactory(ExerciseRepository exerciseRepository,
                           SessionRepository sessionRepository) {
        this.exerciseRepository = exerciseRepository;
        this.sessionRepository = sessionRepository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(exerciseRepository, sessionRepository);
        } else if (modelClass.isAssignableFrom(ActiveSessionViewModel.class)) {
            return (T) new ActiveSessionViewModel(exerciseRepository, sessionRepository);
        } else if (modelClass.isAssignableFrom(HistoryViewModel.class)) {
            return (T) new HistoryViewModel(sessionRepository);
        } else if (modelClass.isAssignableFrom(StatsViewModel.class)) {
            return (T) new StatsViewModel(sessionRepository);
        }

        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
