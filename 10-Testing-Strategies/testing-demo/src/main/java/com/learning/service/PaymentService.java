package com.learning.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * PaymentService handles payment processing logic.
 */
@ApplicationScoped
public class PaymentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentService.class);

    /**
     * Processes a payment.
     *
     * @param amount the payment amount
     * @param cardNumber the card number
     * @return true if payment is successful
     */
    public boolean processPayment(BigDecimal amount, String cardNumber) {
        LOGGER.info("Processing payment of {} with card: {}", amount, maskCardNumber(cardNumber));

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            LOGGER.error("Invalid payment amount: {}", amount);
            return false;
        }

        // Validate card number
        if (!isValidCardNumber(cardNumber)) {
            LOGGER.error("Invalid card number");
            return false;
        }

        // Simulate payment processing
        try {
            simulatePaymentGateway(amount, cardNumber);
            LOGGER.info("Payment processed successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Payment processing failed", e);
            return false;
        }
    }

    /**
     * Validates a card number using Luhn algorithm.
     *
     * @param cardNumber the card number to validate
     * @return true if valid
     */
    public boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return false;
        }

        // Remove spaces and dashes
        String cleanCardNumber = cardNumber.replaceAll("[\\s-]", "");

        // Check if it's all digits
        if (!cleanCardNumber.matches("\\d+")) {
            return false;
        }

        // Check length (typically 13-19 digits)
        if (cleanCardNumber.length() < 13 || cleanCardNumber.length() > 19) {
            return false;
        }

        // Luhn algorithm
        return luhnCheck(cleanCardNumber);
    }

    /**
     * Luhn algorithm for card validation.
     *
     * @param cardNumber the card number
     * @return true if valid
     */
    private boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean isEven = false;

        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(cardNumber.charAt(i));

            if (isEven) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            isEven = !isEven;
        }

        return sum % 10 == 0;
    }

    /**
     * Masks a card number for logging.
     *
     * @param cardNumber the card number
     * @return masked card number
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    /**
     * Simulates payment gateway processing.
     *
     * @param amount the amount
     * @param cardNumber the card number
     * @throws Exception if payment fails
     */
    private void simulatePaymentGateway(BigDecimal amount, String cardNumber) throws Exception {
        // Simulate network delay
        Thread.sleep(100);

        // Simulate occasional failures (10% failure rate)
        if (Math.random() < 0.1) {
            throw new Exception("Payment gateway timeout");
        }

        LOGGER.debug("Payment gateway processed: {} with card ending in {}", 
                amount, cardNumber.substring(cardNumber.length() - 4));
    }

    /**
     * Calculates tax on an amount.
     *
     * @param amount the amount
     * @param taxRate the tax rate (e.g., 0.1 for 10%)
     * @return the tax amount
     */
    public BigDecimal calculateTax(BigDecimal amount, BigDecimal taxRate) {
        if (amount == null || taxRate == null) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(taxRate);
    }

    /**
     * Calculates total with tax.
     *
     * @param amount the amount
     * @param taxRate the tax rate
     * @return the total with tax
     */
    public BigDecimal calculateTotal(BigDecimal amount, BigDecimal taxRate) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal tax = calculateTax(amount, taxRate);
        return amount.add(tax);
    }
}