package com.example.demo.theatre.service;

import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.domain.Theatre;
import com.example.demo.theatre.domain.TheatreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Usecase tests for TheatreService.
 * Tests theatre management operations.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Theatre Service Usecase Tests")
class TheatreServiceTest {

    @Mock
    private TheatreRepository theatreRepository;

    private TheatreService theatreService;

    @BeforeEach
    void setUp() {
        theatreService = new TheatreService(theatreRepository);
    }

    @Test
    @DisplayName("Should create theatre successfully")
    void testCreateTheatreSuccessfully() {
        // Arrange
        final CreateTheatreRequest request = new CreateTheatreRequest(
                "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com");
        final Theatre savedTheatre = new Theatre(1L, "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com", true);

        when(theatreRepository.save(any(Theatre.class))).thenReturn(savedTheatre);

        // Act
        final TheatreDto result = theatreService.createTheatre(request);

        // Assert
        assertNotNull(result);
        assertEquals("PVR Mumbai", result.name());
        assertEquals("Mumbai", result.city());
        verify(theatreRepository, times(1)).save(any(Theatre.class));
    }

    @Test
    @DisplayName("Should retrieve all theatres")
    void testGetAllTheatres() {
        // Arrange
        final List<Theatre> mockTheatres = List.of(
                new Theatre(1L, "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com", true),
                new Theatre(2L, "INOX Delhi", "Delhi", "456 Park Ave", 400, "inox@example.com", true)
        );

        when(theatreRepository.findAll()).thenReturn(mockTheatres);

        // Act
        final List<TheatreDto> result = theatreService.getAllTheatres();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(theatreRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should retrieve theatres by city")
    void testGetTheatresByCity() {
        // Arrange
        final String city = "Mumbai";
        final List<Theatre> mockTheatres = List.of(
                new Theatre(1L, "PVR Mumbai", city, "123 Main St", 500, "pvr@example.com", true)
        );

        when(theatreRepository.findByCity(city)).thenReturn(mockTheatres);

        // Act
        final List<TheatreDto> result = theatreService.getTheatresByCity(city);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(city, result.get(0).city());
    }

    @Test
    @DisplayName("Should retrieve theatre by id")
    void testGetTheatreById() {
        // Arrange
        final Long theatreId = 1L;
        final Theatre mockTheatre = new Theatre(theatreId, "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com", true);

        when(theatreRepository.findById(theatreId)).thenReturn(Optional.of(mockTheatre));

        // Act
        final TheatreDto result = theatreService.getTheatreById(theatreId);

        // Assert
        assertNotNull(result);
        assertEquals("PVR Mumbai", result.name());
    }
}

