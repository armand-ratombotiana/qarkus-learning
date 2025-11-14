package com.learning.service;

import com.learning.model.Product;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService using mocks
 * Demonstrates @InjectMock for testing services with dependencies
 */
@QuarkusTest
class OrderServiceTest {

    @Inject
    OrderService orderService;

    @InjectMock
    PaymentService paymentService;

    @InjectMock
    NotificationService notificationService;

    // We'll use real ProductService for database operations
    @Inject
    ProductService productService;

    private Product testProduct;

    @BeforeEach
    @Transactional
    void setUp() {
        // Clean database and create test product
        Product.deleteAll();
        testProduct = productService.createProduct(
            new Product("Test Product", "Test Description", new BigDecimal("50.00"), 10)
        );

        // Reset mocks
        Mockito.reset(paymentService, notificationService);
    }

    @Test
    void testProcessOrderSuccess() {
        // Given
        when(paymentService.processPayment(anyString(), any(BigDecimal.class))).thenReturn(true);
        doNothing().when(notificationService).sendOrderConfirmation(anyString(), anyString(), anyInt());

        // When
        String orderId = orderService.processOrder(testProduct.id, 2, "customer@example.com");

        // Then
        assertNotNull(orderId);
        assertTrue(orderId.startsWith("ORD-"));

        // Verify interactions
        verify(paymentService, times(1)).processPayment(
            eq("customer@example.com"),
            eq(new BigDecimal("100.00")) // 50.00 * 2
        );
        verify(notificationService, times(1)).sendOrderConfirmation(
            eq("customer@example.com"),
            eq("Test Product"),
            eq(2)
        );

        // Verify stock was reduced
        Product updated = productService.getProductById(testProduct.id);
        assertEquals(8, updated.stock);
    }

    @Test
    void testProcessOrderPaymentFailure() {
        // Given
        when(paymentService.processPayment(anyString(), any(BigDecimal.class))).thenReturn(false);

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            orderService.processOrder(testProduct.id, 2, "customer@example.com");
        });

        // Verify payment was attempted
        verify(paymentService, times(1)).processPayment(anyString(), any(BigDecimal.class));

        // Verify notification was NOT sent
        verify(notificationService, never()).sendOrderConfirmation(anyString(), anyString(), anyInt());

        // Verify stock was NOT reduced (transaction rollback)
        Product unchanged = productService.getProductById(testProduct.id);
        assertEquals(10, unchanged.stock);
    }

    @Test
    void testProcessOrderOutOfStock() {
        // Given - create product with zero stock
        Product outOfStockProduct = productService.createProduct(
            new Product("Out of Stock", "No stock", new BigDecimal("30.00"), 0)
        );

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            orderService.processOrder(outOfStockProduct.id, 1, "customer@example.com");
        });

        // Verify payment was NOT attempted
        verify(paymentService, never()).processPayment(anyString(), any(BigDecimal.class));

        // Verify notification was NOT sent
        verify(notificationService, never()).sendOrderConfirmation(anyString(), anyString(), anyInt());
    }

    @Test
    void testProcessOrderInsufficientStock() {
        // Given
        when(paymentService.processPayment(anyString(), any(BigDecimal.class))).thenReturn(true);

        // When & Then - try to order more than available stock
        assertThrows(IllegalStateException.class, () -> {
            orderService.processOrder(testProduct.id, 15, "customer@example.com");
        });

        // Verify payment was attempted
        verify(paymentService, times(1)).processPayment(anyString(), any(BigDecimal.class));

        // Verify notification was NOT sent
        verify(notificationService, never()).sendOrderConfirmation(anyString(), anyString(), anyInt());
    }

    @Test
    void testProcessOrderProductNotFound() {
        // When & Then - product not found returns as out of stock
        assertThrows(IllegalStateException.class, () -> {
            orderService.processOrder(9999L, 1, "customer@example.com");
        });

        // Verify no interactions with external services
        verify(paymentService, never()).processPayment(anyString(), any(BigDecimal.class));
        verify(notificationService, never()).sendOrderConfirmation(anyString(), anyString(), anyInt());
    }

    @Test
    void testProcessOrderWithCustomVerification() {
        // Given
        when(paymentService.processPayment(anyString(), any(BigDecimal.class))).thenReturn(true);

        // When
        orderService.processOrder(testProduct.id, 3, "test@example.com");

        // Then - Custom argument capture and verification
        verify(paymentService).processPayment(
            argThat(email -> email.contains("@")),
            argThat(amount -> amount.compareTo(BigDecimal.ZERO) > 0)
        );

        verify(notificationService).sendOrderConfirmation(
            eq("test@example.com"),
            eq("Test Product"),
            eq(3)
        );
    }
}
