package com.example.demo.booking.infrastructure.payment;

import com.example.demo.booking.domain.PaymentGateway;
import com.example.demo.booking.domain.PaymentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * UPI payment gateway adapter.
 * In production, this would integrate with a UPI provider (PhonePe, GPay, etc.).
 */
@Component("upiPaymentGateway")
public class UpiPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(UpiPaymentGateway.class);

    @Override
    public PaymentResult processPayment(Long bookingId, BigDecimal amount) {
        log.info("Processing UPI payment of ₹{} for booking {}", amount, bookingId);

        // Simulate UPI payment processing
        String transactionId = "UPI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("UPI payment successful — txnId: {}", transactionId);
        return PaymentResult.successful(transactionId);
    }
}

