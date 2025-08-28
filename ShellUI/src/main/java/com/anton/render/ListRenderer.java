package com.anton.render;

import java.util.Collection;
import java.util.function.Function;

public interface ListRenderer
{
    <T> String renderList(Collection<T> items,
        Function<T, String> toLine,
        String title,
        String emptyMessage);
}
