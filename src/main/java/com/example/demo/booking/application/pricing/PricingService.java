package com.example.demo.booking.application.pricing;

import com.example.demo.booking.domain.DiscountStrategy;
import com.example.demo.booking.domain.DiscountStrategy.DiscountContext;
import com.example.demo.show.domain.Show;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Evaluates all registered {@link DiscountStrategy} beans and picks the highest discount.
 * New discount rules can be added simply by creating a new @Component implementing DiscountStrategy.
 */
@Service
public class PricingService {

    private final List<DiscountStrategy> discountStrategies;

    public PricingService(final List<DiscountStrategy> discountStrategies) {
        this.discountStrategies = discountStrategies;
    }

    public PricingResult calculatePrice(final Show show, final Long customerId, final int numberOfSeats) {
        final BigDecimal baseTotal = show.getPricePerSeat().multiply(BigDecimal.valueOf(numberOfSeats));

        // Build context from Show — strategies never see Show directly
        final DiscountContext context = new DiscountContext(
                show.getShowTime().isAfternoon(), customerId, numberOfSeats);

        // Evaluate all strategies — highest discount wins
        BigDecimal bestDiscountRate = BigDecimal.ZERO;
        for (final DiscountStrategy strategy : discountStrategies) {
            final BigDecimal rate = strategy.calculateDiscountRate(context);
            if (rate.compareTo(bestDiscountRate) > 0) {
                bestDiscountRate = rate;
            }
        }

        final BigDecimal discountAmount = baseTotal.multiply(bestDiscountRate).setScale(2, RoundingMode.HALF_UP);
        final BigDecimal finalPrice = baseTotal.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
        return new PricingResult(discountAmount, finalPrice);
    }

    /**
     * Result of price calculation.
     */
    public record PricingResult(BigDecimal discountAmount, BigDecimal finalPrice) {}
}
