package com.example.stocksync.exception;

public class VendorIntegrationException extends RuntimeException {

    public VendorIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }

    public VendorIntegrationException(String message) {
        super(message);
    }
}
