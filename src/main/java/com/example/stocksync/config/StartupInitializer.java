/*
 * Module Name  : StartupInitializer.java
 * Description  : Initializes the application on startup, including seeding a sample CSV file for Vendor B if it doesn't exist.
 * ------------------------------------------------------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.config;

import com.example.stocksync.service.StockSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Initializes the application on startup.
 * Seeds a sample CSV file for Vendor B if it doesn't exist.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupInitializer implements CommandLineRunner {

    /**
     * Sample CSV content for Vendor B.
     */
    private static final String SAMPLE_CSV = """
            sku,name,stockQuantity
            ABC123,Product A,10
            XYZ456,Product B,0
            """;

    /**
     * Properties for the stock synchronization service.
     */
    private final StockSyncProperties properties;
    private final StockSyncService stockSyncService;

    /**
     * Runs on application startup.
     * Seeds a sample CSV file for Vendor B if it doesn't exist and triggers the stock synchronization process.
     * @param args command line arguments
     * @throws IOException if an I/O error occurs while seeding the CSV file
     * @throws VendorIntegrationException if an error occurs during the stock synchronization process
     * @see StockSyncService#syncAllVendors()
     * @see #seedSampleCsvIfMissing()
     */
    @Override
    public void run(String... args) throws IOException {
        seedSampleCsvIfMissing();
        stockSyncService.syncAllVendors();
    }

    /**
     * Seeds a sample CSV file for Vendor B if it doesn't exist.
     * @throws IOException
     */
    private void seedSampleCsvIfMissing() throws IOException {
        Path csvPath = Path.of(properties.vendorB().csvPath());
        if (Files.exists(csvPath)) {
            return;
        }
        Files.createDirectories(csvPath.getParent());
        Files.writeString(csvPath, SAMPLE_CSV, StandardCharsets.UTF_8);
        log.info("Seeded sample Vendor B CSV at {}", csvPath);
    }
}
