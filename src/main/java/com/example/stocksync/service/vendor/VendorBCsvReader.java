/*
 * Module Name  : VendorBCsvReader.java
 * Description  : CSV reader for fetching product data from Vendor B's CSV file.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service.vendor;

import com.example.stocksync.config.StockSyncProperties;
import com.example.stocksync.dto.VendorProduct;
import com.example.stocksync.exception.VendorIntegrationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * VendorBCsvReader
 */
@Slf4j
@Component
public class VendorBCsvReader implements VendorClient {

    public static final String VENDOR_NAME = "vendor-b";

    private final Path csvPath;

    /**
     * Constructs a new VendorBCsvReader with the given properties.
     * @param properties
     */
    public VendorBCsvReader(StockSyncProperties properties) {
        this.csvPath = Path.of(properties.vendorB().csvPath());
    }

    /**
     * Returns the name of the vendor.
     * @return
     */
    @Override
    public String vendorName() {
        return VENDOR_NAME;
    }

    /**
     * Fetches products from the Vendor B CSV file.
     * @return List of VendorProduct objects.
     */
    @Override
    public List<VendorProduct> fetchProducts() {
        if (!Files.exists(csvPath)) {
            throw new VendorIntegrationException("Vendor B CSV file not found at " + csvPath);
        }

        try (Reader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .build();

            try (CSVParser parser = new CSVParser(reader, format)) {
                return parser.stream()
                        .map(this::toVendorProduct)
                        .filter(java.util.Objects::nonNull)
                        .toList();
            }
        } catch (IOException ex) {
            throw new VendorIntegrationException("Failed to read Vendor B CSV at " + csvPath, ex);
        }
    }

    /**
     * Converts a CSVRecord to a VendorProduct. If the record is malformed, logs a warning and returns null.
     * @param record
     * @return
     */
    private VendorProduct toVendorProduct(CSVRecord record) {
        try {
            String sku = record.get("sku");
            String name = record.get("name");
            int stockQuantity = Integer.parseInt(record.get("stockQuantity"));
            return new VendorProduct(sku, name, stockQuantity, VENDOR_NAME);
        } catch (IllegalArgumentException ex) {
            // Malformed row (bad number, missing column) — skip it rather than fail the whole sync.
            log.warn("Skipping malformed Vendor B CSV row {}: {}", record.getRecordNumber(), ex.getMessage());
            return null;
        }
    }
}
