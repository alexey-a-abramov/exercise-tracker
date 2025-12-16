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
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable throwable) {
                Log.e(TAG, "Uncaught exception in thread: " + thread.getName(), throwable);

                try {
                    // Try to show error in a new activity
                    Intent intent = new Intent(getApplicationContext(), ErrorActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("error_message", throwable.getMessage());
                    intent.putExtra("error_class", throwable.getClass().getName());

                    // Build stack trace
                    StringBuilder stackTrace = new StringBuilder();
                    for (StackTraceElement element : throwable.getStackTrace()) {
                        stackTrace.append(element.toString()).append("\n");
                    }
                    intent.putExtra("stack_trace", stackTrace.toString());

                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to launch error activity", e);
                }

                // Give time for the activity to launch before killing the app
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Terminate the app
                System.exit(1);
            }
        });

        // Initialize repositories
        initializeRepositories();

        // Run data migration if needed
        performMigration();
    }

    /**
     * Initialize repositories (singleton pattern)
     */
    private void initializeRepositories() {
        try {
            preferencesManager = new PreferencesManager(this);
            exerciseRepository = new ExerciseRepository(preferencesManager);

            SessionDataSource sessionDataSource = new SessionDataSource(preferencesManager);
            sessionRepository = new SessionRepository(sessionDataSource);

            // Initialize default exercises if needed
            if (!exerciseRepository.hasExercises()) {
                Log.i(TAG, "No exercises found, initializing defaults");
                exerciseRepository.initializeDefaultExercises();
            }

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
            exerciseRepository = new ExerciseRepository(getPreferencesManager());
        }
        return exerciseRepository;
    }

    /**
     * Get SessionRepository instance
     */
    public SessionRepository getSessionRepository() {
        if (sessionRepository == null) {
            SessionDataSource dataSource = new SessionDataSource(getPreferencesManager());
            sessionRepository = new SessionRepository(dataSource);
        }
        return sessionRepository;
    }
}
