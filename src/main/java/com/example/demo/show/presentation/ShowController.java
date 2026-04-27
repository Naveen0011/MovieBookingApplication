package com.example.demo.show.presentation;

import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.application.dto.ShowSearchResult;
import com.example.demo.show.application.dto.ShowSeatDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@Tag(name = "🎬 Shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) { this.showService = showService; }

    @Operation(
            summary = "Browse shows by movie, city, and date",
            description = """
                    Search for available shows. Returns shows with pricing info, including discounted prices
                    for afternoon shows (20% off). Filter by movie ID (required), city (optional), and date (required)."""
    )
    @ApiResponse(responseCode = "200", description = "List of matching shows with availability and pricing",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ShowSearchResult.class))))
    @GetMapping("/browse")
    public List<ShowSearchResult> browseShows(
            @Parameter(description = "Movie ID to search shows for", required = true, example = "1")
            @RequestParam Long movieId,
            @Parameter(description = "City to filter theatres (optional)", example = "Mumbai")
            @RequestParam(required = false) String city,
            @Parameter(description = "Show date (ISO format: yyyy-MM-dd)", required = true, example = "2026-04-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return showService.browseShows(movieId, city, date);
    }

    @Operation(summary = "Get show by ID", description = "Returns full details of a specific show.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Show found",
                    content = @Content(schema = @Schema(implementation = ShowDto.class))),
            @ApiResponse(responseCode = "404", description = "Show not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ShowDto getShow(
            @Parameter(description = "Show ID", example = "1") @PathVariable Long id) {
        return showService.getShowById(id);
    }

    @Operation(summary = "Get all seats for a show", description = "Returns all seats with their current booking status (AVAILABLE / BOOKED).")
    @ApiResponse(responseCode = "200", description = "List of all show seats with status")
    @GetMapping("/{id}/seats")
    public List<ShowSeatDto> getShowSeats(
            @Parameter(description = "Show ID", example = "1") @PathVariable Long id) {
        return showService.getShowSeats(id);
    }

    @Operation(summary = "Get available seats for a show", description = "Returns only seats with status = AVAILABLE. Use this before booking.")
    @ApiResponse(responseCode = "200", description = "List of available seats")
    @GetMapping("/{id}/seats/available")
    public List<ShowSeatDto> getAvailableSeats(
            @Parameter(description = "Show ID", example = "2") @PathVariable Long id) {
        return showService.getAvailableSeats(id);
    }

    @Operation(summary = "Get shows by theatre and date", description = "Returns all shows at a specific theatre on a given date.")
    @ApiResponse(responseCode = "200", description = "List of shows at the theatre")
    @GetMapping("/theatre/{theatreId}")
    public List<ShowDto> getShowsByTheatre(
            @Parameter(description = "Theatre ID", example = "1") @PathVariable Long theatreId,
            @Parameter(description = "Show date (yyyy-MM-dd)", example = "2026-04-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return showService.getShowsByTheatreAndDate(theatreId, date);
    }

    @Operation(summary = "Create a new show (ADMIN)", description = "Creates a new movie screening at a theatre. Automatically generates show seats from theatre seat layout. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Show created successfully",
                    content = @Content(schema = @Schema(implementation = ShowDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ShowDto createShow(@RequestBody CreateShowRequest request) {
        return showService.createShow(request);
    }

    @Operation(summary = "Update seat count for a show (ADMIN)", description = "Updates the total seat inventory for an existing show. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Show seats updated",
                    content = @Content(schema = @Schema(implementation = ShowDto.class))),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Show not found", content = @Content)
    })
    @PatchMapping("/{id}/seats")
    @PreAuthorize("hasRole('ADMIN')")
    public ShowDto updateSeats(
            @Parameter(description = "Show ID", example = "1") @PathVariable Long id,
            @Parameter(description = "New total seat count", example = "100") @RequestParam int totalSeats) {
        return showService.updateSeats(id, totalSeats);
    }

    @Operation(summary = "Delete a show (ADMIN)", description = "Permanently removes a show. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Show deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Show not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteShow(
            @Parameter(description = "Show ID", example = "1") @PathVariable Long id) {
        showService.deleteShow(id);
    }
}
