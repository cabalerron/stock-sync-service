package com.example.stocksync.dto;

/**
 * Raw JSON shape returned by Vendor A's REST API
 * { "sku": "ABC123", "name": "Product A", "stockQuantity": 8 }
 */
public record VendorAProductResponse(
        String sku,
        String name,
        Integer stockQuantity
) {
}
