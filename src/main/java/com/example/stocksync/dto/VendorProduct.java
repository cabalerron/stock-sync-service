/*
 * Module Name  : VendorProduct.java
 * Description  : DTO for representing a product from any vendor.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.dto;

/**
 * VendorProduct
 * @param sku
 * @param name
 * @param stockQuantity
 * @param vendor
 */
public record VendorProduct(
        String sku,
        String name,
        Integer stockQuantity,
        String vendor
) {
}
