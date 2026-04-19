package com.example.demo.movie.infrastructure.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * JPA persistence entity — infrastructure detail, isolated from the domain.
 */
@Entity
@Table(name = "movies")
public class MovieJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String genre;

    private String language;

    @Column(length = 1000)
    private String description;

    @Column(name = "ticket_price", nullable = false)
    private BigDecimal ticketPrice;

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    public MovieJpaEntity() {}

    public MovieJpaEntity(Long id, String title, String genre, String language, String description,
                          BigDecimal ticketPrice, int availableSeats) {
        this.id = id; this.title = title; this.genre = genre; this.language = language;
        this.description = description; this.ticketPrice = ticketPrice; this.availableSeats = availableSeats;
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
