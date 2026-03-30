package com.warehouse.hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DarkWarehouseAutomationHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(DarkWarehouseAutomationHubApplication.class, args);
    }
}
