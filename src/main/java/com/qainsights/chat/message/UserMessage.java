package com.qainsights.chat.message;

public class UserMessage {

    private String userMessage;

    public UserMessage() {
    }

    public String getUserMessage() {
        return userMessage;
    }

    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    public UserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    @Override
    public String toString() {
        return userMessage;
    }
}
