package com.qainsights.chat.util;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;
 import com.qainsights.chat.ChatMessage;

import java.util.List;
import java.util.Objects;

public class MessageUtil {
    public static Message sendMessage(List<ChatMessage> chatMessageList) {
        AnthropicClient client = AnthropicOkHttpClient.fromEnv();

        MessageCreateParams.Builder builder = MessageCreateParams.builder()
                .maxTokens(1024L)
                .model(Model.CLAUDE_HAIKU_4_5);


        for (ChatMessage chatMessage: chatMessageList) {
            if (chatMessage.getRole().equals("User")) {
                builder.addUserMessage(String.valueOf(chatMessage.getChatMessage()));
            }

            if(chatMessage.getRole().equals("Assistant")) {
                builder.addAssistantMessage(String.valueOf(chatMessage.getChatMessage()));
            }
        }

        return client.messages().create(Objects.requireNonNull(builder.build()));

    }


}
