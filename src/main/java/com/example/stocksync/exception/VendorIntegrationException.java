/*
 * Module Name  : VendorIntegrationException.java
 * Description  : Exception thrown when there is an integration issue with a vendor's API.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.exception;

/**
 * VendorIntegrationException
 */
public class VendorIntegrationException extends RuntimeException {

    public VendorIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }

    public VendorIntegrationException(String message) {
        super(message);
    }
}
