package com.example.demo.theatre.application.dto;

import com.example.demo.theatre.domain.Seat;
import com.example.demo.theatre.domain.SeatType;

public record SeatDto(Long id, Long theatreId, String rowLabel, int seatNumber, SeatType seatType, String label, boolean active) {
    public static SeatDto from(Seat s) {
        return new SeatDto(s.getId(), s.getTheatreId(), s.getRowLabel(), s.getSeatNumber(), s.getSeatType(), s.getLabel(), s.isActive());
    }
}
