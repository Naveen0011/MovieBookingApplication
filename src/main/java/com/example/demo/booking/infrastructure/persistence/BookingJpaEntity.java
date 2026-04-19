package com.example.demo.booking.infrastructure.persistence;

import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class BookingJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "show_id", nullable = false)
    private Long showId;

    @Column(name = "movie_id")
    private Long movieId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "number_of_seats", nullable = false)
    private int numberOfSeats;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "booking_seats", joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "seat_id")
    private List<Long> seatIds = new ArrayList<>();

    @Column(name = "price_per_seat")
    private BigDecimal pricePerSeat;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(name = "booked_at", nullable = false)
    private LocalDateTime bookedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type")
    private PaymentType paymentType;

    @Column(name = "transaction_id")
    private String transactionId;

    public BookingJpaEntity() {}

    public BookingJpaEntity(Long id, Long showId, Long movieId, Long customerId, int numberOfSeats,
                            List<Long> seatIds, BigDecimal pricePerSeat, BigDecimal discountAmount,
                            BigDecimal totalPrice, BookingStatus status, LocalDateTime bookedAt,
                            PaymentType paymentType, String transactionId) {
        this.id = id; this.showId = showId; this.movieId = movieId; this.customerId = customerId;
        this.numberOfSeats = numberOfSeats; this.seatIds = seatIds != null ? seatIds : new ArrayList<>();
        this.pricePerSeat = pricePerSeat; this.discountAmount = discountAmount;
        this.totalPrice = totalPrice; this.status = status; this.bookedAt = bookedAt;
        this.paymentType = paymentType; this.transactionId = transactionId;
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
