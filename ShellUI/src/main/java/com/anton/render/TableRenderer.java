package com.anton.render;

import java.util.List;

public interface TableRenderer {
    String renderTable(
        List<List<String>> rows,
        List<String> headers,
        String title,
        String emptyMessage);
}