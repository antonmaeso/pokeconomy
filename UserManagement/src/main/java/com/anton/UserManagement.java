package com.anton;

import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@ComponentScan(basePackages = "com.anton.service")
@EntityScan(basePackages = "com.anton.core.model")
public class UserManagement {
    public static void main(String[] args) {
        SpringApplication.run(UserManagement.class, args);
    }

}
