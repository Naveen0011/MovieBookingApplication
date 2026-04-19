package com.example.demo.common;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Shared test data builders for domain objects.
 * Each module can extend this to add module-specific test data.
 */
public class TestDataBuilder {

    public static class BookingTestDataBuilder {
        private Long id = 1L;
        private Long showId = 1L;
        private Long movieId = 1L;
        private Long customerId = 1L;
        private int numberOfSeats = 2;
        private BigDecimal pricePerSeat = new BigDecimal("300.00");
        private BigDecimal discountAmount = BigDecimal.ZERO;
        private BigDecimal totalPrice = new BigDecimal("600.00");

        public BookingTestDataBuilder withShowId(final Long showId) {
            this.showId = showId;
            return this;
        }

        public BookingTestDataBuilder withCustomerId(final Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public BookingTestDataBuilder withNumberOfSeats(final int numberOfSeats) {
            this.numberOfSeats = numberOfSeats;
            return this;
        }

        public BookingTestDataBuilder withPricePerSeat(final BigDecimal price) {
            this.pricePerSeat = price;
            return this;
        }

        public Map<String, Object> build() {
            return Map.of(
                    "showId", showId,
                    "customerId", customerId,
                    "numberOfSeats", numberOfSeats,
                    "pricePerSeat", pricePerSeat,
                    "totalPrice", totalPrice
            );
        }
    }

    public static class ShowTestDataBuilder {
        private Long id = 1L;
        private Long theatreId = 1L;
        private Long movieId = 1L;
        private LocalDate showDate = LocalDate.now().plusDays(5);
        private String showTime = "EVENING";
        private int totalSeats = 150;
        private int bookedSeats = 0;
        private BigDecimal pricePerSeat = new BigDecimal("300.00");

        public ShowTestDataBuilder withTheatreId(final Long theatreId) {
            this.theatreId = theatreId;
            return this;
        }

        public ShowTestDataBuilder withMovieId(final Long movieId) {
            this.movieId = movieId;
            return this;
        }

        public ShowTestDataBuilder withShowDate(final LocalDate date) {
            this.showDate = date;
            return this;
        }

        public Map<String, Object> build() {
            return Map.of(
                    "theatreId", theatreId,
                    "movieId", movieId,
                    "showDate", showDate,
                    "showTime", showTime,
                    "totalSeats", totalSeats,
                    "pricePerSeat", pricePerSeat
            );
        }
    }

    public static class TheatreTestDataBuilder {
        private Long id = 1L;
        private String name = "PVR Mumbai";
        private String city = "Mumbai";
        private int totalCapacity = 500;
        private String contactEmail = "pvr@example.com";

        public TheatreTestDataBuilder withName(final String name) {
            this.name = name;
            return this;
        }

        public TheatreTestDataBuilder withCity(final String city) {
            this.city = city;
            return this;
        }

        public Map<String, Object> build() {
            String address = "123 Main St";
            return Map.of(
                    "name", name,
                    "city", city,
                    "address", address,
                    "totalCapacity", totalCapacity,
                    "contactEmail", contactEmail
            );
        }
    }

    public static BookingTestDataBuilder bookingTestData() {
        return new BookingTestDataBuilder();
    }

    public static ShowTestDataBuilder showTestData() {
        return new ShowTestDataBuilder();
    }

    public static TheatreTestDataBuilder theatreTestData() {
        return new TheatreTestDataBuilder();
    }
}
