package com.example.demo.show.application.dto;

import com.example.demo.show.domain.ShowSeat;
import com.example.demo.show.domain.ShowSeatStatus;

public record ShowSeatDto(Long id, Long showId, Long seatId, ShowSeatStatus status, Long bookingId) {
    public static ShowSeatDto from(ShowSeat s) {
        return new ShowSeatDto(s.getId(), s.getShowId(), s.getSeatId(), s.getStatus(), s.getBookingId());
    }
}

