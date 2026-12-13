package com.example.billtracker;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BillTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillTrackerApplication.class, args);
    }

    // Injecting a Clock (instead of calling LocalDate.now() everywhere) lets tests control "today".
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}