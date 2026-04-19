package com.example.demo.theatre.presentation;

import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.dto.CreateSeatsRequest;
import com.example.demo.theatre.application.dto.SeatDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
public class SeatController {
    private final SeatService seatService;

    public SeatController(SeatService seatService) { this.seatService = seatService; }

    @GetMapping("/theatre/{theatreId}")
    public List<SeatDto> getSeatsByTheatre(@PathVariable Long theatreId) {
        return seatService.getSeatsByTheatre(theatreId);
    }

    @GetMapping("/{id}")
    public SeatDto getSeat(@PathVariable Long id) {
        return seatService.getSeatById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public List<SeatDto> createSeats(@RequestBody CreateSeatsRequest request) {
        return seatService.createSeats(request);
    }
}
