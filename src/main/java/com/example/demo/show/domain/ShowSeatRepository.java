package com.example.demo.show.domain;

import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository {
    ShowSeat save(ShowSeat showSeat);
    List<ShowSeat> saveAll(List<ShowSeat> showSeats);
    Optional<ShowSeat> findById(Long id);
    List<ShowSeat> findByShowId(Long showId);

    /**
     * Find show seats by showId and seatIds WITH pessimistic lock (SELECT FOR UPDATE)
     * to prevent concurrent double-booking.
     */
    List<ShowSeat> findByShowIdAndSeatIdInForUpdate(Long showId, List<Long> seatIds);

    List<ShowSeat> findByBookingId(Long bookingId);
    long countByShowIdAndStatus(Long showId, ShowSeatStatus status);
}

