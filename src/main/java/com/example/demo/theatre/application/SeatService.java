package com.example.demo.theatre.application;

import com.example.demo.theatre.application.dto.CreateSeatsRequest;
import com.example.demo.theatre.application.dto.SeatDto;
import com.example.demo.theatre.domain.Seat;
import com.example.demo.theatre.domain.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(final SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    /**
     * Bulk create seats for a theatre. E.g., rows=["A","B"], seatsPerRow=10, seatType=REGULAR
     * creates A-1..A-10, B-1..B-10
     */
    public List<SeatDto> createSeats(final CreateSeatsRequest request) {
        final List<Seat> seats = new ArrayList<>();
        for (final String row : request.rows()) {
            for (int i = 1; i <= request.seatsPerRow(); i++) {
                seats.add(new Seat(null, request.theatreId(), row, i, request.seatType(), true));
            }
        }
        return seatRepository.saveAll(seats).stream().map(SeatDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SeatDto> getSeatsByTheatre(final Long theatreId) {
        return seatRepository.findByTheatreId(theatreId).stream().map(SeatDto::from).toList();
    }

    @Transactional(readOnly = true)
    public SeatDto getSeatById(final Long id) {
        return seatRepository.findById(id).map(SeatDto::from)
                .orElseThrow(() -> new NoSuchElementException("Seat not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<SeatDto> getSeatsByIds(final List<Long> ids) {
        return seatRepository.findByIdIn(ids).stream().map(SeatDto::from).toList();
    }
}
