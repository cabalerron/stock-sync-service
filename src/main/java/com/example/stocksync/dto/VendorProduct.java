package com.example.stocksync.dto;

public record VendorProduct(
        String sku,
        String name,
        Integer stockQuantity,
        String vendor
) {
}
