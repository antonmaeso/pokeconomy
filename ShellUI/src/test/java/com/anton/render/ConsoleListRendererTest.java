package com.anton.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

class ConsoleListRendererTest {

    @Test
    void renderList_withData_returnsFormattedList() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<String> items = List.of("Pikachu", "Charizard", "Bulbasaur");
        Function<String, String> toLine = item -> item;
        String title = "Pokemon List";
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        String expected = 
            "Pokemon List\n" +
            "Pikachu\n" +
            "Charizard\n" +
            "Bulbasaur";

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void renderList_withEmptyData_returnsEmptyMessage() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<String> items = List.of();
        Function<String, String> toLine = item -> item;
        String title = "Pokemon List";
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        assertThat(result).isEqualTo(emptyMsg);
    }

    @Test
    void renderList_withNullData_returnsEmptyMessage() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<String> items = null;
        Function<String, String> toLine = item -> item;
        String title = "Pokemon List";
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        assertThat(result).isEqualTo(emptyMsg);
    }

    @Test
    void renderList_withoutTitle_rendersItemsOnly() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<String> items = List.of("Pikachu", "Charizard");
        Function<String, String> toLine = item -> item;
        String title = null;
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        String expected = 
            "Pikachu\n" +
            "Charizard";

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void renderList_withEmptyTitle_rendersItemsOnly() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<String> items = List.of("Pikachu", "Charizard");
        Function<String, String> toLine = item -> item;
        String title = "";
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        String expected = 
            "Pikachu\n" +
            "Charizard";

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void renderList_withCustomTransformation_appliesTransformation() {
        // Arrange
        ConsoleListRenderer renderer = new ConsoleListRenderer();
        List<Integer> items = List.of(1, 2, 3);
        Function<Integer, String> toLine = num -> "Pokemon #" + num;
        String title = "Pokemon List";
        String emptyMsg = "No Pokemon available";

        // Act
        String result = renderer.renderList(items, toLine, title, emptyMsg);

        // Assert
        String expected = 
            "Pokemon List\n" +
            "Pokemon #1\n" +
            "Pokemon #2\n" +
            "Pokemon #3";

        assertThat(result).isEqualTo(expected);
    }
}