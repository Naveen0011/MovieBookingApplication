package com.example.demo.movie.application.dto;

import com.example.demo.movie.domain.Movie;

import java.math.BigDecimal;

public record MovieDto(
        Long id,
        String title,
        String genre,
        String language,
        String description,
        BigDecimal ticketPrice,
        int availableSeats
) {
    public static MovieDto from(Movie movie) {
        return new MovieDto(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getLanguage(),
                movie.getDescription(),
                movie.getTicketPrice(),
                movie.getAvailableSeats()
        );
    }
}
