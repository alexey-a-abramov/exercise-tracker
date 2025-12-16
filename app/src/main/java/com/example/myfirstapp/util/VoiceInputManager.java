package com.example.myfirstapp.util;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.IOException;

/**
 * Manager for recording audio for voice input
 */
public class VoiceInputManager {

    private static final String TAG = "VoiceInputManager";
    private MediaRecorder mediaRecorder;
    private File audioFile;
    private boolean isRecording = false;

    public interface RecordingCallback {
        void onRecordingStarted();
        void onRecordingStopped(File audioFile);
        void onRecordingError(String error);
    }

    /**
     * Start recording audio
     */
    public void startRecording(Context context, RecordingCallback callback) {
        try {
            // Create temp file for audio
            audioFile = File.createTempFile("voice_input_", ".m4a", context.getCacheDir());

            mediaRecorder = new MediaRecorder();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            } else {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            }

            mediaRecorder.setOutputFile(audioFile.getAbsolutePath());
            mediaRecorder.setAudioEncodingBitRate(128000);
            mediaRecorder.setAudioSamplingRate(44100);

            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            Log.i(TAG, "Recording started: " + audioFile.getAbsolutePath());

            if (callback != null) {
                callback.onRecordingStarted();
            }

        } catch (IOException e) {
            Log.e(TAG, "Failed to start recording", e);
            if (callback != null) {
                callback.onRecordingError("Failed to start recording: " + e.getMessage());
            }
        }
    }

    /**
     * Stop recording audio
     */
    public void stopRecording(RecordingCallback callback) {
        if (!isRecording || mediaRecorder == null) {
            if (callback != null) {
                callback.onRecordingError("Not recording");
            }
            return;
        }

        try {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;

            Log.i(TAG, "Recording stopped: " + audioFile.getAbsolutePath() +
                  " Size: " + audioFile.length() + " bytes");

            if (callback != null) {
                callback.onRecordingStopped(audioFile);
            }

        } catch (Exception e) {
            Log.e(TAG, "Failed to stop recording", e);
            if (callback != null) {
                callback.onRecordingError("Failed to stop recording: " + e.getMessage());
            }
        }
    }

    /**
     * Cancel recording and delete file
     */
    public void cancelRecording() {
        if (isRecording && mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
            } catch (Exception e) {
                Log.e(TAG, "Error canceling recording", e);
            }
            mediaRecorder = null;
            isRecording = false;
        }

        if (audioFile != null && audioFile.exists()) {
            audioFile.delete();
        }
    }

    public boolean isRecording() {
        return isRecording;
    }

    public void cleanup() {
        cancelRecording();
    }
}
