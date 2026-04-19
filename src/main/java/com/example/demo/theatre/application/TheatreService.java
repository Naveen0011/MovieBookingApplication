package com.example.demo.theatre.application;

import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.domain.Theatre;
import com.example.demo.theatre.domain.TheatreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Application service for Theatre (B2B partner onboarding and management).
 */
@Service
@Transactional
public class TheatreService {

    private final TheatreRepository theatreRepository;

    public TheatreService(final TheatreRepository theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    public TheatreDto createTheatre(final CreateTheatreRequest request) {
        final Theatre theatre = new Theatre(null, request.name(), request.city(),
                request.address(), request.totalCapacity(), request.contactEmail(), true);
        return TheatreDto.from(theatreRepository.save(theatre));
    }

    @Transactional(readOnly = true)
    public List<TheatreDto> getAllTheatres() {
        return theatreRepository.findAll().stream().map(TheatreDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TheatreDto> getTheatresByCity(final String city) {
        return theatreRepository.findByCity(city).stream().map(TheatreDto::from).toList();
    }

    @Transactional(readOnly = true)
    public TheatreDto getTheatreById(final Long id) {
        return theatreRepository.findById(id)
                .map(TheatreDto::from)
                .orElseThrow(() -> new NoSuchElementException("Theatre not found: " + id));
    }

    public void deleteTheatre(final Long id) {
        theatreRepository.deleteById(id);
    }
}
