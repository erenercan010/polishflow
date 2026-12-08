package com.polishflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. {@code @SpringBootApplication} tells Spring to scan this package
 * and everything below it for controllers, services, repositories and config.
 */
@SpringBootApplication
public class PolishFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolishFlowApplication.class, args);
    }
}
