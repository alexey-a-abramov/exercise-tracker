package com.example.myfirstapp.ui.session;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.Exercise;
import com.example.myfirstapp.ExerciseTrackerApp;
import com.example.myfirstapp.R;
import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;
import com.example.myfirstapp.model.WorkoutSession;
import com.example.myfirstapp.util.OpenAIClient;
import com.example.myfirstapp.util.ViewModelFactory;
import com.example.myfirstapp.util.VoiceInputManager;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity for active workout session
 * Shows timer, exercise list, and controls
 */
public class ActiveSessionActivity extends AppCompatActivity {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;

    private ActiveSessionViewModel viewModel;

    private TextView tvElapsedTime;
    private TextView tvExerciseCount;
    private TextView tvTotalReps;
    private RecyclerView rvExercises;
    private TextView tvEmptyState;
    private MaterialButton btnVoiceInput;
    private MaterialButton btnAddExercise;
    private MaterialButton btnFinish;
    private MaterialButton btnCancel;

    private SessionExerciseAdapter adapter;
    private VoiceInputManager voiceInputManager;
    private PreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_active_session);

        // Set action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.active_session);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize views
        tvElapsedTime = findViewById(R.id.tvElapsedTime);
        tvExerciseCount = findViewById(R.id.tvExerciseCount);
        tvTotalReps = findViewById(R.id.tvTotalReps);
        rvExercises = findViewById(R.id.rvExercises);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnVoiceInput = findViewById(R.id.btnVoiceInput);
        btnAddExercise = findViewById(R.id.btnAddExercise);
        btnFinish = findViewById(R.id.btnFinish);
        btnCancel = findViewById(R.id.btnCancel);

        // Initialize voice input manager
        voiceInputManager = new VoiceInputManager();

        // Get preferences manager
        ExerciseTrackerApp app = (ExerciseTrackerApp) getApplication();
        prefsManager = app.getPreferencesManager();

        // Setup RecyclerView
        adapter = new SessionExerciseAdapter(
                new ArrayList<>(),
                new ArrayList<>(), // Will be updated when exercises are loaded
                this::onIncrementClicked,
                this::onDecrementClicked,
                this::onRemoveClicked
        );
        rvExercises.setLayoutManager(new LinearLayoutManager(this));
        rvExercises.setAdapter(adapter);

        // Initialize ViewModel
        ExerciseRepository exerciseRepo = app.getExerciseRepository();
        SessionRepository sessionRepo = app.getSessionRepository();

        ViewModelFactory factory = new ViewModelFactory(exerciseRepo, sessionRepo);
        viewModel = new ViewModelProvider(this, factory).get(ActiveSessionViewModel.class);

        // Initialize session
        viewModel.initializeSession();

        // Observe LiveData
        observeViewModel();

        // Setup button listeners
        btnVoiceInput.setOnClickListener(v -> handleVoiceInputClick());
        btnAddExercise.setOnClickListener(v -> showAddExerciseDialog());
        btnFinish.setOnClickListener(v -> showFinishConfirmation());
        btnCancel.setOnClickListener(v -> showCancelConfirmation());
    }

    private void observeViewModel() {
        // Observe elapsed time
        viewModel.getElapsedTime().observe(this, time -> {
            if (time != null) {
                tvElapsedTime.setText(time);
            }
        });

        // Observe active session
        viewModel.getActiveSession().observe(this, session -> {
            if (session != null) {
                updateSessionUI(session);
            }
        });

        // Observe available exercises
        viewModel.getAvailableExercises().observe(this, exercises -> {
            if (exercises != null && adapter != null) {
                adapter.updateExercises(exercises);
            }
        });

        // Observe session finished
        viewModel.getSessionFinished().observe(this, finished -> {
            if (finished != null && finished) {
                finish(); // Close activity and return to dashboard
            }
        });

        // Observe errors
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSessionUI(WorkoutSession session) {
        // Update stats
        int exerciseCount = session.getExerciseCount();
        int totalReps = session.getTotalReps();

        tvExerciseCount.setText(exerciseCount + " exercises");
        tvTotalReps.setText(totalReps + " reps");

        // Update RecyclerView
        adapter.updateEntries(session.getEntries());

        // Show/hide empty state
        if (exerciseCount == 0) {
            rvExercises.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvExercises.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showAddExerciseDialog() {
        List<Exercise> exercises = viewModel.getAvailableExercises().getValue();
        if (exercises == null || exercises.isEmpty()) {
            Toast.makeText(this, "No exercises available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create list of exercise names
        String[] exerciseNames = new String[exercises.size()];
        for (int i = 0; i < exercises.size(); i++) {
            exerciseNames[i] = exercises.get(i).getName();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.add_exercise_to_session);
        builder.setItems(exerciseNames, (dialog, which) -> {
            Exercise selected = exercises.get(which);
            viewModel.addExercise(selected.getId(), selected.getName(), 0);
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void onIncrementClicked(int position) {
        WorkoutSession session = viewModel.getActiveSession().getValue();
        if (session != null && position < session.getEntries().size()) {
            int currentCount = session.getEntries().get(position).getCount();
            viewModel.updateExerciseCount(position, currentCount + 1);
        }
    }

    private void onDecrementClicked(int position) {
        WorkoutSession session = viewModel.getActiveSession().getValue();
        if (session != null && position < session.getEntries().size()) {
            int currentCount = session.getEntries().get(position).getCount();
            if (currentCount > 0) {
                viewModel.updateExerciseCount(position, currentCount - 1);
            }
        }
    }

    private void onRemoveClicked(int position) {
        viewModel.removeExercise(position);
    }

    private void showFinishConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.finish_workout);
        builder.setMessage("Save this workout session?");
        builder.setPositiveButton(R.string.ok, (dialog, which) -> {
            viewModel.finishSession();
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void showCancelConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.cancel_workout);
        builder.setMessage("Discard this workout session?");
        builder.setPositiveButton(R.string.delete, (dialog, which) -> {
            viewModel.cancelSession();
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Show confirmation when back button is pressed
        showCancelConfirmation();
        return true;
    }

    @Override
    public void onBackPressed() {
        // Show confirmation when back button is pressed
        showCancelConfirmation();
    }

    // ==================== Voice Input Methods ====================

    private void handleVoiceInputClick() {
        if (voiceInputManager.isRecording()) {
            // Stop recording
            voiceInputManager.stopRecording(voiceCallback);
        } else {
            // Check permission and start recording
            if (checkAudioPermission()) {
                startVoiceRecording();
            } else {
                requestAudioPermission();
            }
        }
    }

    private boolean checkAudioPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestAudioPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECORD_AUDIO},
                REQUEST_RECORD_AUDIO_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceRecording();
            } else {
                Toast.makeText(this, "Microphone permission required for voice input",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startVoiceRecording() {
        btnVoiceInput.setText("⏹️ Stop Recording");
        btnVoiceInput.setEnabled(true);
        voiceInputManager.startRecording(this, voiceCallback);
    }

    private final VoiceInputManager.RecordingCallback voiceCallback = new VoiceInputManager.RecordingCallback() {
        @Override
        public void onRecordingStarted() {
            runOnUiThread(() -> {
                Toast.makeText(ActiveSessionActivity.this, "Recording...", Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public void onRecordingStopped(File audioFile) {
            runOnUiThread(() -> {
                btnVoiceInput.setText("🎤 Voice Input");
                btnVoiceInput.setEnabled(false);
                processVoiceInput(audioFile);
            });
        }

        @Override
        public void onRecordingError(String error) {
            runOnUiThread(() -> {
                btnVoiceInput.setText("🎤 Voice Input");
                btnVoiceInput.setEnabled(true);
                Toast.makeText(ActiveSessionActivity.this, "Error: " + error,
                        Toast.LENGTH_SHORT).show();
            });
        }
    };

    private void processVoiceInput(File audioFile) {
        String apiKey = prefsManager.getString("openai_api_key", "");
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "Please set OpenAI API key in Settings", Toast.LENGTH_LONG).show();
            btnVoiceInput.setEnabled(true);
            return;
        }

        Toast.makeText(this, "Processing...", Toast.LENGTH_SHORT).show();

        // Run in background thread
        new Thread(() -> {
            try {
                OpenAIClient client = new OpenAIClient(apiKey);

                // Step 1: Transcribe audio with Whisper
                String transcription = client.transcribeAudio(audioFile);

                // Step 2: Build exercise list
                List<Exercise> exercises = viewModel.getAvailableExercises().getValue();
                StringBuilder exerciseList = new StringBuilder();
                Map<String, Exercise> exerciseMap = new HashMap<>();

                if (exercises != null) {
                    for (Exercise ex : exercises) {
                        exerciseList.append(ex.getName()).append(", ");
                        exerciseMap.put(ex.getName().toLowerCase(), ex);
                    }
                }

                // Step 3: Parse with GPT
                String gptResponse = client.parseExercises(transcription, exerciseList.toString());

                // Step 4: Parse JSON response
                JSONArray parsedExercises = new JSONArray(gptResponse);

                runOnUiThread(() -> {
                    try {
                        processGPTResponse(parsedExercises, exerciseMap);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing exercises: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                    btnVoiceInput.setEnabled(true);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Voice input error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    btnVoiceInput.setEnabled(true);
                });
            } finally {
                // Clean up audio file
                if (audioFile.exists()) {
                    audioFile.delete();
                }
            }
        }).start();
    }

    private void processGPTResponse(JSONArray exercises, Map<String, Exercise> exerciseMap) throws Exception {
        int added = 0;
        StringBuilder summary = new StringBuilder("Added: ");

        for (int i = 0; i < exercises.length(); i++) {
            JSONObject item = exercises.getJSONObject(i);
            String exerciseName = item.getString("exercise").toLowerCase();
            int count = item.getInt("count");

            // Find matching exercise
            Exercise exercise = exerciseMap.get(exerciseName);
            if (exercise == null) {
                // Try partial match
                for (Map.Entry<String, Exercise> entry : exerciseMap.entrySet()) {
                    if (entry.getKey().contains(exerciseName) || exerciseName.contains(entry.getKey())) {
                        exercise = entry.getValue();
                        break;
                    }
                }
            }

            if (exercise != null) {
                viewModel.addExercise(exercise.getId(), exercise.getName(), count);
                summary.append(exercise.getName()).append(" (").append(count).append("), ");
                added++;
            }
        }

        if (added > 0) {
            Toast.makeText(this, summary.toString(), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No exercises recognized", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voiceInputManager != null) {
            voiceInputManager.cleanup();
        }
    }
}
