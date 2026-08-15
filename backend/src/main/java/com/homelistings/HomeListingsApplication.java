package com.homelistings;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Home Listings Search platform.
 * Enables Spring Boot auto-configuration and scheduled task support
 * (used by the nightly data ingestion job).
 */
@SpringBootApplication
@EnableScheduling
public class HomeListingsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HomeListingsApplication.class, args);
    }
}
