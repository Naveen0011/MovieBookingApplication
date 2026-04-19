package com.example.demo.booking.infrastructure.payment;

import com.example.demo.booking.domain.PaymentGateway;
import com.example.demo.booking.domain.PaymentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Card payment gateway adapter.
 * In production, this would integrate with Stripe, Razorpay, etc.
 */
@Component("cardPaymentGateway")
public class CardPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(CardPaymentGateway.class);

    @Override
    public PaymentResult processPayment(Long bookingId, BigDecimal amount) {
        log.info("Processing CARD payment of ₹{} for booking {}", amount, bookingId);

        // Simulate card payment processing
        String transactionId = "CARD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("CARD payment successful — txnId: {}", transactionId);
        return PaymentResult.successful(transactionId);
    }
}

