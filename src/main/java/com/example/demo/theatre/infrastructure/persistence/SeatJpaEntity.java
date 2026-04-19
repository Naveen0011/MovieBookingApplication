package com.example.demo.theatre.infrastructure.persistence;

import com.example.demo.theatre.domain.SeatType;
import jakarta.persistence.*;

@Entity
@Table(name = "seats", uniqueConstraints = @UniqueConstraint(columnNames = {"theatre_id", "row_label", "seat_number"}))
public class SeatJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(name = "theatre_id", nullable = false, insertable = false, updatable = false)
    private Long theatreId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", nullable = false)
    private TheatreJpaEntity theatre;

    @Column(name = "row_label", nullable = false) private String rowLabel;
    @Column(name = "seat_number", nullable = false) private int seatNumber;
    @Enumerated(EnumType.STRING) @Column(name = "seat_type", nullable = false) private SeatType seatType;
    @Column(nullable = false) private boolean active;

    public SeatJpaEntity() {}
    public SeatJpaEntity(Long id, Long theatreId, String rowLabel, int seatNumber, SeatType seatType, boolean active) {
        this.id = id; this.theatreId = theatreId; this.rowLabel = rowLabel;
        this.seatNumber = seatNumber; this.seatType = seatType; this.active = active;
        // Create a reference proxy for the relationship
        if (theatreId != null) {
            this.theatre = new TheatreJpaEntity();
            this.theatre.setId(theatreId);
        }
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getTheatreId() { return theatreId; } public void setTheatreId(Long v) { this.theatreId = v; }
    public TheatreJpaEntity getTheatre() { return theatre; } public void setTheatre(TheatreJpaEntity v) { this.theatre = v; if (v != null) this.theatreId = v.getId(); }
    public String getRowLabel() { return rowLabel; } public void setRowLabel(String v) { this.rowLabel = v; }
    public int getSeatNumber() { return seatNumber; } public void setSeatNumber(int v) { this.seatNumber = v; }
    public SeatType getSeatType() { return seatType; } public void setSeatType(SeatType v) { this.seatType = v; }
    public boolean isActive() { return active; } public void setActive(boolean v) { this.active = v; }
}
