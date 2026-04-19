package com.example.demo.booking.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain entity for a Booking.
 * References movie and customer by ID only — no cross-module entity coupling.
 */
public class Booking {

    private Long id;
    private Long showId;        // References the specific show (replaces movieId)
    private Long movieId;       // Kept for reference
    private Long customerId;
    private int numberOfSeats;
    private List<Long> seatIds;    // the specific seats booked
    private BigDecimal pricePerSeat;
    private BigDecimal discountAmount;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private LocalDateTime bookedAt;
    private PaymentType paymentType;
    private String transactionId;

    public Booking() {}

    public Booking(Long id, Long showId, Long movieId, Long customerId, int numberOfSeats,
                   List<Long> seatIds, BigDecimal pricePerSeat, BigDecimal discountAmount,
                   BigDecimal totalPrice, BookingStatus status, LocalDateTime bookedAt) {
        this.id = id; this.showId = showId; this.movieId = movieId; this.customerId = customerId;
        this.numberOfSeats = numberOfSeats; this.seatIds = seatIds; this.pricePerSeat = pricePerSeat;
        this.discountAmount = discountAmount; this.totalPrice = totalPrice;
        this.status = status; this.bookedAt = bookedAt;
    }

    public Booking(Long id, Long showId, Long movieId, Long customerId, int numberOfSeats,
                   List<Long> seatIds, BigDecimal pricePerSeat, BigDecimal discountAmount,
                   BigDecimal totalPrice, BookingStatus status, LocalDateTime bookedAt,
                   PaymentType paymentType, String transactionId) {
        this(id, showId, movieId, customerId, numberOfSeats, seatIds, pricePerSeat,
                discountAmount, totalPrice, status, bookedAt);
        this.paymentType = paymentType;
        this.transactionId = transactionId;
    }

    public void cancel() {
        if (this.status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled.");
        }
        this.status = BookingStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public int getNumberOfSeats() { return numberOfSeats; }
    public void setNumberOfSeats(int numberOfSeats) { this.numberOfSeats = numberOfSeats; }
    public List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
    public BigDecimal getPricePerSeat() { return pricePerSeat; }
    public void setPricePerSeat(BigDecimal pricePerSeat) { this.pricePerSeat = pricePerSeat; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; }

    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) { this.paymentType = paymentType; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
}

