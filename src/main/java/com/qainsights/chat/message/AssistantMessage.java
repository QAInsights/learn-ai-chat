package com.qainsights.chat.message;

public class AssistantMessage {

    private String assistantMessage;

    public AssistantMessage() {
    }

    public AssistantMessage(String assistantMessage) {
        this.assistantMessage = assistantMessage;
    }

    public String getAssistantMessage() {
        return assistantMessage;
    }

    public void setAssistantMessage(String assistantMessage) {
        this.assistantMessage = assistantMessage;
    }

    @Override
    public String toString() {
        return assistantMessage;
    }
}

