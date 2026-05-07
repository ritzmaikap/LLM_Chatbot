package com.example.chatbot;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChatDao {

    @Insert
    void insertMessage(ChatMessage chatMessage);

    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    List<ChatMessage> getAllMessages();
}