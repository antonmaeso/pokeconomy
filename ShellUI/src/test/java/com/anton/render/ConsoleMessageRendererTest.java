package com.anton.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ConsoleMessageRendererTest {

    @Test
    void message_withText_returnsText() {
        // Arrange
        ConsoleMessageRenderer renderer = new ConsoleMessageRenderer();
        String text = "Hello, Pokemon world!";

        // Act
        String result = renderer.message(text);

        // Assert
        assertThat(result).isEqualTo(text);
    }

    @Test
    void message_withNull_returnsEmptyString() {
        // Arrange
        ConsoleMessageRenderer renderer = new ConsoleMessageRenderer();
        String text = null;

        // Act
        String result = renderer.message(text);

        // Assert
        assertThat(result).isEqualTo("");
    }

    @Test
    void success_withFormatAndArgs_returnsFormattedMessage() {
        // Arrange
        ConsoleMessageRenderer renderer = new ConsoleMessageRenderer();
        String format = "Added %d %s to your collection";
        Object[] args = {5, "Pikachu"};

        // Act
        String result = renderer.success(format, args);

        // Assert
        assertThat(result).isEqualTo("Added 5 Pikachu to your collection");
    }

    @Test
    void error_withFormatAndArgs_returnsFormattedMessage() {
        // Arrange
        ConsoleMessageRenderer renderer = new ConsoleMessageRenderer();
        String format = "Failed to add %s: %s";
        Object[] args = {"Charizard", "Not enough funds"};

        // Act
        String result = renderer.error(format, args);

        // Assert
        assertThat(result).isEqualTo("Failed to add Charizard: Not enough funds");
    }
}