package com.example.demo.show.infrastructure.persistence;

import com.example.demo.show.domain.ShowSeatStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "show_seats", uniqueConstraints = @UniqueConstraint(columnNames = {"show_id", "seat_id"}))
public class ShowSeatJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "show_id", nullable = false) private Long showId;
    @Column(name = "seat_id", nullable = false) private Long seatId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ShowSeatStatus status;
    @Column(name = "booking_id") private Long bookingId;

    public ShowSeatJpaEntity() {}
    public ShowSeatJpaEntity(Long id, Long showId, Long seatId, ShowSeatStatus status, Long bookingId) {
        this.id = id; this.showId = showId; this.seatId = seatId;
        this.status = status; this.bookingId = bookingId;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getShowId() { return showId; } public void setShowId(Long v) { this.showId = v; }
    public Long getSeatId() { return seatId; } public void setSeatId(Long v) { this.seatId = v; }
    public ShowSeatStatus getStatus() { return status; } public void setStatus(ShowSeatStatus v) { this.status = v; }
    public Long getBookingId() { return bookingId; } public void setBookingId(Long v) { this.bookingId = v; }
}

