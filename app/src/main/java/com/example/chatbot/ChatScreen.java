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
import java.util.List;
import java.util.Locale;

public class ChatScreen extends AppCompatActivity {

    LinearLayout chatLayout;
    EditText messageEditText;
    Button sendButton;
    ScrollView scrollView;

    String username;

    ChatDatabase chatDatabase;

    // Replace before GitHub push
    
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

        chatDatabase = ChatDatabase.getInstance(this);

        loadChatHistory();

        sendButton.setOnClickListener(v -> {

            String userMessage = messageEditText.getText().toString().trim();

            if (!userMessage.isEmpty()) {

                addUserMessage(userMessage);

                messageEditText.setText("");

                showMessage("Typing...", getCurrentTime(), false);

                callGroqAPI(userMessage);
            }
        });
    }

    // USER MESSAGE
    private void addUserMessage(String message) {

        String time = getCurrentTime();

        showMessage(message, time, true);

        new Thread(() -> {

            chatDatabase.chatDao().insertMessage(
                    new ChatMessage(message, "user", time)
            );

        }).start();
    }

    // BOT MESSAGE
    private void addBotMessage(String message) {

        String time = getCurrentTime();

        showMessage(message, time, false);

        new Thread(() -> {

            chatDatabase.chatDao().insertMessage(
                    new ChatMessage(message, "bot", time)
            );

        }).start();
    }

    // COMMON MESSAGE VIEW
    private void showMessage(String message, String time, boolean isUser) {

        TextView messageView = new TextView(this);

        messageView.setText(message + "\n" + time);

        messageView.setTextSize(16);

        messageView.setTextColor(getResources().getColor(android.R.color.black));

        messageView.setPadding(20, 12, 20, 12);

        if (isUser) {

            messageView.setBackgroundResource(R.drawable.user_message_bg);

        } else {

            messageView.setBackgroundResource(R.drawable.bot_message_bg);
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        if (isUser) {

            params.gravity = Gravity.END;
            params.setMargins(60, 10, 0, 10);

        } else {

            params.gravity = Gravity.START;
            params.setMargins(0, 10, 60, 10);
        }

        messageView.setLayoutParams(params);

        chatLayout.addView(messageView);

        scrollToBottom();
    }

    // LOAD OLD CHATS
    private void loadChatHistory() {

        new Thread(() -> {

            List<ChatMessage> messages =
                    chatDatabase.chatDao().getAllMessages();

            runOnUiThread(() -> {

                if (messages.isEmpty()) {

                    addBotMessage("Welcome " + username + "! How can I help you today?");

                } else {

                    for (ChatMessage chatMessage : messages) {

                        boolean isUser =
                                chatMessage.sender.equals("user");

                        showMessage(
                                chatMessage.message,
                                chatMessage.time,
                                isUser
                        );
                    }
                }
            });

        }).start();
    }

    // GROQ API
    private void callGroqAPI(String userMessage) {

        new Thread(() -> {

            try {

                URL url = new URL(
                        "https://api.groq.com/openai/v1/chat/completions"
                );

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + GROQ_API_KEY
                );

                connection.setDoOutput(true);

                JSONObject systemMessage = new JSONObject();

                systemMessage.put("role", "system");

                systemMessage.put(
                        "content",
                        "You are a helpful chatbot."
                );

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

                BufferedReader reader;

                int responseCode = connection.getResponseCode();

                if (responseCode >= 200 && responseCode < 300) {

                    reader = new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream()
                            )
                    );

                } else {

                    reader = new BufferedReader(
                            new InputStreamReader(
                                    connection.getErrorStream()
                            )
                    );
                }

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {

                    response.append(line);
                }

                reader.close();

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                String botReply;

                if (jsonResponse.has("choices")) {

                    botReply = jsonResponse
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                } else {

                    botReply = "No response from AI.";
                }

                runOnUiThread(() -> {

                    // remove Typing...
                    if (chatLayout.getChildCount() > 0) {

                        chatLayout.removeViewAt(
                                chatLayout.getChildCount() - 1
                        );
                    }

                    addBotMessage(botReply);
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    if (chatLayout.getChildCount() > 0) {

                        chatLayout.removeViewAt(
                                chatLayout.getChildCount() - 1
                        );
                    }

                    addBotMessage(
                            "Error: " + e.getMessage()
                    );
                });
            }

        }).start();
    }

    // CURRENT TIME
    private String getCurrentTime() {

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                );

        return sdf.format(new Date());
    }

    // AUTO SCROLL
    private void scrollToBottom() {

        scrollView.post(() ->
                scrollView.fullScroll(
                        ScrollView.FOCUS_DOWN
                )
        );
    }
}