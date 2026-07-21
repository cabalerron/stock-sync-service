/*
 * Module Name  : StockSyncService.java
 * Description  : Service for synchronizing stock information across different vendor sources.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service;

import com.example.stocksync.dto.VendorProduct;
import com.example.stocksync.exception.VendorIntegrationException;
import com.example.stocksync.model.Product;
import com.example.stocksync.repository.ProductRepository;
import com.example.stocksync.service.vendor.VendorClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * StockSyncService
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockSyncService {

    private final List<VendorClient> vendorClients;
    private final ProductRepository productRepository;

    /**
     * Scheduled method to sync stock information across all vendors.
     */
    @Scheduled(cron = "${stock-sync.scheduler.cron}")
    public void scheduledSync() {
        log.info("Starting scheduled stock sync for {} vendor(s)", vendorClients.size());
        syncAllVendors();
    }

    /**
     * Syncs products from all vendors.
     */
    public void syncAllVendors() {
        for (VendorClient client : vendorClients) {
            try {
                syncVendor(client);
            } catch (VendorIntegrationException ex) {
                // One vendor failing should not stop the others from syncing.
                log.error("Sync failed for {}: {}", client.vendorName(), ex.getMessage());
            }
        }
    }

    /**
     * Syncs products from a specific vendor. Fetches products and upserts them into the database.
     * @param client
     */
    @Transactional
    public void syncVendor(VendorClient client) {
        List<VendorProduct> fetched = client.fetchProducts();
        log.info("Fetched {} product(s) from {}", fetched.size(), client.vendorName());

        for (VendorProduct vendorProduct : fetched) {
            upsertAndDetectZeroStock(vendorProduct);
        }
    }

    /**
     * Upserts a VendorProduct into the database and detects if it has gone out of stock.
     * @param vendorProduct
     */
    private void upsertAndDetectZeroStock(VendorProduct vendorProduct) {
        Product existing = productRepository
                .findBySkuAndVendor(vendorProduct.sku(), vendorProduct.vendor())
                .orElse(null);

        boolean wentOutOfStock = existing != null
                && existing.getStockQuantity() != null
                && existing.getStockQuantity() > 0
                && vendorProduct.stockQuantity() != null
                && vendorProduct.stockQuantity() == 0;

        Product toSave = existing != null ? existing : new Product();
        toSave.setSku(vendorProduct.sku());
        toSave.setName(vendorProduct.name());
        toSave.setStockQuantity(vendorProduct.stockQuantity());
        toSave.setVendor(vendorProduct.vendor());
        toSave.setLastUpdatedAt(Instant.now());

        productRepository.save(toSave);

        if (wentOutOfStock) {
            log.warn("OUT OF STOCK: sku={} vendor={} name='{}' transitioned {} -> 0",
                    vendorProduct.sku(), vendorProduct.vendor(), vendorProduct.name(),
                    existing.getStockQuantity());
        }
    }
}
