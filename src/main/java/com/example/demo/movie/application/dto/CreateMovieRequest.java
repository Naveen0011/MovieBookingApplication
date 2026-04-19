package com.example.demo.movie.application.dto;

import java.math.BigDecimal;

public record CreateMovieRequest(
        String title,
        String genre,
        String language,
        String description,
        BigDecimal ticketPrice,
        int availableSeats
) {}
