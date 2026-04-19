package com.example.demo.booking.application.dto;

import com.example.demo.booking.domain.Booking;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingDto(
        Long id,
        Long showId,
        Long movieId,
        Long customerId,
        int numberOfSeats,
        List<Long> seatIds,
        BigDecimal pricePerSeat,
        BigDecimal discountAmount,
        BigDecimal totalPrice,
        BookingStatus status,
        LocalDateTime bookedAt,
        PaymentType paymentType,
        String transactionId
) {
    public static BookingDto from(Booking booking) {
        return new BookingDto(
                booking.getId(),
                booking.getShowId(),
                booking.getMovieId(),
                booking.getCustomerId(),
                booking.getNumberOfSeats(),
                booking.getSeatIds(),
                booking.getPricePerSeat(),
                booking.getDiscountAmount(),
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getBookedAt(),
                booking.getPaymentType(),
                booking.getTransactionId()
        );
    }
}
