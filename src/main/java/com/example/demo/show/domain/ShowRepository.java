package com.example.demo.show.domain;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShowRepository {
    Show save(Show show);
    Optional<Show> findById(Long id);
    List<Show> findAll();
    List<Show> findByMovieIdAndShowDate(Long movieId, LocalDate date);
    List<Show> findByTheatreIdAndShowDate(Long theatreId, LocalDate date);
    List<Show> findByMovieIdAndTheatreIdAndShowDate(Long movieId, Long theatreId, LocalDate date);
    void deleteById(Long id);
}

