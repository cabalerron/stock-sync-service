/*
 * Module Name  : StockSyncServiceApplication.java
 * Description  : Application class for the stock synchronization service.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * StockSyncServiceApplication
 */
@SpringBootApplication
@EnableScheduling
@EnableRetry
@ConfigurationPropertiesScan
public class StockSyncServiceApplication {

    /**
     * Main method to run the stock synchronization service application.
     * @param args
     */
    public static void main(String[] args) {
        SpringApplication.run(StockSyncServiceApplication.class, args);
    }
}
