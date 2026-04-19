package com.example.demo.theatre.domain;

/**
 * Domain entity representing a physical seat in a Theatre.
 */
public class Seat {
    private Long id;
    private Long theatreId;
    private String rowLabel;   // e.g., "A", "B", "C"
    private int seatNumber;    // e.g., 1, 2, 3
    private SeatType seatType; // REGULAR, PREMIUM, VIP
    private boolean active;

    public Seat() {}

    public Seat(Long id, Long theatreId, String rowLabel, int seatNumber, SeatType seatType, boolean active) {
        this.id = id; this.theatreId = theatreId; this.rowLabel = rowLabel;
        this.seatNumber = seatNumber; this.seatType = seatType; this.active = active;
    }

    /** Display label like "A-5" */
    public String getLabel() { return rowLabel + "-" + seatNumber; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTheatreId() { return theatreId; }
    public void setTheatreId(Long theatreId) { this.theatreId = theatreId; }
    public String getRowLabel() { return rowLabel; }
    public void setRowLabel(String rowLabel) { this.rowLabel = rowLabel; }
    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
    public SeatType getSeatType() { return seatType; }
    public void setSeatType(SeatType seatType) { this.seatType = seatType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
