package com.example.myfirstapp;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import com.example.myfirstapp.data.local.PreferencesManager;
import com.example.myfirstapp.data.local.SessionDataSource;
import com.example.myfirstapp.data.migration.LegacyDataMigrator;
import com.example.myfirstapp.data.repository.ExerciseRepository;
import com.example.myfirstapp.data.repository.SessionRepository;

public class ExerciseTrackerApp extends Application {

    private static final String TAG = "ExerciseTrackerApp";

    // Singleton instances
    private PreferencesManager preferencesManager;
    private ExerciseRepository exerciseRepository;
    private SessionRepository sessionRepository;

    @Override
    public void onCreate() {
        super.onCreate();

        // Set up global exception handler
        setupUncaughtExceptionHandler();

        // Initialize repositories
        initializeRepositories();

        // Run data initialization and migration on a single background thread
        new Thread(() -> {
            try {
                // 1. Initialize default exercises if needed
                if (!exerciseRepository.hasExercises()) {
                    Log.i(TAG, "No exercises found, initializing defaults");
                    exerciseRepository.initializeDefaultExercises();
                    // Small delay to let the executor in ExerciseRepository finish
                    Thread.sleep(500);
                }

                // 2. Perform migration from legacy daily counts to session-based storage
                performMigration();
            } catch (Exception e) {
                Log.e(TAG, "Initialization/Migration failed", e);
            }
        }).start();
    }

    private void setupUncaughtExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable throwable) {
                Log.e(TAG, "Uncaught exception in thread: " + thread.getName(), throwable);
                try {
                    Intent intent = new Intent(getApplicationContext(), ErrorActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("error_message", throwable.getMessage());
                    intent.putExtra("error_class", throwable.getClass().getName());
                    StringBuilder stackTrace = new StringBuilder();
                    for (StackTraceElement element : throwable.getStackTrace()) {
                        stackTrace.append(element.toString()).append("\n");
                    }
                    intent.putExtra("stack_trace", stackTrace.toString());
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to launch error activity", e);
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.exit(1);
            }
        });
    }

    /**
     * Initialize repositories (singleton pattern)
     */
    private void initializeRepositories() {
        try {
            preferencesManager = new PreferencesManager(this);
            
            // Initialize Room Database
            com.example.myfirstapp.data.local.AppDatabase db = 
                com.example.myfirstapp.data.local.AppDatabase.getDatabase(this);
            
            exerciseRepository = new ExerciseRepository(db.exerciseDao(), preferencesManager);

            SessionDataSource sessionDataSource = new SessionDataSource(db.workoutSessionDao(), preferencesManager);
            sessionRepository = new SessionRepository(sessionDataSource);

            Log.i(TAG, "Repositories initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize repositories", e);
        }
    }

    /**
     * Perform migration from legacy daily counts to session-based storage
     */
    private void performMigration() {
        try {
            LegacyDataMigrator migrator = new LegacyDataMigrator(
                    preferencesManager,
                    exerciseRepository,
                    sessionRepository
            );

            boolean migrated = migrator.migrateIfNeeded();
            if (migrated) {
                Log.i(TAG, "Legacy data migration completed");
            }
        } catch (Exception e) {
            Log.e(TAG, "Migration failed", e);
        }
    }

    /**
     * Get PreferencesManager instance
     */
    public PreferencesManager getPreferencesManager() {
        if (preferencesManager == null) {
            preferencesManager = new PreferencesManager(this);
        }
        return preferencesManager;
    }

    /**
     * Get ExerciseRepository instance
     */
    public ExerciseRepository getExerciseRepository() {
        if (exerciseRepository == null) {
            com.example.myfirstapp.data.local.AppDatabase db = 
                com.example.myfirstapp.data.local.AppDatabase.getDatabase(this);
            exerciseRepository = new ExerciseRepository(db.exerciseDao(), getPreferencesManager());
        }
        return exerciseRepository;
    }

    /**
     * Get SessionRepository instance
     */
    public SessionRepository getSessionRepository() {
        if (sessionRepository == null) {
            com.example.myfirstapp.data.local.AppDatabase db = 
                com.example.myfirstapp.data.local.AppDatabase.getDatabase(this);
            SessionDataSource dataSource = new SessionDataSource(db.workoutSessionDao(), getPreferencesManager());
            sessionRepository = new SessionRepository(dataSource);
        }
        return sessionRepository;
    }
}
