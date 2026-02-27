package com.baithak;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Baithak ERP System.
 * 
 * @author Baithak Development Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class BaithakApplication {

    public static void main(String[] args) {
        SpringApplication.run(BaithakApplication.class, args);
    }
}
