package com.example.demo.theatre.domain;

import java.util.List;
import java.util.Optional;

public interface SeatRepository {
    Seat save(Seat seat);
    List<Seat> saveAll(List<Seat> seats);
    Optional<Seat> findById(Long id);
    List<Seat> findByTheatreId(Long theatreId);
    List<Seat> findByIdIn(List<Long> ids);
    void deleteById(Long id);
}
