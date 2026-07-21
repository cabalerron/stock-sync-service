/*
 * Module Name  : ProductController.java
 * Description  : Controller for managing product information and stock levels.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.controller;

import com.example.stocksync.model.Product;
import com.example.stocksync.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ProductController
 */
@Tag(name = "Products", description = "Latest known stock levels across vendors")
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    /**
     * Endpoint to retrieve the latest stock information for all products across all vendors.
     * @return
     */
    @Operation(summary = "List the latest stock for all products across all vendors")
    @GetMapping("/products")
    public List<Product> getProducts() {
        return productRepository.findAll();
    }
}
