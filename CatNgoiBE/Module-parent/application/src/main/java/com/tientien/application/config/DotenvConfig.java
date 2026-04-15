package com.tientien.application.config;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Slf4j
@Configuration
public class DotenvConfig {
    
    @PostConstruct
    public void init() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing()
                    .load();
            
            // Set system properties for Spring Boot to use
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                System.setProperty(key, value);
                log.debug("Loaded environment variable: {}", key);
            });
            
            log.info("Environment variables loaded from .env file");
        } catch (Exception e) {
            log.warn("Could not load .env file: {}", e.getMessage());
            log.info("Using default environment variables");
        }
    }
}
