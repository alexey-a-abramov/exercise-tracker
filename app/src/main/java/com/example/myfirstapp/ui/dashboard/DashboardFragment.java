package com.example.myfirstapp.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.ExerciseTrackerApp;
import com.example.myfirstapp.R;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.ViewModelFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard fragment showing today's summary and recent sessions
 */
public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;

    private TextView tvTotalReps;
    private TextView tvDuration;
    private TextView tvSessionCount;
    private RecyclerView rvRecentSessions;
    private TextView tvEmptyState;

    private RecentSessionsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        tvTotalReps = view.findViewById(R.id.tvTotalReps);
        tvDuration = view.findViewById(R.id.tvDuration);
        tvSessionCount = view.findViewById(R.id.tvSessionCount);
        rvRecentSessions = view.findViewById(R.id.rvRecentSessions);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        // Setup RecyclerView
        adapter = new RecentSessionsAdapter(new ArrayList<>());
        rvRecentSessions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecentSessions.setAdapter(adapter);

        // Initialize ViewModel
        ExerciseTrackerApp app = (ExerciseTrackerApp) requireActivity().getApplication();
        ExerciseRepository exerciseRepo = app.getExerciseRepository();
        SessionRepository sessionRepo = app.getSessionRepository();

        ViewModelFactory factory = new ViewModelFactory(exerciseRepo, sessionRepo);
        viewModel = new ViewModelProvider(this, factory).get(DashboardViewModel.class);

        // Observe LiveData
        observeViewModel();
    }

    private void observeViewModel() {
        // Observe total reps
        viewModel.getTodayTotalReps().observe(getViewLifecycleOwner(), reps -> {
            if (reps != null) {
                tvTotalReps.setText(String.valueOf(reps));
            }
        });

        // Observe duration
        viewModel.getTodayTotalDuration().observe(getViewLifecycleOwner(), duration -> {
            if (duration != null) {
                tvDuration.setText(viewModel.getTodayDurationString());
            }
        });

        // Observe session count
        viewModel.getTodaySessionCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                tvSessionCount.setText(String.valueOf(count));

                // Show/hide empty state
                if (count == 0) {
                    rvRecentSessions.setVisibility(View.GONE);
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    rvRecentSessions.setVisibility(View.VISIBLE);
                    tvEmptyState.setVisibility(View.GONE);
                }
            }
        });

        // Observe recent sessions
        viewModel.getRecentSessions().observe(getViewLifecycleOwner(), sessions -> {
            if (sessions != null) {
                adapter.updateSessions(sessions);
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

    /**
     * Simple adapter for recent sessions preview
     */
    private static class RecentSessionsAdapter extends RecyclerView.Adapter<RecentSessionsAdapter.ViewHolder> {

        private List<WorkoutSession> sessions;

        public RecentSessionsAdapter(List<WorkoutSession> sessions) {
            this.sessions = sessions;
        }

        public void updateSessions(List<WorkoutSession> newSessions) {
            this.sessions = newSessions;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            WorkoutSession session = sessions.get(position);
            holder.bind(session);
        }

        @Override
        public int getItemCount() {
            return sessions.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView text1;
            TextView text2;

            ViewHolder(View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);
            }

            void bind(WorkoutSession session) {
                // Format: "X exercises, Y reps"
                String line1 = session.getExerciseCount() + " exercises, " +
                        session.getTotalReps() + " total reps";
                text1.setText(line1);

                // Format: "Duration: MM:SS"
                String duration = com.example.myfirstapp.util.DateUtils.formatDuration(
                        session.getDurationMillis());
                String line2 = "Duration: " + duration;
                text2.setText(line2);
            }
        }
    }
}
