package com.example.demo.movie.presentation;

import com.example.demo.movie.application.MovieService;
import com.example.demo.movie.application.dto.CreateMovieRequest;
import com.example.demo.movie.application.dto.MovieDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Presentation layer — REST controller for the Movie module.
 */
@RestController
@RequestMapping("/api/movies")
@Tag(name = "🎥 Movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(summary = "List all movies", description = "Returns the complete movie catalog.")
    @ApiResponse(responseCode = "200", description = "List of all movies",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = MovieDto.class))))
    @GetMapping
    public List<MovieDto> getAllMovies() {
        return movieService.getAllMovies();
    }

    @Operation(summary = "Get movie by ID", description = "Returns a single movie by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movie found",
                    content = @Content(schema = @Schema(implementation = MovieDto.class))),
            @ApiResponse(responseCode = "404", description = "Movie not found", content = @Content)
    })
    @GetMapping("/{id}")
    public MovieDto getMovie(
            @Parameter(description = "Movie ID", example = "1") @PathVariable Long id) {
        return movieService.getMovieById(id);
    }

    @Operation(summary = "Create a new movie (ADMIN)", description = "Adds a new movie to the catalog. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movie created",
                    content = @Content(schema = @Schema(implementation = MovieDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieDto createMovie(@RequestBody CreateMovieRequest request) {
        return movieService.createMovie(request);
    }

    @Operation(summary = "Delete a movie (ADMIN)", description = "Permanently removes a movie from the catalog. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movie deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied — ADMIN role required", content = @Content),
            @ApiResponse(responseCode = "404", description = "Movie not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(
            @Parameter(description = "Movie ID", example = "1") @PathVariable Long id) {
        movieService.deleteMovie(id);
    }
}
