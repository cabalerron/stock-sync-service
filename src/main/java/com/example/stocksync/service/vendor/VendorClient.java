/*
 * Module Name  : VendorClient.java
 * Description  : Interface for interacting with different vendor product-stock sources.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service.vendor;

import com.example.stocksync.dto.VendorProduct;

import java.util.List;

/**
 * Abstraction over a vendor's product-stock source.
 * Vendor A implements this over a REST call, Vendor B over a CSV file read —
 * the sync service does not need to know which.
 */
public interface VendorClient {

    /**
     * Identifier used to tag persisted products, e.g. "vendor-a", "vendor-b".
     */
    String vendorName();

    List<VendorProduct> fetchProducts();
}
