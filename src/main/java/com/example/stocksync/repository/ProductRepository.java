/*
 * Module Name  : ProductRepository.java
 * Description  : Repository interface for managing Product entities.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.repository;

import com.example.stocksync.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * ProductRepository
 */
public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findBySkuAndVendor(String sku, String vendor);
}
