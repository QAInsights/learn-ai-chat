# Chat History Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a simple in-memory chat history system that stores all messages and integrates with the Claude API.

**Architecture:**
- Improve `ChatMessage` with timestamp and better role handling
- Create `ConversationHistory` class to manage the message list with helper methods
- Refactor `LearnChat.main()` to use `ConversationHistory` instead of raw ArrayList
- Keep `MessageUtil` unchanged - it already converts messages to API format

**Tech Stack:**
- Java 21
- Anthropic SDK (already in pom.xml)
- JUnit 5 (for testing)

---

## File Structure

| File | Purpose | Change |
|------|---------|--------|
| `src/main/java/com/qainsights/chat/ChatMessage.java` | Represent individual messages | Modify: add timestamp, improve constructor |
| `src/main/java/com/qainsights/chat/ConversationHistory.java` | **NEW** - Manage message list | Create: handles adding/retrieving messages |
| `src/main/java/com/qainsights/chat/LearnChat.java` | Main chat loop | Modify: use ConversationHistory instead of ArrayList |
| `src/test/java/com/qainsights/chat/ConversationHistoryTest.java` | **NEW** - Test history | Create: unit tests for ConversationHistory |

---

## Chunk 1: ChatMessage Improvements

### Task 1: Improve ChatMessage Class

**Files:**
- Modify: `src/main/java/com/qainsights/chat/ChatMessage.java`

- [ ] **Step 1: Read current ChatMessage to understand structure**

Already done - the class stores content and role, has getters.

- [ ] **Step 2: Enhance ChatMessage with timestamp**

Replace the file with:

```java
package com.qainsights.chat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatMessage {
    private final String content;
    private final String role;
    private final LocalDateTime timestamp;

    public ChatMessage(String content, String role) {
        this.content = content;
        this.role = role;
        this.timestamp = LocalDateTime.now();
    }

    public String getContent() {
        return content;
    }

    public String getRole() {
        return role;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", getFormattedTimestamp(), role, content);
    }

    // Keep for backward compatibility
    public String getChatMessage() {
        return content;
    }

    public String getChatHistory() {
        return content;
    }
}
```

- [ ] **Step 3: Verify changes make sense**

Check that:
- Constructor accepts content and role (same as before)
- Timestamp is automatically set to current time
- toString() now includes role and timestamp
- Old getter methods still work for backward compatibility

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/qainsights/chat/ChatMessage.java
git commit -m "refactor: add timestamp to ChatMessage and improve structure"
```

---

## Chunk 2: ConversationHistory Class

### Task 2: Create ConversationHistory Class

**Files:**
- Create: `src/main/java/com/qainsights/chat/ConversationHistory.java`

- [ ] **Step 1: Create the new ConversationHistory class**

Create file `src/main/java/com/qainsights/chat/ConversationHistory.java` with:

```java
package com.qainsights.chat;

import java.util.ArrayList;
import java.util.List;

public class ConversationHistory {
    private final List<ChatMessage> messages;

    public ConversationHistory() {
        this.messages = new ArrayList<>();
    }

    /**
     * Add a message to the conversation history.
     * @param content The message text
     * @param role The role (e.g., "user" or "assistant")
     */
    public void addMessage(String content, String role) {
        messages.add(new ChatMessage(content, role));
    }

    /**
     * Get all messages in the conversation.
     * @return List of all messages
     */
    public List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);  // Return copy to prevent external modification
    }

    /**
     * Get the last message added.
     * @return The most recent message, or null if no messages exist
     */
    public ChatMessage getLastMessage() {
        if (messages.isEmpty()) {
            return null;
        }
        return messages.get(messages.size() - 1);
    }

    /**
     * Get the number of messages in the conversation.
     * @return Message count
     */
    public int getMessageCount() {
        return messages.size();
    }

    /**
     * Display all messages in a formatted way.
     */
    public void displayHistory() {
        if (messages.isEmpty()) {
            System.out.println("No messages in history.");
            return;
        }
        System.out.println("\n=== Conversation History ===");
        for (ChatMessage message : messages) {
            System.out.println(message);
        }
        System.out.println("===========================\n");
    }

    /**
     * Clear all messages from history.
     */
    public void clear() {
        messages.clear();
    }

    /**
     * Get messages for API call (compatible with MessageUtil).
     * @return List of messages for API
     */
    public List<ChatMessage> getMessagesForApi() {
        return new ArrayList<>(messages);
    }
}
```

- [ ] **Step 2: Verify the class is created**

Check that the file exists at the correct location and has no syntax errors.

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/qainsights/chat/ConversationHistory.java
git commit -m "feat: add ConversationHistory class to manage message list"
```

---

## Chunk 3: LearnChat Refactoring

### Task 3: Refactor LearnChat to Use ConversationHistory

**Files:**
- Modify: `src/main/java/com/qainsights/chat/LearnChat.java`

- [ ] **Step 1: Update LearnChat.main() to use ConversationHistory**

Replace the content with:

