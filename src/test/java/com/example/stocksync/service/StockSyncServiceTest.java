/*
 * Module Name  : StockSyncServiceTest.java
 * Description  : Unit tests for the StockSyncService.
 * --------------------------------------------------------------------------------
 * Modification History
 * Date         Version     Author          Description
 * 07/21/2026   00.001      SyntaxErron     Initial creation
 */
package com.example.stocksync.service;

import com.example.stocksync.dto.VendorProduct;
import com.example.stocksync.model.Product;
import com.example.stocksync.repository.ProductRepository;
import com.example.stocksync.service.vendor.VendorClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockSyncServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private VendorClient vendorClient;

    private StockSyncService stockSyncService;

    @BeforeEach
    void setUp() {
        stockSyncService = new StockSyncService(List.of(vendorClient), productRepository);
        when(vendorClient.vendorName()).thenReturn("vendor-test");
    }

    @Test
    void createsNewProductWhenNoneExists() {
        VendorProduct incoming = new VendorProduct("SKU1", "Widget", 5, "vendor-test");
        when(vendorClient.fetchProducts()).thenReturn(List.of(incoming));
        when(productRepository.findBySkuAndVendor("SKU1", "vendor-test")).thenReturn(Optional.empty());

        stockSyncService.syncVendor(vendorClient);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        Product saved = captor.getValue();
        assertThat(saved.getSku()).isEqualTo("SKU1");
        assertThat(saved.getStockQuantity()).isEqualTo(5);
        assertThat(saved.getVendor()).isEqualTo("vendor-test");
    }

    @Test
    void updatesExistingProductStock() {
        Product existing = Product.builder()
                .id(UUID.randomUUID())
                .sku("SKU1")
                .name("Widget")
                .stockQuantity(5)
                .vendor("vendor-test")
                .lastUpdatedAt(Instant.now().minusSeconds(60))
                .build();

        VendorProduct incoming = new VendorProduct("SKU1", "Widget", 3, "vendor-test");
        when(vendorClient.fetchProducts()).thenReturn(List.of(incoming));
        when(productRepository.findBySkuAndVendor("SKU1", "vendor-test")).thenReturn(Optional.of(existing));

        stockSyncService.syncVendor(vendorClient);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getStockQuantity()).isEqualTo(3);
    }

    @Test
    void detectsTransitionFromInStockToOutOfStock() {
        Product existing = Product.builder()
                .id(UUID.randomUUID())
                .sku("SKU1")
                .name("Widget")
                .stockQuantity(5)
                .vendor("vendor-test")
                .lastUpdatedAt(Instant.now().minusSeconds(60))
                .build();

        VendorProduct incoming = new VendorProduct("SKU1", "Widget", 0, "vendor-test");
        when(vendorClient.fetchProducts()).thenReturn(List.of(incoming));
        when(productRepository.findBySkuAndVendor("SKU1", "vendor-test")).thenReturn(Optional.of(existing));

        Logger logbackLogger = (Logger) LoggerFactory.getLogger(StockSyncService.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logbackLogger.addAppender(appender);

        stockSyncService.syncVendor(vendorClient);

        boolean loggedOutOfStock = appender.list.stream()
                .anyMatch(e -> e.getLevel().toString().equals(Level.WARN.toString())
                        && e.getFormattedMessage().contains("OUT OF STOCK"));
        assertThat(loggedOutOfStock).isTrue();

        logbackLogger.detachAppender(appender);
    }

    @Test
    void doesNotFlagWhenStockWasAlreadyZero() {
        Product existing = Product.builder()
                .id(UUID.randomUUID())
                .sku("SKU1")
                .name("Widget")
                .stockQuantity(0)
                .vendor("vendor-test")
                .lastUpdatedAt(Instant.now().minusSeconds(60))
                .build();

        VendorProduct incoming = new VendorProduct("SKU1", "Widget", 0, "vendor-test");
        when(vendorClient.fetchProducts()).thenReturn(List.of(incoming));
        when(productRepository.findBySkuAndVendor("SKU1", "vendor-test")).thenReturn(Optional.of(existing));

        Logger logbackLogger = (Logger) LoggerFactory.getLogger(StockSyncService.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logbackLogger.addAppender(appender);

        stockSyncService.syncVendor(vendorClient);

        boolean loggedOutOfStock = appender.list.stream()
                .anyMatch(e -> e.getFormattedMessage().contains("OUT OF STOCK"));
        assertThat(loggedOutOfStock).isFalse();

        logbackLogger.detachAppender(appender);
    }

    @Test
    void oneVendorFailureDoesNotPreventOtherVendorSync() {
        VendorClient failingClient = mock(VendorClient.class);
        when(failingClient.vendorName()).thenReturn("failing-vendor");
        when(failingClient.fetchProducts())
                .thenThrow(new com.example.stocksync.exception.VendorIntegrationException("boom"));

        VendorProduct incoming = new VendorProduct("SKU1", "Widget", 5, "vendor-test");
        when(vendorClient.fetchProducts()).thenReturn(List.of(incoming));
        when(productRepository.findBySkuAndVendor("SKU1", "vendor-test")).thenReturn(Optional.empty());

        StockSyncService multiVendorService =
                new StockSyncService(List.of(failingClient, vendorClient), productRepository);

        multiVendorService.syncAllVendors();

        verify(productRepository, times(1)).save(any());
    }
}
