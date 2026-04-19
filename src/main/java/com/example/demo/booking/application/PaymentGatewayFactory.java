package com.example.demo.booking.application;

import com.example.demo.booking.domain.PaymentGateway;
import com.example.demo.booking.domain.PaymentType;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Factory that returns the correct PaymentGateway implementation based on PaymentType.
 * Uses Spring's named bean injection to map each type to its adapter.
 */
@Component
public class PaymentGatewayFactory {

    private final Map<PaymentType, PaymentGateway> gatewayMap;

    public PaymentGatewayFactory(PaymentGateway cardPaymentGateway,
                                  PaymentGateway upiPaymentGateway) {
        this.gatewayMap = Map.of(
                PaymentType.CARD, cardPaymentGateway,
                PaymentType.UPI, upiPaymentGateway
        );
    }

    /**
     * Get the payment gateway for the given payment type.
     *
     * @param paymentType CARD or UPI
     * @return the corresponding PaymentGateway implementation
     * @throws IllegalArgumentException if the payment type is not supported
     */
    public PaymentGateway getPaymentGateway(PaymentType paymentType) {
        PaymentGateway gateway = gatewayMap.get(paymentType);
        if (gateway == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + paymentType);
        }
        return gateway;
    }
}

