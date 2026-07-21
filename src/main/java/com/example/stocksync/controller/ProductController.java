package com.example.stocksync.controller;

import com.example.stocksync.model.Product;
import com.example.stocksync.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Products", description = "Latest known stock levels across vendors")
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    @Operation(summary = "List the latest stock for all products across all vendors")
    @GetMapping("/products")
    public List<Product> getProducts() {
        return productRepository.findAll();
    }
}
