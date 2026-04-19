package com.example.demo.movie.domain;

import java.util.List;
import java.util.Optional;

/**
 * Port (outbound) — defines persistence contract for the Movie domain.
 * The infrastructure layer implements this interface.
 */
public interface MovieRepository {
    Movie save(Movie movie);
    Optional<Movie> findById(Long id);
    List<Movie> findAll();
    void deleteById(Long id);
}

