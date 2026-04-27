package com.example.demo.booking.application.pricing;

import com.example.demo.booking.domain.BookingRepository;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.DiscountStrategy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Strategy: Customer's 3rd confirmed booking gets 50% discount.
 */
@Component
@Order(2)
public class ThirdBookingDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal THIRD_TICKET_DISCOUNT = new BigDecimal("0.50");

    private final BookingRepository bookingRepository;

    public ThirdBookingDiscountStrategy(final BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public BigDecimal calculateDiscountRate(final DiscountContext context) {
        final long confirmedBookings = bookingRepository.findByCustomerId(context.customerId()).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .count();
        return confirmedBookings == 2 ? THIRD_TICKET_DISCOUNT : BigDecimal.ZERO;
    }
}
