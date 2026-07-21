/*
 * Module Name  : StockSyncProperties.java
 * Description  : Configuration properties for the stock synchronization service.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * StockSyncProperties
 * @param scheduler
 * @param vendorA
 * @param vendorB
 */
@ConfigurationProperties(prefix = "stock-sync")
public record StockSyncProperties(
        Scheduler scheduler,
        VendorA vendorA,
        VendorB vendorB
) {
    public record Scheduler(String cron) {
    }

    public record VendorA(String baseUrl, String productsPath) {
    }

    public record VendorB(String csvPath) {
    }
}
