package com.anton.ui;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Interface for text-based user interface operations
 */
public interface TextUIInterface {
    
    /**
     * Displays a simple message
     * 
     * @param text the message text
     * @return the formatted message
     */
    String message(String text);
    
    /**
     * Displays a success message
     * 
     * @param fmt the format string
     * @param args the format arguments
     * @return the formatted success message
     */
    String success(String fmt, Object... args);
    
    /**
     * Displays an error message
     * 
     * @param fmt the format string
     * @param args the format arguments
     * @return the formatted error message
     */
    String error(String fmt, Object... args);
    
    /**
     * Displays a list of items
     * 
     * @param <T> the type of items in the list
     * @param items the collection of items to display
     * @param toLine a function to convert each item to a string
     * @param title the title of the list
     * @param emptyMsg the message to display if the list is empty
     * @return the formatted list
     */
    <T> String list(Collection<T> items, Function<T,String> toLine, String title, String emptyMsg);
    
    /**
     * Displays a table
     * 
     * @param rows the rows of the table
     * @param headers the headers of the table
     * @param title the title of the table
     * @param emptyMsg the message to display if the table is empty
     * @return the formatted table
     */
    String table(List<List<String>> rows, List<String> headers, String title, String emptyMsg);
}