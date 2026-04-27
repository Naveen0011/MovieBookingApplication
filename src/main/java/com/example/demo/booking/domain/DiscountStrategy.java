package com.example.demo.booking.domain;

import java.math.BigDecimal;

/**
 * Strategy Pattern — each discount rule is a separate strategy.
 * Multiple strategies can be evaluated; the highest discount wins.
 */
public interface DiscountStrategy {

    /**
     * Calculate the discount rate (0.00 to 1.00) for this strategy.
     * Return BigDecimal.ZERO if the strategy does not apply.
     */
    BigDecimal calculateDiscountRate(DiscountContext context);

    /**
     * Context passed to discount strategies — keeps domain free of cross-module dependencies.
     */
    record DiscountContext(
            boolean isAfternoonShow,
            Long customerId,
            int numberOfSeats
    ) {}
}
