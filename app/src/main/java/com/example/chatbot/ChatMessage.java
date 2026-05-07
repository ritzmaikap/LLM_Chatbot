package com.example.chatbot;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "chat_messages")
public class ChatMessage {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String message;
    public String sender;
    public String time;

    public ChatMessage(String message, String sender, String time) {
        this.message = message;
        this.sender = sender;
        this.time = time;
    }
}