package com.anton.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class CustomExceptionConfig
{
    @Bean
    @Primary
    public CLIExceptionResolver cliExceptionResolver() {
        return new CLIExceptionResolver();
    }
}
