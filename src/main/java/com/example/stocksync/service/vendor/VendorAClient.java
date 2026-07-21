/*
 * Module Name  : VendorAClient.java
 * Description  : Client for interacting with Vendor A's API.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service.vendor;

import com.example.stocksync.config.StockSyncProperties;
import com.example.stocksync.dto.VendorAProductResponse;
import com.example.stocksync.dto.VendorProduct;
import com.example.stocksync.exception.VendorIntegrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * VendorAClient
 */
@Slf4j
@Component
public class VendorAClient implements VendorClient {

    public static final String VENDOR_NAME = "vendor-a";

    private final RestClient.Builder restClientBuilder;
    private final StockSyncProperties properties;
    private final Environment environment;

    /**
     * Constructs a new VendorAClient.
     * @param restClientBuilder
     * @param properties
     * @param environment
     */
    public VendorAClient(RestClient.Builder restClientBuilder, StockSyncProperties properties, Environment environment) {
        this.restClientBuilder = restClientBuilder;
        this.properties = properties;
        this.environment = environment;
    }

    /**
     * Returns the vendor name identifier for Vendor A.
     */
    @Override
    public String vendorName() {
        return VENDOR_NAME;
    }

    /**
     * Fetches products from Vendor A's API.
     */
    @Override
    @Retryable(
            retryFor = RestClientException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2)
    )

    /**
     * Fetches products from Vendor A's API.
     * @return List of VendorProduct objects.
     */
    public List<VendorProduct> fetchProducts() {
        try {
            List<VendorAProductResponse> response = restClientBuilder.clone()
                    .baseUrl(resolveBaseUrl())
                    .build()
                    .get()
                    .uri(properties.vendorA().productsPath())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<VendorAProductResponse>>() {
                    });

            if (response == null) {
                return List.of();
            }

            return response.stream()
                    .map(p -> new VendorProduct(p.sku(), p.name(), p.stockQuantity(), VENDOR_NAME))
                    .toList();
        } catch (RestClientException ex) {
            log.warn("Vendor A call failed, will retry if attempts remain: {}", ex.getMessage());
            throw ex;
        }
    }

    /**
     * Resolves the base URL for Vendor A's API, replacing the port if running in a local test environment.
     * @return
     */
    private String resolveBaseUrl() {
        String configured = properties.vendorA().baseUrl();
        String localPort = environment.getProperty("local.server.port");
        if (localPort != null && configured.contains(":0/")) {
            return configured.replace(":0/", ":" + localPort + "/");
        }
        return configured;
    }

    /**
     * Recovery method for when all retry attempts fail. Logs the error and throws a VendorIntegrationException.
     * @param ex
     * @return
     */
    @Recover
    public List<VendorProduct> recover(RestClientException ex) {
        log.error("Vendor A unreachable after retries, skipping this sync cycle for vendor A", ex);
        throw new VendorIntegrationException("Vendor A unavailable after retries", ex);
    }
}