```java
package com.qainsights.chat;

import com.anthropic.models.messages.Message;
import com.qainsights.chat.util.MessageUtil;

import java.io.IOException;
import java.util.Scanner;

public class LearnChat {
    public static void main(String[] args) throws IOException {
        ConversationHistory conversationHistory = new ConversationHistory();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Chat with Claude (Type 'exit' to quit, 'history' to view) ===\n");

        while (true) {
            // Get user input
            System.out.print("You: ");
            String userInput = scanner.nextLine().trim();

            // Handle special commands
            if (userInput.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                conversationHistory.displayHistory();
                break;
            }

            if (userInput.equalsIgnoreCase("history")) {
                conversationHistory.displayHistory();
                continue;
            }

            if (userInput.isEmpty()) {
                continue;
            }

            // Add user message to history
            conversationHistory.addMessage(userInput, "User");

            // Send to Claude API with full conversation history
            try {
                Message response = MessageUtil.sendMessage(conversationHistory.getMessagesForApi());
                String assistantResponse = response.content().getFirst().text().get().text();

                // Add assistant response to history
                conversationHistory.addMessage(assistantResponse, "Assistant");

                // Display assistant response
                System.out.println("\nAssistant: " + assistantResponse + "\n");

            } catch (Exception e) {
                System.out.println("Error communicating with Claude: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
```

- [ ] **Step 2: Verify the refactoring**

Check that:
- ConversationHistory is instantiated once at the start
- User input is added with role "User"
- Claude response is added with role "Assistant"
- Both are passed to MessageUtil.sendMessage()
- Special commands 'exit' and 'history' work

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/qainsights/chat/LearnChat.java
git commit -m "refactor: integrate ConversationHistory into main chat loop"
```

---

## Chunk 4: Unit Tests (Optional but Recommended)

### Task 4: Write Tests for ConversationHistory

**Files:**
- Create: `src/test/java/com/qainsights/chat/ConversationHistoryTest.java`

- [ ] **Step 1: Create test class**

Create file with:

```java
package com.qainsights.chat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConversationHistoryTest {
    private ConversationHistory history;

    @BeforeEach
    void setUp() {
        history = new ConversationHistory();
    }

    @Test
    void testAddMessageAndRetrieve() {
        history.addMessage("Hello", "User");

        List<ChatMessage> messages = history.getMessages();
        assertEquals(1, messages.size());
        assertEquals("Hello", messages.get(0).getContent());
        assertEquals("User", messages.get(0).getRole());
    }

    @Test
    void testGetLastMessage() {
        history.addMessage("First", "User");
        history.addMessage("Second", "Assistant");

        ChatMessage last = history.getLastMessage();
        assertEquals("Second", last.getContent());
        assertEquals("Assistant", last.getRole());
    }

    @Test
    void testGetMessageCount() {
        history.addMessage("Msg1", "User");
        history.addMessage("Msg2", "Assistant");
        history.addMessage("Msg3", "User");

        assertEquals(3, history.getMessageCount());
    }

    @Test
    void testGetLastMessageWhenEmpty() {
        assertNull(history.getLastMessage());
    }

    @Test
    void testClearHistory() {
        history.addMessage("Test", "User");
        assertEquals(1, history.getMessageCount());

        history.clear();
        assertEquals(0, history.getMessageCount());
    }

    @Test
    void testGetMessagesReturnsACopy() {
        history.addMessage("Original", "User");
        List<ChatMessage> messages = history.getMessages();
        messages.add(new ChatMessage("Modified", "User"));

        // Original history should still have only 1 message
        assertEquals(1, history.getMessageCount());
    }
}
```

- [ ] **Step 2: Run tests**

```bash
mvn test -Dtest=ConversationHistoryTest
```

Expected: All 6 tests should pass.

- [ ] **Step 3: Commit**

```bash
git add src/test/java/com/qainsights/chat/ConversationHistoryTest.java
git commit -m "test: add ConversationHistory unit tests"
```

---

## Chunk 5: Verification

### Task 5: Compile and Run

**Files:**
- No new files, just verify existing ones work

- [ ] **Step 1: Clean and build**

```bash
mvn clean compile
```

Expected: BUILD SUCCESS

- [ ] **Step 2: Run tests**

```bash
mvn test
```

Expected: All tests pass

- [ ] **Step 3: Manual test - Run the application**

```bash
mvn exec:java -Dexec.mainClass="com.qainsights.chat.LearnChat"
```

Test by:
- Typing a message and seeing the response
- Typing "history" to see all messages so far
- Typing "exit" to exit and view full history

- [ ] **Step 4: Final commit**

```bash
git add .
git commit -m "feat: complete chat history implementation with tests"
```

---

## Summary of Changes

| Component | Change | Purpose |
|-----------|--------|---------|
| ChatMessage | Enhanced with timestamp | Learn: immutable data objects with multiple properties |
| ConversationHistory | **New** | Learn: collection management, encapsulation, list operations |
| LearnChat | Refactored to use ConversationHistory | Learn: clean code, separation of concerns |
| Tests | **New** | Learn: TDD, unit testing basics |

## Learning Outcomes

After completing this plan, you'll understand:
1. **State Management**: How ConversationHistory maintains message state
2. **Data Structures**: Using ArrayList to manage a collection
3. **API Integration**: Passing all history to Claude for context
4. **Clean Code**: Separating history management from main logic
5. **Immutability**: Using defensive copies in getMessages()
6. **Testing**: Writing unit tests for collection-based classes