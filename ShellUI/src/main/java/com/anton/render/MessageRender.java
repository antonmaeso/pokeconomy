package com.anton.render;

public interface MessageRender
{
    String message(String text);
    default String success(String fmt, Object... args) { return message(String.format(fmt, args)); }
    default String error(String fmt, Object... args)   { return message(String.format(fmt, args)); }
}
