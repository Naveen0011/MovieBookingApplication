package com.example.demo.show.domain;

/**
 * Tracks the booking status of a specific seat for a specific show.
 * Each row = one seat in one show. Pessimistic locking prevents double-booking.
 */
public class ShowSeat {
    private Long id;
    private Long showId;
    private Long seatId;
    private ShowSeatStatus status; // AVAILABLE or BOOKED
    private Long bookingId;        // null if AVAILABLE

    public ShowSeat() {}

    public ShowSeat(Long id, Long showId, Long seatId, ShowSeatStatus status, Long bookingId) {
        this.id = id; this.showId = showId; this.seatId = seatId;
        this.status = status; this.bookingId = bookingId;
    }

    public void book(Long bookingId) {
        if (this.status == ShowSeatStatus.BOOKED) {
            throw new IllegalStateException("Seat " + seatId + " is already booked for show " + showId);
        }
        this.status = ShowSeatStatus.BOOKED;
        this.bookingId = bookingId;
    }

    public void release() {
        this.status = ShowSeatStatus.AVAILABLE;
        this.bookingId = null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getShowId() { return showId; }
    public void setShowId(Long showId) { this.showId = showId; }
    public Long getSeatId() { return seatId; }
    public void setSeatId(Long seatId) { this.seatId = seatId; }
    public ShowSeatStatus getStatus() { return status; }
    public void setStatus(ShowSeatStatus status) { this.status = status; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
}

