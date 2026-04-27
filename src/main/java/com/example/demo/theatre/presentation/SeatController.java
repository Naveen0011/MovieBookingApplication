package com.example.demo.theatre.presentation;

import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.dto.CreateSeatsRequest;
import com.example.demo.theatre.application.dto.SeatDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@Tag(name = "💺 Seats")
public class SeatController {
    private final SeatService seatService;

    public SeatController(SeatService seatService) { this.seatService = seatService; }

    @Operation(summary = "Get seats by theatre", description = "Returns all seats configured for a specific theatre.")
    @ApiResponse(responseCode = "200", description = "List of seats",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = SeatDto.class))))
    @GetMapping("/theatre/{theatreId}")
    public List<SeatDto> getSeatsByTheatre(
            @Parameter(description = "Theatre ID", example = "1") @PathVariable Long theatreId) {
        return seatService.getSeatsByTheatre(theatreId);
    }

    @Operation(summary = "Get seat by ID", description = "Returns a single seat by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Seat found",
                    content = @Content(schema = @Schema(implementation = SeatDto.class))),
            @ApiResponse(responseCode = "404", description = "Seat not found", content = @Content)
    })
    @GetMapping("/{id}")
    public SeatDto getSeat(
            @Parameter(description = "Seat ID", example = "1") @PathVariable Long id) {
        return seatService.getSeatById(id);
    }

    @Operation(summary = "Create seats for a theatre (ADMIN)", description = "Batch-creates seats for a theatre with specified rows, seat numbers, and types. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Seats created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public List<SeatDto> createSeats(@RequestBody CreateSeatsRequest request) {
        return seatService.createSeats(request);
    }
}
