package com.venkat.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * The entry point. Three annotations in one:
 *
 *   @Configuration      - this class can define beans
 *   @ComponentScan      - find @Component/@Service/@Repository/@RestController
 *                         in THIS package and everything below it
 *   @EnableAutoConfiguration - configure things based on what's on the classpath
 *
 * The package matters: component scanning starts HERE. Anything you write
 * outside com.venkat.orders will be invisible to Spring, and the symptom is
 * a confusing "no qualifying bean" error rather than a compile failure.
 */
@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Order Service API", version = "1.0",
        description = "Orders, with idempotent create and optimistic-locking updates"))
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
