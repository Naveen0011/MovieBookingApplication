package com.example.demo.theatre.presentation;

import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {
    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @GetMapping
    public List<TheatreDto> getAll(@RequestParam(required = false) String city) {
        return city != null ? theatreService.getTheatresByCity(city) : theatreService.getAllTheatres();
    }

    @GetMapping("/{id}")
    public TheatreDto getById(@PathVariable Long id) {
        return theatreService.getTheatreById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TheatreDto create(@RequestBody CreateTheatreRequest req) {
        return theatreService.createTheatre(req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        theatreService.deleteTheatre(id);
    }
}
