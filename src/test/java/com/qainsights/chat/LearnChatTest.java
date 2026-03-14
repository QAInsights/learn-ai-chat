package com.qainsights.chat;

import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class LearnChatTest {

    @Test
    public void testSafeOptionalHandling() {
        Optional<String> emptyOptional = Optional.empty();
        // This is safe and should not throw an exception
        emptyOptional.ifPresent(s -> {
            fail("Should not be present");
        });
    }

    @Test
    public void testSafeOptionalHandlingWithPresentValue() {
        Optional<String> presentOptional = Optional.of("Hello");
        final StringBuilder result = new StringBuilder();
        presentOptional.ifPresent(result::append);
        assertEquals("Hello", result.toString());
    }
}
