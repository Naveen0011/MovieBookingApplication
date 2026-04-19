package com.example.demo.movie.infrastructure.persistence;

import com.example.demo.movie.domain.Movie;
import com.example.demo.movie.domain.MovieRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter — implements domain port using JPA.
 */
@Repository
class MovieRepositoryImpl implements MovieRepository {

    private final MovieJpaRepository jpaRepository;

    MovieRepositoryImpl(MovieJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Movie save(Movie movie) {
        MovieJpaEntity entity = toEntity(movie);
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Movie> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private MovieJpaEntity toEntity(Movie movie) {
        return new MovieJpaEntity(movie.getId(), movie.getTitle(), movie.getGenre(),
                movie.getLanguage(), movie.getDescription(), movie.getTicketPrice(), movie.getAvailableSeats());
    }

    private Movie toDomain(MovieJpaEntity entity) {
        return new Movie(entity.getId(), entity.getTitle(), entity.getGenre(),
                entity.getLanguage(), entity.getDescription(), entity.getTicketPrice(), entity.getAvailableSeats());
    }
}

