package com.example.demo.movie.domain;

import java.math.BigDecimal;

/**
 * Domain entity — pure Java, no framework dependencies.
 */
public class Movie {

    private Long id;
    private String title;
    private String genre;
    private String language;
    private String description;
    private BigDecimal ticketPrice;
    private int availableSeats;

    public Movie() {}

    public Movie(Long id, String title, String genre, String language, String description,
                 BigDecimal ticketPrice, int availableSeats) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.language = language;
        this.description = description;
        this.ticketPrice = ticketPrice;
        this.availableSeats = availableSeats;
    }

    public boolean hasAvailableSeats() {
        return availableSeats > 0;
    }

    public void reserveSeats(int count) {
        if (count > availableSeats) {
            throw new IllegalStateException("Not enough seats available for movie: " + title);
        }
        this.availableSeats -= count;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(BigDecimal ticketPrice) { this.ticketPrice = ticketPrice; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
}

