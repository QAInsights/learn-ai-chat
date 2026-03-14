package com.qainsights.chat;

public class ChatMessage {

    private final String chatMessage;
    private final String role;

    public ChatMessage(String chatMessage, String role) {
        this.chatMessage = chatMessage;
        this.role = role;
    }

    public String getChatMessage() {
        return chatMessage;
    }

    public String getRole() {
        return role;
    }
}
