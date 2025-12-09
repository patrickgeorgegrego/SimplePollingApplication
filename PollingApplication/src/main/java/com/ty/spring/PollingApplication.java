package com.ty.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class. Also seeds example data at startup.
 */
@SpringBootApplication
public class PollingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PollingApplication.class, args);
    }

    // Simple seeder: creates two users and five candidates on first run
   
}
