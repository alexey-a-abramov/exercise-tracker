package com.example.myfirstapp.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.R;
import com.example.myfirstapp.model.WorkoutEntry;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for session history
 */
public class SessionHistoryAdapter extends RecyclerView.Adapter<SessionHistoryAdapter.ViewHolder> {

    private List<WorkoutSession> sessions;
    private final OnSessionActionListener deleteListener;

    public interface OnSessionActionListener {
        void onDelete(String sessionId);
    }

    public SessionHistoryAdapter(List<WorkoutSession> sessions, OnSessionActionListener deleteListener) {
        this.sessions = sessions != null ? sessions : new ArrayList<>();
        this.deleteListener = deleteListener;
    }

    public void updateSessions(List<WorkoutSession> newSessions) {
        this.sessions = newSessions != null ? newSessions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.session_history_item, parent, false);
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

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        TextView tvTime;
        TextView tvExerciseCount;
        TextView tvTotalReps;
        TextView tvDuration;
        TextView tvExercises;

        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvExerciseCount = itemView.findViewById(R.id.tvExerciseCount);
            tvTotalReps = itemView.findViewById(R.id.tvTotalReps);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvExercises = itemView.findViewById(R.id.tvExercises);

            // Long press to delete
            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && deleteListener != null) {
                    WorkoutSession session = sessions.get(position);
                    deleteListener.onDelete(session.getId());
                    return true;
                }
                return false;
            });
        }

        void bind(WorkoutSession session) {
            // Date and time
            tvDate.setText(DateUtils.getRelativeDateString(session.getStartTimeMillis()));
            tvTime.setText(DateUtils.formatTime(session.getStartTimeMillis()));

            // Stats
            tvExerciseCount.setText(session.getExerciseCount() + " exercises");
            tvTotalReps.setText(session.getTotalReps() + " reps");
            tvDuration.setText(DateUtils.formatDuration(session.getDurationMillis()));

            // Exercise list (comma-separated)
            List<WorkoutEntry> entries = session.getEntries();
            if (entries.isEmpty()) {
                tvExercises.setText("No exercises");
            } else {
                StringBuilder exerciseNames = new StringBuilder();
                for (int i = 0; i < entries.size(); i++) {
                    if (i > 0) exerciseNames.append(", ");
                    exerciseNames.append(entries.get(i).getExerciseName())
                            .append(" (")
                            .append(entries.get(i).getCount())
                            .append(")");
                }
                tvExercises.setText(exerciseNames.toString());
            }
        }
    }
}
