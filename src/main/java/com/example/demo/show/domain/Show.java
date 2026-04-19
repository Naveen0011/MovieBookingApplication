package com.example.demo.show.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Domain entity for a Show — a specific screening of a Movie at a Theatre on a date/time.
 */
public class Show {
    private Long id;
    private Long theatreId;
    private Long movieId;
    private LocalDate showDate;
    private ShowTime showTime;
    private int totalSeats;
    private int bookedSeats;
    private BigDecimal pricePerSeat;
    private boolean active;

    public Show() {}

    public Show(Long id, Long theatreId, Long movieId, LocalDate showDate, ShowTime showTime,
                int totalSeats, int bookedSeats, BigDecimal pricePerSeat, boolean active) {
        this.id = id; this.theatreId = theatreId; this.movieId = movieId;
        this.showDate = showDate; this.showTime = showTime; this.totalSeats = totalSeats;
        this.bookedSeats = bookedSeats; this.pricePerSeat = pricePerSeat; this.active = active;
    }

    public int getAvailableSeats() { return totalSeats - bookedSeats; }

    public boolean hasSeatsAvailable(int count) { return getAvailableSeats() >= count; }

    public void reserveSeats(int count) {
        if (!hasSeatsAvailable(count)) throw new IllegalStateException("Not enough seats available");
        this.bookedSeats += count;
    }

    public void releaseSeats(int count) { this.bookedSeats = Math.max(0, this.bookedSeats - count); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTheatreId() { return theatreId; }
    public void setTheatreId(Long theatreId) { this.theatreId = theatreId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public LocalDate getShowDate() { return showDate; }
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }
    public ShowTime getShowTime() { return showTime; }
    public void setShowTime(ShowTime showTime) { this.showTime = showTime; }
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public int getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(int bookedSeats) { this.bookedSeats = bookedSeats; }
    public BigDecimal getPricePerSeat() { return pricePerSeat; }
    public void setPricePerSeat(BigDecimal pricePerSeat) { this.pricePerSeat = pricePerSeat; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

