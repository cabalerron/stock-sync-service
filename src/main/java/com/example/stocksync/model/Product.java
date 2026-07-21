/*
 * Module Name  : Product.java
 * Description  : Entity representing a product in the stock synchronization service.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Product
 */
@Entity
@Table(
        name = "products",
        uniqueConstraints = @UniqueConstraint(columnNames = {"sku", "vendor"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /**
     * Unique identifier for the product.
     */ 
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /**
     * Stock Keeping Unit (SKU) of the product, unique per vendor.
     */
    @Column(nullable = false)
    private String sku;

    /**
     * Name of the product.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Current stock quantity of the product.
     */
    @Column(nullable = false)
    private Integer stockQuantity;

    /**
     * Vendor associated with the product.
     */
    @Column(nullable = false)
    private String vendor;

    /**
     * Timestamp of the last update to the product.
     */
    @Column(nullable = false)
    private Instant lastUpdatedAt;
}
