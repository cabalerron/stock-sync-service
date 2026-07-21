package com.example.stocksync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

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
