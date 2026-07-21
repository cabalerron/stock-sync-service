/*
 * Module Name  : VendorAProductResponse.java
 * Description  : DTO for representing the response structure from Vendor A's REST API.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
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
