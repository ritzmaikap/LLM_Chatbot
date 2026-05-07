package com.example.chatbot;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatScreen extends AppCompatActivity {

    LinearLayout chatLayout;
    EditText messageEditText;
    Button sendButton;
    ScrollView scrollView;

    String username;

    // Paste your Groq API key here
    private static final String GROQ_API_KEY = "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";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_chat);

        chatLayout = findViewById(R.id.chatLayout);
        messageEditText = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        scrollView = findViewById(R.id.scrollView);

        username = getIntent().getStringExtra("username");

        if (username == null || username.trim().isEmpty()) {
            username = "User";
        }

        addBotMessage("Welcome " + username + "! How can I help you today?");

        sendButton.setOnClickListener(v -> {
            String userMessage = messageEditText.getText().toString().trim();

            if (!userMessage.isEmpty()) {
                addUserMessage(userMessage);
                messageEditText.setText("");

                addBotMessage("Typing...");
                callGroqAPI(userMessage);
            }
        });
    }

    private void addUserMessage(String message) {
        TextView messageView = new TextView(this);
        messageView.setText(message + "\n" + getCurrentTime());
        messageView.setTextSize(16);
        messageView.setTextColor(getResources().getColor(android.R.color.black));
        messageView.setBackgroundResource(R.drawable.user_message_bg);
        messageView.setPadding(20, 12, 20, 12);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.gravity = Gravity.END;
        params.setMargins(60, 10, 0, 10);
        messageView.setLayoutParams(params);

        chatLayout.addView(messageView);
        scrollToBottom();
    }

    private void addBotMessage(String message) {
        TextView messageView = new TextView(this);
        messageView.setText(message + "\n" + getCurrentTime());
        messageView.setTextSize(16);
        messageView.setTextColor(getResources().getColor(android.R.color.black));
        messageView.setBackgroundResource(R.drawable.bot_message_bg);
        messageView.setPadding(20, 12, 20, 12);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.gravity = Gravity.START;
        params.setMargins(0, 10, 60, 10);
        messageView.setLayoutParams(params);

        chatLayout.addView(messageView);
        scrollToBottom();
    }

    private void callGroqAPI(String userMessage) {

        new Thread(() -> {

            try {
                URL url = new URL("https://api.groq.com/openai/v1/chat/completions");

                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
                connection.setDoOutput(true);

                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", "You are a helpful chatbot. Give simple and clear answers.");

                JSONObject userMessageObject = new JSONObject();
                userMessageObject.put("role", "user");
                userMessageObject.put("content", userMessage);

                JSONArray messagesArray = new JSONArray();
                messagesArray.put(systemMessage);
                messagesArray.put(userMessageObject);

                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "llama-3.1-8b-instant");
                requestBody.put("messages", messagesArray);
                requestBody.put("temperature", 0.7);

                OutputStream os = connection.getOutputStream();
                os.write(requestBody.toString().getBytes("utf-8"));
                os.close();

                int responseCode = connection.getResponseCode();

                BufferedReader reader;

                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());

                String botReply;

                if (jsonResponse.has("choices")) {
                    botReply = jsonResponse
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");
                } else if (jsonResponse.has("error")) {
                    botReply = "Groq Error: " +
                            jsonResponse
                                    .getJSONObject("error")
                                    .getString("message");
                } else {
                    botReply = "Unknown response from Groq.";
                }

                runOnUiThread(() -> addBotMessage(botReply));

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() ->
                        addBotMessage("Error: " + e.getMessage())
                );
            }

        }).start();
    }

    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}