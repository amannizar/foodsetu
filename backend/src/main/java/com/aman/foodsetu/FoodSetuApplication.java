package com.aman.foodsetu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * FoodSetu backend entry point.
 *
 * @EnableScheduling turns on the @Scheduled expiry job
 * (see service/ExpiryScheduler.java).
 */
@SpringBootApplication
@EnableScheduling
public class FoodSetuApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodSetuApplication.class, args);
    }
}
