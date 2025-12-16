package com.example.myfirstapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.view.ViewGroup;

public class ErrorDialog {

    public static void show(Context context, String title, Throwable error) {
        if (context == null || error == null) {
            return;
        }

        try {
            // Build error message with stack trace
            StringBuilder errorText = new StringBuilder();
            errorText.append("Error: ").append(error.getClass().getSimpleName()).append("\n\n");
            errorText.append("Message: ").append(error.getMessage()).append("\n\n");
            errorText.append("Stack Trace:\n");

            for (StackTraceElement element : error.getStackTrace()) {
                errorText.append("  at ").append(element.toString()).append("\n");
            }

            // Cause chain
            Throwable cause = error.getCause();
            while (cause != null) {
                errorText.append("\nCaused by: ").append(cause.getClass().getSimpleName()).append("\n");
                errorText.append("Message: ").append(cause.getMessage()).append("\n");
                for (StackTraceElement element : cause.getStackTrace()) {
                    errorText.append("  at ").append(element.toString()).append("\n");
                }
                cause = cause.getCause();
            }

            final String fullErrorText = errorText.toString();

            // Create TextView for error message
            TextView textView = new TextView(context);
            textView.setText(fullErrorText);
            textView.setTextIsSelectable(true);
            textView.setPadding(40, 40, 40, 40);
            textView.setTextSize(12);

            // Wrap in ScrollView
            ScrollView scrollView = new ScrollView(context);
            scrollView.addView(textView);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            scrollView.setLayoutParams(params);

            // Create dialog
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle(title != null ? title : "Error Occurred")
                   .setView(scrollView)
                   .setPositiveButton("Copy Error", (dialog, which) -> {
                       copyToClipboard(context, fullErrorText);
                   })
                   .setNegativeButton("Close", null)
                   .setCancelable(true);

            // Show dialog on UI thread
            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                activity.runOnUiThread(() -> {
                    try {
                        builder.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(context, "Error showing dialog: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                builder.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to show error dialog: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
        }
    }

    private static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Error Details", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(context, "Error copied to clipboard", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to copy: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
