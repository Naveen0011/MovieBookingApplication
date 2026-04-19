package com.example.demo.booking.domain;

import java.math.BigDecimal;

/**
 * Domain port for payment processing.
 * Implementations (CARD, UPI) live in the infrastructure layer.
 */
public interface PaymentGateway {

    /**
     * Process a payment for a booking.
     *
     * @param bookingId the booking being paid for
     * @param amount    the total amount to charge
     * @return result indicating success/failure with transaction ID
     */
    PaymentResult processPayment(Long bookingId, BigDecimal amount);
}

