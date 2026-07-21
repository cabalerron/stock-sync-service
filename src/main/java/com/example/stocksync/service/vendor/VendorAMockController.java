/*
 * Module Name  : VendorAMockController.java
 * Description  : Mock controller for simulating Vendor A's API responses.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service.vendor;

import com.example.stocksync.dto.VendorAProductResponse;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * VendorAMockController
 */
@Hidden 
@RestController
@RequestMapping("/vendor-a-mock")
public class VendorAMockController {

    /**
     * Endpoint to simulate Vendor A's product API response. Returns a list of products with their stock levels.
     * @return
     */
    @GetMapping("/products")
    public List<VendorAProductResponse> products() {
        return List.of(
                new VendorAProductResponse("ABC123", "Product A", 8),
                new VendorAProductResponse("LMN789", "Product C", 0)
        );
    }
}
