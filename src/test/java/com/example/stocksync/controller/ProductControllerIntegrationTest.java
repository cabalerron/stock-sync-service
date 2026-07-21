/*
 * Module Name  : ProductControllerIntegrationTest.java
 * Description  : Integration tests for the ProductController.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.controller;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

    private static Path tempCsv;

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void createTempCsv() throws IOException {
        tempCsv = Files.createTempFile("vendor-b-test", ".csv");
        Files.writeString(tempCsv, """
                sku,name,stockQuantity
                CSV001,CSV Product,7
                """, StandardCharsets.UTF_8);
    }

    @DynamicPropertySource
    static void overrideVendorBPath(DynamicPropertyRegistry registry) {
        registry.add("stock-sync.vendor-b.csv-path", () -> tempCsv.toString());
    }

    @Test
    void getProductsReturnsDataSyncedFromBothVendors() throws Exception {
        // StartupInitializer already ran a sync at context startup.
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.sku == 'CSV001')]").exists())
                .andExpect(jsonPath("$[?(@.sku == 'ABC123' && @.vendor == 'vendor-a')]").exists());
    }
}
