package com.anton.config;

import org.springframework.core.annotation.Order;
import org.springframework.shell.command.CommandExceptionResolver;
import org.springframework.shell.command.CommandHandlingResult;
import com.anton.exception.PortfolioNotFoundException;
import org.springframework.stereotype.Component;

@Order(0)
@Component
public class CLIExceptionResolver implements CommandExceptionResolver {
    @Override
    public CommandHandlingResult resolve(Exception ex) {
        if (ex instanceof PortfolioNotFoundException e) {
            return CommandHandlingResult.of(e.getMessage() + "\n");
        } else if (ex instanceof RuntimeException e) {
            return CommandHandlingResult.of("An error occurred: " + e.getMessage() + "\n");
        }
        // Not handled here—let others try
        return null;
    }
}
