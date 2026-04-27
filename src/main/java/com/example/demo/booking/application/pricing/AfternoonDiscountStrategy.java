package com.example.demo.booking.application.pricing;

import com.example.demo.booking.domain.DiscountStrategy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Strategy: AFTERNOON shows get 20% discount.
 */
@Component
@Order(1)
public class AfternoonDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal AFTERNOON_DISCOUNT = new BigDecimal("0.20");

    @Override
    public BigDecimal calculateDiscountRate(final DiscountContext context) {
        return context.isAfternoonShow() ? AFTERNOON_DISCOUNT : BigDecimal.ZERO;
    }
}
