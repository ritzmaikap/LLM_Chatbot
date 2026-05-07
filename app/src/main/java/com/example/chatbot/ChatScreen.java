package com.example.chatbot;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatScreen extends AppCompatActivity {

    LinearLayout chatLayout;
    EditText messageEditText;
    Button sendButton;
    ScrollView scrollView;

    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_chat);

        // Connecting Java variables with XML views
        chatLayout = findViewById(R.id.chatLayout);
        messageEditText = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        scrollView = findViewById(R.id.scrollView);

        // Getting username from login screen
        username = getIntent().getStringExtra("username");

        // First chatbot welcome message
        addBotMessage("Welcome " + username + "! How can I help you today?");

        // Send button click
        sendButton.setOnClickListener(v -> {
            String userMessage = messageEditText.getText().toString().trim();

            if (!userMessage.isEmpty()) {
                addUserMessage(userMessage);
                messageEditText.setText("");

                // Simple chatbot reply for now
                String botReply = getBotReply(userMessage);
                addBotMessage(botReply);
            }
        });
    }

    // Adding user's message on right side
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

    // Adding chatbot message on left side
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

    // Simple bot logic
    private String getBotReply(String message) {
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("hello") || lowerMessage.contains("hi")) {
            return "Hello! Nice to chat with you.";
        } else if (lowerMessage.contains("name")) {
            return "I am your AI chatbot.";
        } else if (lowerMessage.contains("help")) {
            return "Sure, I can help you. Please tell me your question.";
        } else if (lowerMessage.contains("bye")) {
            return "Goodbye! Have a great day.";
        } else {
            return "Thanks for your message. I am still learning to give better replies.";
        }
    }

    // Getting current time for timestamp
    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Automatically scrolling to latest message
    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}