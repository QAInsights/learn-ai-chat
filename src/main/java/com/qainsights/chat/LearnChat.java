package com.qainsights.chat;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.TextBlock;
import com.qainsights.chat.util.MessageUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class LearnChat {
    public static void main(String[] args) throws IOException {
        final int MAX_CONVERSATION_SIZE = 25;

        List<ChatMessage> chatMessagesList = new ArrayList<>();
        Optional<TextBlock> response;
        String role = "User";

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("Conversation size " + chatMessagesList.size());

            System.out.print("User: ");
            String userInput = scanner.nextLine();

            if (userInput.equalsIgnoreCase("exit")) {
                break;
            }

            chatMessagesList.add(new ChatMessage(userInput, role));
            if(chatMessagesList.size() <= (MAX_CONVERSATION_SIZE * 2)) {

                try {
                    Message resp = MessageUtil.sendMessage(chatMessagesList);
                    response = resp.content().getFirst().text();

                    System.out.print("Assistant: " + response.get().text());
                    role = "Assistant";

                    chatMessagesList.add(new ChatMessage(response.get().text(), role));

                    role = "User";
                    System.out.println("\n");
                }

                catch (Exception e) {
                    System.out.println("Exception: " + e.getMessage());
                }
            }
            else {
                System.out.println("Conversation size exceeded, please start a new conversation.");
                scanner.close();
                break;
            }
        }
        scanner.close();
    }
}
