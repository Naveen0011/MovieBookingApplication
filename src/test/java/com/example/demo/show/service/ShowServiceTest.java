package com.example.demo.show.service;

import com.example.demo.movie.application.MovieService;
import com.example.demo.movie.application.dto.MovieDto;
import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowRepository;
import com.example.demo.show.domain.ShowSeatRepository;
import com.example.demo.show.domain.ShowTime;
import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.application.dto.SeatDto;
import com.example.demo.theatre.domain.SeatType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Usecase tests for ShowService.
 * Tests show creation, availability, and seat management.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Show Service Usecase Tests")
class ShowServiceTest {

    @Mock
    private ShowRepository showRepository;
    @Mock
    private ShowSeatRepository showSeatRepository;
    @Mock
    private MovieService movieService;
    @Mock
    private TheatreService theatreService;
    @Mock
    private SeatService seatService;

    private ShowService showService;

    @BeforeEach
    void setUp() {
        showService = new ShowService(showRepository, showSeatRepository,
                movieService, theatreService, seatService);
    }

    @Test
    @DisplayName("Should create show successfully with auto-generated seats")
    void testCreateShowSuccessfully() {
        // Arrange
        final Long theatreId = 1L;
        final Long movieId = 1L;
        final LocalDate showDate = LocalDate.now().plusDays(5);
        final CreateShowRequest request = new CreateShowRequest(
                theatreId, movieId, showDate, ShowTime.EVENING, 150, new BigDecimal("300.00"));

        final Show savedShow = new Show(1L, theatreId, movieId, showDate, ShowTime.EVENING,
                150, 0, new BigDecimal("300.00"), true);
        final MovieDto mockMovie = new MovieDto(movieId, "Inception", "Sci-Fi", "English", "A mind-bending thriller", new BigDecimal("300.00"), 150);
        final TheatreDto mockTheatre = new TheatreDto(theatreId, "PVR", "Mumbai", "123 Main", 500, "pvr@example.com", true);
        final List<SeatDto> mockSeats = List.of(
                new SeatDto(1L, theatreId, "A", 1, SeatType.REGULAR, "A-1", true),
                new SeatDto(2L, theatreId, "A", 2, SeatType.REGULAR, "A-2", true)
        );

        when(movieService.getMovieById(movieId)).thenReturn(mockMovie);
        when(theatreService.getTheatreById(theatreId)).thenReturn(mockTheatre);
        when(showRepository.save(any(Show.class))).thenReturn(savedShow);
        when(seatService.getSeatsByTheatre(theatreId)).thenReturn(mockSeats);
        when(showSeatRepository.saveAll(any())).thenReturn(new java.util.ArrayList<>());

        // Act
        final ShowDto result = showService.createShow(request);

        // Assert
        assertNotNull(result);
        assertEquals(theatreId, result.theatreId());
        assertEquals(movieId, result.movieId());
        verify(showRepository, times(1)).save(any(Show.class));
        verify(showSeatRepository, times(1)).saveAll(any());
    }

    @Test
    @DisplayName("Should retrieve available seats for show")
    void testGetAvailableSeats() {
        // Arrange
        final Long showId = 1L;
        when(showSeatRepository.findByShowId(showId))
                .thenReturn(new java.util.ArrayList<>());

        // Act
        final var result = showService.getAvailableSeats(showId);

        // Assert
        assertNotNull(result);
        verify(showSeatRepository, times(1)).findByShowId(showId);
    }

    @Test
    @DisplayName("Should update seat count for show")
    void testUpdateSeats() {
        // Arrange
        final Long showId = 1L;
        final int newSeatCount = 200;
        final Show mockShow = new Show(showId, 1L, 1L, LocalDate.now().plusDays(5),
                ShowTime.EVENING, 150, 0, new BigDecimal("300.00"), true);

        when(showRepository.findById(showId)).thenReturn(Optional.of(mockShow));
        when(showRepository.save(any(Show.class))).thenReturn(mockShow);

        // Act
        final ShowDto result = showService.updateSeats(showId, newSeatCount);

        // Assert
        assertNotNull(result);
        verify(showRepository, times(1)).save(any(Show.class));
    }
}

