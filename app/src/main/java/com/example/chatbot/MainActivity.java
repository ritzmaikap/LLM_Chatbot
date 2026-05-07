package com.example.chatbot;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Declaring UI components
    EditText usernameEditText;
    Button goButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connecting this activity with XML layout
        setContentView(R.layout.activity_main);

        // Linking Java variables with XML IDs
        usernameEditText = findViewById(R.id.usernameEditText);
        goButton = findViewById(R.id.goButton);

        // Button click event
        goButton.setOnClickListener(v -> {

            // Getting username entered by user
            String username = usernameEditText.getText().toString().trim();

            // Checking if username field is empty
            if (username.isEmpty()) {

                // Showing error message
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show();

            } else {

                // Opening ChatActivity after successful login
                Intent intent = new Intent(MainActivity.this, ChatScreen.class);

                // Sending username to next activity
                intent.putExtra("username", username);

                startActivity(intent);
            }
        });
    }
}