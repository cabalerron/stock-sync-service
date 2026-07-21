/*
 * Module Name  : GlobalExceptionHandler.java
 * Description  : Global exception handler for managing application-wide exceptions.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/**
 * GlobalExceptionHandler
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles VendorIntegrationException and returns a structured error response.
     * @param ex
     * @return
     */
    @ExceptionHandler(VendorIntegrationException.class)
    public ResponseEntity<Map<String, Object>> handleVendorIntegration(VendorIntegrationException ex) {
        log.error("Vendor integration error", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(errorBody(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage()));
    }

    /**
     * Handles all other unexpected exceptions and returns a structured error response.
     * @param ex
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorBody(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"));
    }

    /**
     * Constructs a structured error response body.
     * @param status
     * @param message
     * @return
     */
    private Map<String, Object> errorBody(HttpStatus status, String message) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        );
    }
}
