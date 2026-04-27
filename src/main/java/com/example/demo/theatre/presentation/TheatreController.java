package com.example.demo.theatre.presentation;

import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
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
@RequestMapping("/api/theatres")
@Tag(name = "🏛️ Theatres")
public class TheatreController {
    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @Operation(
            summary = "List all theatres or filter by city",
            description = "Returns all theatres. Optionally filter by city name using the `city` query parameter."
    )
    @ApiResponse(responseCode = "200", description = "List of theatres",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TheatreDto.class))))
    @GetMapping
    public List<TheatreDto> getAll(
            @Parameter(description = "Filter by city (optional)", example = "Mumbai")
            @RequestParam(required = false) String city) {
        return city != null ? theatreService.getTheatresByCity(city) : theatreService.getAllTheatres();
    }

    @Operation(summary = "Get theatre by ID", description = "Returns a single theatre with its details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Theatre found",
                    content = @Content(schema = @Schema(implementation = TheatreDto.class))),
            @ApiResponse(responseCode = "404", description = "Theatre not found", content = @Content)
    })
    @GetMapping("/{id}")
    public TheatreDto getById(
            @Parameter(description = "Theatre ID", example = "1") @PathVariable Long id) {
        return theatreService.getTheatreById(id);
    }

    @Operation(summary = "Create a new theatre (ADMIN)", description = "Creates a new theatre. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Theatre created",
                    content = @Content(schema = @Schema(implementation = TheatreDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TheatreDto create(@RequestBody CreateTheatreRequest req) {
        return theatreService.createTheatre(req);
    }

    @Operation(summary = "Delete a theatre (ADMIN)", description = "Permanently removes a theatre. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Theatre deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Theatre not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(
            @Parameter(description = "Theatre ID", example = "1") @PathVariable Long id) {
        theatreService.deleteTheatre(id);
    }
}
