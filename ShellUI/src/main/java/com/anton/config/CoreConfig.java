package com.anton.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {"com.anton.core.auth", "com.anton.core.mapper"})
public class CoreConfig {
    // This configuration class ensures that the core auth and mapper components are scanned
}
