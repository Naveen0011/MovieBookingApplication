package com.example.demo.booking.domain;

/**
 * Result of a payment gateway call.
 */
public record PaymentResult(boolean success, String transactionId, String message) {

    public static PaymentResult successful(String transactionId) {
        return new PaymentResult(true, transactionId, "Payment successful");
    }

    public static PaymentResult failed(String message) {
        return new PaymentResult(false, null, message);
    }
}

