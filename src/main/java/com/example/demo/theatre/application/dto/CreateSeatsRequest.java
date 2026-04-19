package com.example.demo.theatre.application.dto;

import com.example.demo.theatre.domain.SeatType;
import java.util.List;

/**
 * Request to bulk-create seats for a theatre.
 * Creates seats for the given rows (e.g., ["A","B","C"]) with seatsPerRow count.
 */
public record CreateSeatsRequest(Long theatreId, List<String> rows, int seatsPerRow, SeatType seatType) {}
