package com.example.demo.show.presentation;

import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.application.dto.ShowSearchResult;
import com.example.demo.show.application.dto.ShowSeatDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) { this.showService = showService; }

    /**
     * READ SCENARIO 1: Browse theatres running a movie in a city on a date.
     * GET /api/shows/browse?movieId=1&city=Mumbai&date=2026-04-20
     */
    @GetMapping("/browse")
    public List<ShowSearchResult> browseShows(
            @RequestParam Long movieId,
            @RequestParam(required = false) String city,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return showService.browseShows(movieId, city, date);
    }

    @GetMapping("/{id}")
    public ShowDto getShow(@PathVariable Long id) {
        return showService.getShowById(id);
    }

    /** Get all seats for a show with their booking status */
    @GetMapping("/{id}/seats")
    public List<ShowSeatDto> getShowSeats(@PathVariable Long id) {
        return showService.getShowSeats(id);
    }

    /** Get only available seats for a show */
    @GetMapping("/{id}/seats/available")
    public List<ShowSeatDto> getAvailableSeats(@PathVariable Long id) {
        return showService.getAvailableSeats(id);
    }

    @GetMapping("/theatre/{theatreId}")
    public List<ShowDto> getShowsByTheatre(
            @PathVariable Long theatreId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return showService.getShowsByTheatreAndDate(theatreId, date);
    }

    /** WRITE SCENARIO 2: Theatre partner creates a show */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ShowDto createShow(@RequestBody CreateShowRequest request) {
        return showService.createShow(request);
    }

    /** WRITE SCENARIO 4: Update seat inventory for a show */
    @PatchMapping("/{id}/seats")
    @PreAuthorize("hasRole('ADMIN')")
    public ShowDto updateSeats(@PathVariable Long id, @RequestParam int totalSeats) {
        return showService.updateSeats(id, totalSeats);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteShow(@PathVariable Long id) {
        showService.deleteShow(id);
    }
}
