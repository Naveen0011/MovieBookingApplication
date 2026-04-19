package com.example.demo.show.infrastructure.persistence;

import com.example.demo.show.domain.ShowTime;
import com.example.demo.theatre.infrastructure.persistence.TheatreJpaEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "shows")
public class ShowJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "theatre_id", nullable = false, insertable = false, updatable = false)
    private Long theatreId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", nullable = false)
    private TheatreJpaEntity theatre;

    @Column(name = "movie_id", nullable = false)
    private Long movieId;
    @Column(name = "show_date", nullable = false)
    private LocalDate showDate;
    @Enumerated(EnumType.STRING)
    @Column(name = "show_time", nullable = false)
    private ShowTime showTime;
    @Column(name = "total_seats", nullable = false)
    private int totalSeats;
    @Column(name = "booked_seats", nullable = false)
    private int bookedSeats;
    @Column(name = "price_per_seat", nullable = false)
    private BigDecimal pricePerSeat;
    @Column(nullable = false)
    private boolean active;

    public ShowJpaEntity() {
    }

    public ShowJpaEntity(Long id, Long theatreId, Long movieId, LocalDate showDate, ShowTime showTime,
                         int totalSeats, int bookedSeats, BigDecimal pricePerSeat, boolean active) {
        this.id = id;
        this.theatreId = theatreId;
        this.movieId = movieId;
        this.showDate = showDate;
        this.showTime = showTime;
        this.totalSeats = totalSeats;
        this.bookedSeats = bookedSeats;
        this.pricePerSeat = pricePerSeat;
        this.active = active;
        if (theatreId != null) {
            this.theatre = new TheatreJpaEntity();
            this.theatre.setId(theatreId);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(Long v) {
        this.theatreId = v;
    }

    public TheatreJpaEntity getTheatre() {
        return theatre;
    }

    public void setTheatre(TheatreJpaEntity v) {
        this.theatre = v;
        if (v != null) this.theatreId = v.getId();
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long v) {
        this.movieId = v;
    }

    public LocalDate getShowDate() {
        return showDate;
    }

    public void setShowDate(LocalDate v) {
        this.showDate = v;
    }

    public ShowTime getShowTime() {
        return showTime;
    }

    public void setShowTime(ShowTime v) {
        this.showTime = v;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int v) {
        this.totalSeats = v;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(int v) {
        this.bookedSeats = v;
    }

    public BigDecimal getPricePerSeat() {
        return pricePerSeat;
    }

    public void setPricePerSeat(BigDecimal v) {
        this.pricePerSeat = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        this.active = v;
    }
}
