package com.sentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * API Key Sentinel Application Entry Point.
 * 
 * Configured with:
 * - @SpringBootApplication: Triggers component scanning, auto-configuration, and property support.
 * - @EnableScheduling: Activates background scheduling for automated daily API key expiration checks.
 */
@SpringBootApplication
@EnableScheduling
public class ApiKeySentinelApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiKeySentinelApplication.class, args);
    }
}

