package com.example.demo.movie.application;

import com.example.demo.movie.application.dto.CreateMovieRequest;
import com.example.demo.movie.application.dto.MovieDto;
import com.example.demo.movie.domain.Movie;
import com.example.demo.movie.domain.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Application service — orchestrates domain logic and coordinates use cases.
 */
@Service
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public MovieDto createMovie(CreateMovieRequest request) {
        Movie movie = new Movie(null, request.title(), request.genre(), request.language(),
                request.description(), request.ticketPrice(), request.availableSeats());
        return MovieDto.from(movieRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public List<MovieDto> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(MovieDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MovieDto getMovieById(Long id) {
        return movieRepository.findById(id)
                .map(MovieDto::from)
                .orElseThrow(() -> new NoSuchElementException("Movie not found with id: " + id));
    }

    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }
}

