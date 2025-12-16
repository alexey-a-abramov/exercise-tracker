package com.example.myfirstapp;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;

public class ErrorActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create layout programmatically
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        // Title
        TextView titleView = new TextView(this);
        titleView.setText("Application Error");
        titleView.setTextSize(20);
        titleView.setTextColor(0xFFFF0000);
        titleView.setPadding(0, 0, 0, 30);
        layout.addView(titleView);

        // Get error details from intent
        String errorMessage = getIntent().getStringExtra("error_message");
        String errorClass = getIntent().getStringExtra("error_class");
        String stackTrace = getIntent().getStringExtra("stack_trace");

        // Build full error text
        final StringBuilder fullError = new StringBuilder();
        fullError.append("ERROR CLASS:\n").append(errorClass != null ? errorClass : "Unknown").append("\n\n");
        fullError.append("ERROR MESSAGE:\n").append(errorMessage != null ? errorMessage : "No message").append("\n\n");
        fullError.append("STACK TRACE:\n").append(stackTrace != null ? stackTrace : "No stack trace");

        // Error text view
        TextView errorText = new TextView(this);
        errorText.setText(fullError.toString());
        errorText.setTextIsSelectable(true);
        errorText.setTextSize(12);
        errorText.setPadding(20, 20, 20, 20);
        errorText.setBackgroundColor(0xFFF5F5F5);

        // Scroll view for error text
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(errorText);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        );
        scrollView.setLayoutParams(scrollParams);
        layout.addView(scrollView);

        // Buttons container
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setPadding(0, 30, 0, 0);

        // Copy button
        Button copyButton = new Button(this);
        copyButton.setText("Copy Error");
        copyButton.setOnClickListener(v -> {
            copyToClipboard(fullError.toString());
        });
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        copyParams.setMargins(0, 0, 10, 0);
        copyButton.setLayoutParams(copyParams);
        buttonLayout.addView(copyButton);

        // Close button
        Button closeButton = new Button(this);
        closeButton.setText("Close App");
        closeButton.setOnClickListener(v -> {
            finish();
            System.exit(0);
        });
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        closeParams.setMargins(10, 0, 0, 0);
        closeButton.setLayoutParams(closeParams);
        buttonLayout.addView(closeButton);

        layout.addView(buttonLayout);

        setContentView(layout);
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Error Details", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Error details copied to clipboard!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to copy: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
