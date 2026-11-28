package com.salesanalytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Running main() starts an embedded Tomcat server on port 8080,
 * connects to MySQL and registers every @RestController.
 */
@SpringBootApplication
public class SalesAnalyticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SalesAnalyticsApplication.class, args);
    }
}
