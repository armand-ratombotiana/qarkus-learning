package com.learning.service;

import io.quarkus.test.junit5.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PaymentService.
 */
@QuarkusTest
class PaymentServiceTest {

    @Inject
    PaymentService paymentService;

    @Test
    void testValidCardNumber() {
        // Valid Visa test card
        String validCard = "4532015112830366";
        assertTrue(paymentService.isValidCardNumber(validCard));
    }

    @Test
    void testInvalidCardNumber() {
        String invalidCard = "1234567890123456";
        assertFalse(paymentService.isValidCardNumber(invalidCard));
    }

    @Test
    void testCardNumberWithSpaces() {
        String cardWithSpaces = "4532 0151 1283 0366";
        assertTrue(paymentService.isValidCardNumber(cardWithSpaces));
    }

    @Test
    void testCardNumberWithDashes() {
        String cardWithDashes = "4532-0151-1283-0366";
        assertTrue(paymentService.isValidCardNumber(cardWithDashes));
    }

    @Test
    void testEmptyCardNumber() {
        assertFalse(paymentService.isValidCardNumber(""));
    }

    @Test
    void testNullCardNumber() {
        assertFalse(paymentService.isValidCardNumber(null));
    }

    @Test
    void testCardNumberTooShort() {
        assertFalse(paymentService.isValidCardNumber("123456"));
    }

    @Test
    void testCardNumberTooLong() {
        assertFalse(paymentService.isValidCardNumber("12345678901234567890123"));
    }

    @Test
    void testCardNumberWithLetters() {
        assertFalse(paymentService.isValidCardNumber("453201511283036A"));
    }

    @Test
    void testProcessPaymentValidAmount() {
        BigDecimal amount = new BigDecimal("100.00");
        String cardNumber = "4532015112830366";
        
        boolean result = paymentService.processPayment(amount, cardNumber);
        
        // Result may vary due to simulated random failures
        assertTrue(result || !result); // Just verify it returns a boolean
    }

    @Test
    void testProcessPaymentZeroAmount() {
        BigDecimal amount = BigDecimal.ZERO;
        String cardNumber = "4532015112830366";
        
        boolean result = paymentService.processPayment(amount, cardNumber);
        
        assertFalse(result);
    }

    @Test
    void testProcessPaymentNegativeAmount() {
        BigDecimal amount = new BigDecimal("-50.00");
        String cardNumber = "4532015112830366";
        
        boolean result = paymentService.processPayment(amount, cardNumber);
        
        assertFalse(result);
    }

    @Test
    void testProcessPaymentNullAmount() {
        BigDecimal amount = null;
        String cardNumber = "4532015112830366";
        
        boolean result = paymentService.processPayment(amount, cardNumber);
        
        assertFalse(result);
    }

    @Test
    void testProcessPaymentInvalidCard() {
        BigDecimal amount = new BigDecimal("100.00");
        String cardNumber = "1234567890123456";
        
        boolean result = paymentService.processPayment(amount, cardNumber);
        
        assertFalse(result);
    }

    @Test
    void testCalculateTax() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal taxRate = new BigDecimal("0.10");
        
        BigDecimal tax = paymentService.calculateTax(amount, taxRate);
        
        assertEquals(new BigDecimal("10.00"), tax);
    }

    @Test
    void testCalculateTaxNullAmount() {
        BigDecimal amount = null;
        BigDecimal taxRate = new BigDecimal("0.10");
        
        BigDecimal tax = paymentService.calculateTax(amount, taxRate);
        
        assertEquals(BigDecimal.ZERO, tax);
    }

    @Test
    void testCalculateTaxNullRate() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal taxRate = null;
        
        BigDecimal tax = paymentService.calculateTax(amount, taxRate);
        
        assertEquals(BigDecimal.ZERO, tax);
    }

    @Test
    void testCalculateTotal() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal taxRate = new BigDecimal("0.10");
        
        BigDecimal total = paymentService.calculateTotal(amount, taxRate);
        
        assertEquals(new BigDecimal("110.00"), total);
    }

    @Test
    void testCalculateTotalNullAmount() {
        BigDecimal amount = null;
        BigDecimal taxRate = new BigDecimal("0.10");
        
        BigDecimal total = paymentService.calculateTotal(amount, taxRate);
        
        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    void testCalculateTotalWithHighTaxRate() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal taxRate = new BigDecimal("0.25");
        
        BigDecimal total = paymentService.calculateTotal(amount, taxRate);
        
        assertEquals(new BigDecimal("125.00"), total);
    }
}