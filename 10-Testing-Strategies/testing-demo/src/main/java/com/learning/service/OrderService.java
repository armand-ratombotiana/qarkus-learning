package com.learning.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;
import java.math.BigDecimal;

/**
 * Service for processing orders
 * Demonstrates mocking dependencies in tests
 */
@ApplicationScoped
public class OrderService {

    private static final Logger LOG = Logger.getLogger(OrderService.class);

    @Inject
    ProductService productService;

    @Inject
    PaymentService paymentService;

    @Inject
    NotificationService notificationService;

    @Transactional
    public String processOrder(Long productId, int quantity, String customerEmail) {
        LOG.infof("Processing order for product %d, quantity %d", productId, quantity);

        // Check stock availability
        if (!productService.isInStock(productId)) {
            throw new IllegalStateException("Product out of stock");
        }

        // Get product details
        var product = productService.getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        // Calculate total
        BigDecimal total = product.price.multiply(new BigDecimal(quantity));

        // Process payment
        boolean paymentSuccess = paymentService.processPayment(customerEmail, total);
        if (!paymentSuccess) {
            throw new IllegalStateException("Payment failed");
        }

        // Reduce stock
        productService.reduceStock(productId, quantity);

        // Send notification
        notificationService.sendOrderConfirmation(customerEmail, product.name, quantity);

        String orderId = "ORD-" + System.currentTimeMillis();
        LOG.infof("Order processed successfully: %s", orderId);

        return orderId;
    }
}
