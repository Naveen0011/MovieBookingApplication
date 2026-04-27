package com.example.demo.booking.infrastructure.persistence;

import com.example.demo.booking.domain.Booking;
import com.example.demo.booking.domain.BookingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class BookingRepositoryImpl implements BookingRepository {

    private final BookingJpaRepository jpaRepository;

    BookingRepositoryImpl(final BookingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Booking save(final Booking booking) {
        return toDomain(jpaRepository.save(toEntity(booking)));
    }

    @Override
    public Optional<Booking> findById(final Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Booking> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Booking> findByCustomerId(final Long customerId) {
        return jpaRepository.findByCustomerId(customerId).stream().map(this::toDomain).toList();
    }

    private BookingJpaEntity toEntity(final Booking b) {
        return new BookingJpaEntity(b.getId(), b.getShowId(), b.getMovieId(), b.getCustomerId(),
                b.getNumberOfSeats(), b.getSeatIds(), b.getPricePerSeat(), b.getDiscountAmount(),
                b.getTotalPrice(), b.getStatus(), b.getBookedAt(),
                b.getPaymentType(), b.getTransactionId());
    }

    private Booking toDomain(final BookingJpaEntity e) {
        return Booking.builder()
                .id(e.getId())
                .showId(e.getShowId())
                .movieId(e.getMovieId())
                .customerId(e.getCustomerId())
                .numberOfSeats(e.getNumberOfSeats())
                .seatIds(e.getSeatIds())
                .pricePerSeat(e.getPricePerSeat())
                .discountAmount(e.getDiscountAmount())
                .totalPrice(e.getTotalPrice())
                .status(e.getStatus())
                .bookedAt(e.getBookedAt())
                .paymentType(e.getPaymentType())
                .transactionId(e.getTransactionId())
                .build();
    }
}
