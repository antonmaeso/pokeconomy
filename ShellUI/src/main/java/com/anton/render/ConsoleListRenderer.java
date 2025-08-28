package com.anton.render;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.function.Function;

@Component
public class ConsoleListRenderer implements ListRenderer
{
    @Override
    public <T> String renderList(
        Collection<T> items,
        Function<T, String> toLine,
        String title,
        String emptyMessage) {

        if (items == null || items.isEmpty()) return emptyMessage;
        StringBuilder sb = new StringBuilder();
        if (title != null && !title.isBlank()) sb.append(title).append('\n');
        items.forEach(i -> sb.append(toLine.apply(i)).append('\n'));
        return sb.toString().trim();

    }
}
