/*
 * Module Name  : VendorBCsvReaderTest.java
 * Description  : Unit tests for the VendorBCsvReader.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service;

import com.example.stocksync.config.StockSyncProperties;
import com.example.stocksync.dto.VendorProduct;
import com.example.stocksync.exception.VendorIntegrationException;
import com.example.stocksync.service.vendor.VendorBCsvReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VendorBCsvReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void parsesValidCsvIntoVendorProducts() throws IOException {
        Path csv = tempDir.resolve("stock.csv");
        Files.writeString(csv, """
                sku,name,stockQuantity
                ABC123,Product A,10
                XYZ456,Product B,0
                """, StandardCharsets.UTF_8);

        VendorBCsvReader reader = new VendorBCsvReader(propsFor(csv));
        List<VendorProduct> products = reader.fetchProducts();

        assertThat(products).hasSize(2);
        assertThat(products.get(0)).isEqualTo(new VendorProduct("ABC123", "Product A", 10, "vendor-b"));
        assertThat(products.get(1).stockQuantity()).isZero();
    }

    @Test
    void skipsMalformedRowsInsteadOfFailingWholeSync() throws IOException {
        Path csv = tempDir.resolve("stock.csv");
        Files.writeString(csv, """
                sku,name,stockQuantity
                ABC123,Product A,10
                BAD001,Broken Row,not-a-number
                XYZ456,Product B,0
                """, StandardCharsets.UTF_8);

        VendorBCsvReader reader = new VendorBCsvReader(propsFor(csv));
        List<VendorProduct> products = reader.fetchProducts();

        assertThat(products).hasSize(2);
        assertThat(products).extracting(VendorProduct::sku).containsExactly("ABC123", "XYZ456");
    }

    @Test
    void throwsVendorIntegrationExceptionWhenFileMissing() {
        Path missing = tempDir.resolve("does-not-exist.csv");
        VendorBCsvReader reader = new VendorBCsvReader(propsFor(missing));

        assertThatThrownBy(reader::fetchProducts)
                .isInstanceOf(VendorIntegrationException.class);
    }

    private StockSyncProperties propsFor(Path csvPath) {
        return new StockSyncProperties(
                new StockSyncProperties.Scheduler("0 */5 * * * *"),
                new StockSyncProperties.VendorA("http://localhost:8080", "/products"),
                new StockSyncProperties.VendorB(csvPath.toString())
        );
    }
}
