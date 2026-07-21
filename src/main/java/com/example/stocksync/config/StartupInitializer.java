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

@Slf4j
@Component
@RequiredArgsConstructor
public class StartupInitializer implements CommandLineRunner {

    private static final String SAMPLE_CSV = """
            sku,name,stockQuantity
            ABC123,Product A,10
            XYZ456,Product B,0
            """;

    private final StockSyncProperties properties;
    private final StockSyncService stockSyncService;

    @Override
    public void run(String... args) throws IOException {
        seedSampleCsvIfMissing();
        stockSyncService.syncAllVendors();
    }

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
