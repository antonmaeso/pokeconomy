package com.anton.ui;

import com.anton.render.ListRenderer;
import com.anton.render.MessageRender;
import com.anton.render.TableRenderer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class TextUI implements TextUIInterface {
    private final MessageRender messages;
    private final ListRenderer lists;
    private final TableRenderer tables;

    public String message(String text) { return messages.message(text); }
    public String success(String fmt, Object... args) { return messages.success(fmt, args); }
    public String error(String fmt, Object... args) { return messages.error(fmt, args); }

    public <T> String list(Collection<T> items, Function<T,String> toLine, String title, String emptyMsg) {
        return lists.renderList(items, toLine, title, emptyMsg);
    }

    public String table(List<List<String>> rows, List<String> headers, String title, String emptyMsg) {
        return tables.renderTable(rows, headers, title, emptyMsg);
    }

}
