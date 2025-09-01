package com.anton;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@Configuration
@ComponentScan(basePackages = "com.anton.portfolio")
@EntityScan(basePackages = "com.anton.core.model")
public class PortfolioApplication {
}
