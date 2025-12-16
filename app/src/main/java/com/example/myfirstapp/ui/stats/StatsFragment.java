package com.example.myfirstapp.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myfirstapp.ExerciseTrackerApp;
import com.example.myfirstapp.R;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.util.ViewModelFactory;

/**
 * Stats fragment showing weekly statistics and charts
 */
public class StatsFragment extends Fragment {

    private StatsViewModel viewModel;

    private TextView tvWeekTotalReps;
    private TextView tvWeekTotalSessions;
    private ChartView chartWeeklyReps;
    private ChartView chartWeeklyDuration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        tvWeekTotalReps = view.findViewById(R.id.tvWeekTotalReps);
        tvWeekTotalSessions = view.findViewById(R.id.tvWeekTotalSessions);
        chartWeeklyReps = view.findViewById(R.id.chartWeeklyReps);
        chartWeeklyDuration = view.findViewById(R.id.chartWeeklyDuration);

        // Initialize ViewModel
        ExerciseTrackerApp app = (ExerciseTrackerApp) requireActivity().getApplication();
        SessionRepository sessionRepo = app.getSessionRepository();

        ViewModelFactory factory = new ViewModelFactory(null, sessionRepo);
        viewModel = new ViewModelProvider(this, factory).get(StatsViewModel.class);

        // Observe LiveData
        observeViewModel();
    }

    private void observeViewModel() {
        // Observe week totals
        viewModel.getWeekTotalReps().observe(getViewLifecycleOwner(), total -> {
            if (total != null) {
                tvWeekTotalReps.setText(String.valueOf(total));
            }
        });

        viewModel.getWeekTotalSessions().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                tvWeekTotalSessions.setText(String.valueOf(count));
            }
        });

        // Observe weekly reps data
        viewModel.getWeeklyRepsData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                chartWeeklyReps.setData(data, viewModel.getDayLabels());
            }
        });

        // Observe weekly duration data
        viewModel.getWeeklyDurationData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                chartWeeklyDuration.setData(data, viewModel.getDayLabels());
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment becomes visible
        if (viewModel != null) {
            viewModel.refresh();
        }
    }
}
