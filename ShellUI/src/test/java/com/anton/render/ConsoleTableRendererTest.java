package com.anton.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.List;

class ConsoleTableRendererTest {

    @Test
    void renderTable_withData_returnsFormattedTable() {
        // Arrange
        ConsoleTableRenderer renderer = new ConsoleTableRenderer();
        List<List<String>> rows = List.of(
            List.of("Pikachu", "10"),
            List.of("Charizard", "5"),
            List.of("Bulbasaur", "8")
        );
        List<String> headers = List.of("Pokemon", "Quantity");
        String title = "Available stocks";
        String emptyMsg = "No stocks available";

        // Act
        String result = renderer.renderTable(rows, headers, title, emptyMsg);

        // Assert
        String expected = 
            "Available stocks\n" +
            "Pokemon    Quantity\n" +
            "--------  --------\n" +
            "Pikachu    10\n" +
            "Charizard  5\n" +
            "Bulbasaur  8";
        
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void renderTable_withEmptyData_returnsEmptyMessage() {
        // Arrange
        ConsoleTableRenderer renderer = new ConsoleTableRenderer();
        List<List<String>> rows = List.of();
        List<String> headers = List.of("Pokemon", "Quantity");
        String title = "Available stocks";
        String emptyMsg = "No stocks available";

        // Act
        String result = renderer.renderTable(rows, headers, title, emptyMsg);

        // Assert
        assertThat(result).isEqualTo(emptyMsg);
    }

    @Test
    void renderTable_withNullData_returnsEmptyMessage() {
        // Arrange
        ConsoleTableRenderer renderer = new ConsoleTableRenderer();
        List<List<String>> rows = null;
        List<String> headers = List.of("Pokemon", "Quantity");
        String title = "Available stocks";
        String emptyMsg = "No stocks available";

        // Act
        String result = renderer.renderTable(rows, headers, title, emptyMsg);

        // Assert
        assertThat(result).isEqualTo(emptyMsg);
    }

    @Test
    void renderTable_withoutHeaders_rendersDataOnly() {
        // Arrange
        ConsoleTableRenderer renderer = new ConsoleTableRenderer();
        List<List<String>> rows = List.of(
            List.of("Pikachu", "10"),
            List.of("Charizard", "5")
        );
        List<String> headers = null;
        String title = "Available stocks";
        String emptyMsg = "No stocks available";

        // Act
        String result = renderer.renderTable(rows, headers, title, emptyMsg);

        // Assert
        String expected = 
            "Available stocks\n" +
            "Pikachu    10\n" +
            "Charizard  5";
        
        assertThat(result).isEqualTo(expected);
    }
}