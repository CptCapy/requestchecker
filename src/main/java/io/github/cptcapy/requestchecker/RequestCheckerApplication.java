package io.github.cptcapy.requestchecker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the Request Checker service.
 */
@SpringBootApplication
public class RequestCheckerApplication {

    /**
     * Runs the Spring Boot application.
     */
    static void main(String[] args) {
        SpringApplication.run(RequestCheckerApplication.class, args);
    }
}
