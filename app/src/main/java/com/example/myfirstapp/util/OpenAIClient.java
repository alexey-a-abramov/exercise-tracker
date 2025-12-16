package com.example.myfirstapp.util;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

/**
 * OpenAI API client for Whisper (speech-to-text) and GPT (parsing)
 */
public class OpenAIClient {

    private static final String TAG = "OpenAIClient";
    private static final String WHISPER_API_URL = "https://api.openai.com/v1/audio/transcriptions";
    private static final String CHAT_API_URL = "https://api.openai.com/v1/chat/completions";

    private final String apiKey;

    public OpenAIClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Transcribe audio file using Whisper
     */
    public String transcribeAudio(File audioFile) throws IOException, JSONException {
        String boundary = "Boundary-" + System.currentTimeMillis();

        HttpURLConnection connection = (HttpURLConnection) new URL(WHISPER_API_URL).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

        OutputStream outputStream = connection.getOutputStream();

        // Write model parameter
        writeFormField(outputStream, boundary, "model", "whisper-1");

        // Write audio file
        writeFileField(outputStream, boundary, "file", audioFile);

        // End boundary
        outputStream.write(("\r\n--" + boundary + "--\r\n").getBytes());
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            String error = readErrorStream(connection);
            throw new IOException("Whisper API error: " + responseCode + " - " + error);
        }

        String response = readInputStream(connection);
        JSONObject jsonResponse = new JSONObject(response);
        return jsonResponse.getString("text");
    }

    /**
     * Parse exercise data using GPT
     */
    public String parseExercises(String transcription, String availableExercises) throws IOException, JSONException {
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "gpt-3.5-turbo");
        requestBody.put("temperature", 0.3);

        JSONArray messages = new JSONArray();

        // System message
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content",
            "You are a workout tracker assistant. Parse exercise descriptions and return JSON. " +
            "Available exercises: " + availableExercises + ". " +
            "Return ONLY a JSON array like: [{\"exercise\":\"push-ups\",\"count\":20},{\"exercise\":\"plank\",\"count\":3}]. " +
            "For time-based exercises like plank, the count is the number of increments (e.g., 3 means 3x10s = 30s). " +
            "If unsure, use the closest match from available exercises. " +
            "Return ONLY valid JSON, no explanations.");
        messages.put(systemMessage);

        // User message
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", transcription);
        messages.put(userMessage);

        requestBody.put("messages", messages);

        HttpURLConnection connection = (HttpURLConnection) new URL(CHAT_API_URL).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        connection.setRequestProperty("Content-Type", "application/json");

        OutputStream outputStream = connection.getOutputStream();
        outputStream.write(requestBody.toString().getBytes());
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            String error = readErrorStream(connection);
            throw new IOException("ChatGPT API error: " + responseCode + " - " + error);
        }

        String response = readInputStream(connection);
        JSONObject jsonResponse = new JSONObject(response);
        JSONArray choices = jsonResponse.getJSONArray("choices");
        JSONObject firstChoice = choices.getJSONObject(0);
        JSONObject message = firstChoice.getJSONObject("message");
        return message.getString("content").trim();
    }

    private void writeFormField(OutputStream out, String boundary, String name, String value) throws IOException {
        out.write(("--" + boundary + "\r\n").getBytes());
        out.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes());
        out.write((value + "\r\n").getBytes());
    }

    private void writeFileField(OutputStream out, String boundary, String fieldName, File file) throws IOException {
        out.write(("--" + boundary + "\r\n").getBytes());
        out.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + file.getName() + "\"\r\n").getBytes());
        out.write(("Content-Type: audio/mpeg\r\n\r\n").getBytes());

        FileInputStream fileInputStream = new FileInputStream(file);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = fileInputStream.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }
        fileInputStream.close();
    }

    private String readInputStream(HttpURLConnection connection) throws IOException {
        Scanner scanner = new Scanner(connection.getInputStream());
        StringBuilder response = new StringBuilder();
        while (scanner.hasNextLine()) {
            response.append(scanner.nextLine());
        }
        scanner.close();
        return response.toString();
    }

    private String readErrorStream(HttpURLConnection connection) {
        try {
            Scanner scanner = new Scanner(connection.getErrorStream());
            StringBuilder error = new StringBuilder();
            while (scanner.hasNextLine()) {
                error.append(scanner.nextLine());
            }
            scanner.close();
            return error.toString();
        } catch (Exception e) {
            return "Unknown error";
        }
    }
}
