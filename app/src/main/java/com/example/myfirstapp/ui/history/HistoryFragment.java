package com.example.myfirstapp.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.ExerciseTrackerApp;
import com.example.myfirstapp.R;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.util.ViewModelFactory;

import java.util.ArrayList;

/**
 * History fragment showing all workout sessions
 */
public class HistoryFragment extends Fragment {

    private HistoryViewModel viewModel;

    private RecyclerView rvHistory;
    private LinearLayout llEmptyState;

    private SessionHistoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        rvHistory = view.findViewById(R.id.rvHistory);
        llEmptyState = view.findViewById(R.id.llEmptyState);

        // Setup RecyclerView
        adapter = new SessionHistoryAdapter(new ArrayList<>(), this::onDeleteClicked);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHistory.setAdapter(adapter);

        // Initialize ViewModel
        ExerciseTrackerApp app = (ExerciseTrackerApp) requireActivity().getApplication();
        SessionRepository sessionRepo = app.getSessionRepository();

        ViewModelFactory factory = new ViewModelFactory(null, sessionRepo);
        viewModel = new ViewModelProvider(this, factory).get(HistoryViewModel.class);

        // Observe LiveData
        observeViewModel();
    }

    private void observeViewModel() {
        // Observe sessions
        viewModel.getSessions().observe(getViewLifecycleOwner(), sessions -> {
            if (sessions != null) {
                adapter.updateSessions(sessions);
            }
        });

        // Observe empty state
        viewModel.getIsEmpty().observe(getViewLifecycleOwner(), isEmpty -> {
            if (isEmpty != null) {
                if (isEmpty) {
                    rvHistory.setVisibility(View.GONE);
                    llEmptyState.setVisibility(View.VISIBLE);
                } else {
                    rvHistory.setVisibility(View.VISIBLE);
                    llEmptyState.setVisibility(View.GONE);
                }
            }
        });
    }

    private void onDeleteClicked(String sessionId) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_session)
                .setMessage("Delete this workout session?")
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    viewModel.deleteSession(sessionId);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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
