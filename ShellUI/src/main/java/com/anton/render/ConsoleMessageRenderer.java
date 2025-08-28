package com.anton.render;

import org.springframework.stereotype.Component;

@Component
public class ConsoleMessageRenderer implements MessageRender
{
    @Override public String message(String text) { return text == null ? "" : text; }

}
