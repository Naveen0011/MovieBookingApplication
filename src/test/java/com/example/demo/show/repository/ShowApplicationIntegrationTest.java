package com.example.demo.show.repository;

import com.example.demo.movie.application.MovieService;
import com.example.demo.movie.application.dto.CreateMovieRequest;
import com.example.demo.movie.application.dto.MovieDto;
import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.application.dto.ShowSearchResult;
import com.example.demo.show.domain.ShowRepository;
import com.example.demo.show.domain.ShowTime;
import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full @SpringBootTest Integration Tests for Show Module.
 * Tests show creation, searching, and availability checks with H2 database.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Show Module @SpringBootTest Integration Tests")
class ShowApplicationIntegrationTest {

    @Autowired
    private ShowService showService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private ShowRepository showRepository;

    private TheatreDto theatre;
    private MovieDto movie;
    private LocalDate showDate;

    @BeforeEach
    void setUp() {
        // Create theatre
        final CreateTheatreRequest theatreRequest = new CreateTheatreRequest(
                "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com");
        theatre = theatreService.createTheatre(theatreRequest);

        // Create movie
        movie = movieService.createMovie(new CreateMovieRequest(
                "Inception", "Sci-Fi", "English", "A mind-bending thriller",
                new BigDecimal("300.00"), 500));

        showDate = LocalDate.now().plusDays(5);
    }

    @Test
    @DisplayName("Should create and persist show to H2 database")
    void testCreateAndPersistShow() {
        // Arrange
        final CreateShowRequest request = new CreateShowRequest(
                theatre.id(), movie.id(), showDate, ShowTime.EVENING, 150, new BigDecimal("300.00"));

        // Act
        final ShowDto show = showService.createShow(request);

        // Assert
        assertNotNull(show.id(), "Show should be created");
        assertEquals(theatre.id(), show.theatreId());
        assertEquals(ShowTime.EVENING, show.showTime());
        assertEquals(150, show.totalSeats());
        System.out.println("✓ Test: Show created and persisted with ID: " + show.id());

        // Verify in database
        final var retrieved = showRepository.findById(show.id());
        assertTrue(retrieved.isPresent(), "Show should be in database");
        System.out.println("✓ Test: Show verified in H2 database");
    }

    @Test
    @DisplayName("Should retrieve shows by movie and date from H2 database")
    void testRetrieveShowsByMovieAndDate() {
        // Arrange
        final Long movieId = movie.id();
        showService.createShow(new CreateShowRequest(
                theatre.id(), movieId, showDate, ShowTime.MORNING, 150, new BigDecimal("250.00")));
        showService.createShow(new CreateShowRequest(
                theatre.id(), movieId, showDate, ShowTime.EVENING, 150, new BigDecimal("300.00")));

        // Act
        final var shows = showService.browseShows(movieId, "Mumbai", showDate);

        // Assert
        assertTrue(shows.size() >= 2, "Should find at least 2 shows");
        System.out.println("✓ Test: Retrieved " + shows.size() + " shows for movie " + movieId);
        for (final ShowSearchResult show : shows) {
            System.out.println("  - Show: " + show.movieTitle() + " at " + show.theatreName() + " - " + show.showTimeDisplay());
        }
    }

    @Test
    @DisplayName("Should filter shows by city from H2 database")
    void testFilterShowsByCity() {
        // Arrange
        final CreateTheatreRequest delhiTheatreRequest = new CreateTheatreRequest(
                "INOX Delhi", "Delhi", "456 Park Ave", 400, "inox@example.com");
        final TheatreDto delhiTheatre = theatreService.createTheatre(delhiTheatreRequest);

        // Create shows in both cities
        showService.createShow(new CreateShowRequest(
                theatre.id(), movie.id(), showDate, ShowTime.EVENING, 150, new BigDecimal("300.00")));
        showService.createShow(new CreateShowRequest(
                delhiTheatre.id(), movie.id(), showDate, ShowTime.EVENING, 200, new BigDecimal("320.00")));

        // Act
        final var mumbaiShows = showService.browseShows(movie.id(), "Mumbai", showDate);
        final var delhiShows = showService.browseShows(movie.id(), "Delhi", showDate);

        // Assert
        assertTrue(mumbaiShows.stream().allMatch(s -> s.city().equals("Mumbai")));
        assertTrue(delhiShows.stream().allMatch(s -> s.city().equals("Delhi")));
        System.out.println("✓ Test: Show filtering by city working correctly");
        System.out.println("  - Mumbai shows: " + mumbaiShows.size());
        System.out.println("  - Delhi shows: " + delhiShows.size());
    }

    @Test
    @DisplayName("Should retrieve available seats count for show from H2 database")
    void testGetAvailableSeatsForShow() {
        // Arrange
        final CreateShowRequest request = new CreateShowRequest(
                theatre.id(), movie.id(), showDate, ShowTime.EVENING, 150, new BigDecimal("300.00"));
        final ShowDto show = showService.createShow(request);

        // Act
        final var availableSeats = showService.getAvailableSeats(show.id());

        // Assert
        assertNotNull(availableSeats);
        System.out.println("✓ Test: Retrieved available seats for show: " + availableSeats.size());
    }

    @Test
    @DisplayName("Should update show seats in H2 database")
    void testUpdateShowSeats() {
        // Arrange
        final CreateShowRequest request = new CreateShowRequest(
                theatre.id(), movie.id(), showDate, ShowTime.EVENING, 150, new BigDecimal("300.00"));
        final ShowDto show = showService.createShow(request);

        // Act
        final ShowDto updated = showService.updateSeats(show.id(), 200);

        // Assert
        assertEquals(200, updated.totalSeats());

        // Verify in database
        final var dbShow = showRepository.findById(show.id());
        assertTrue(dbShow.isPresent());
        assertEquals(200, dbShow.get().getTotalSeats());
        System.out.println("✓ Test: Show seats updated to " + updated.totalSeats() + " and verified in database");
    }

    @Test
    @DisplayName("Should handle multiple shows for same movie on same date")
    void testMultipleShowsSameMovieDate() {
        // Arrange
        final Long movieId = movie.id();
        final LocalDate date = showDate;

        // Act - Create 3 shows for same movie on same date with different times
        final ShowDto morning = showService.createShow(new CreateShowRequest(
                theatre.id(), movieId, date, ShowTime.MORNING, 150, new BigDecimal("250.00")));
        final ShowDto afternoon = showService.createShow(new CreateShowRequest(
                theatre.id(), movieId, date, ShowTime.AFTERNOON, 150, new BigDecimal("280.00")));
        final ShowDto evening = showService.createShow(new CreateShowRequest(
                theatre.id(), movieId, date, ShowTime.EVENING, 150, new BigDecimal("300.00")));

        // Act - Browse shows
        final var shows = showService.browseShows(movieId, "Mumbai", date);

        // Assert
        assertTrue(shows.size() >= 3, "Should find at least 3 shows");
        System.out.println("✓ Test: Created and retrieved " + shows.size() + " shows for same movie/date");
        System.out.println("  - Morning: ₹" + shows.stream()
                .filter(s -> s.showTimeDisplay().contains("Morning"))
                .map(ShowSearchResult::originalPrice)
                .findFirst().orElse(BigDecimal.ZERO));
        System.out.println("  - Afternoon: ₹" + shows.stream()
                .filter(s -> s.showTimeDisplay().contains("Afternoon"))
                .map(ShowSearchResult::originalPrice)
                .findFirst().orElse(BigDecimal.ZERO));
        System.out.println("  - Evening: ₹" + shows.stream()
                .filter(s -> s.showTimeDisplay().contains("Evening"))
                .map(ShowSearchResult::originalPrice)
                .findFirst().orElse(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Should verify H2 database transactions for show operations")
    void testShowDatabaseTransactions() {
        // Step 1: Create show
        final CreateShowRequest request = new CreateShowRequest(
                theatre.id(), movie.id(), showDate, ShowTime.EVENING, 150, new BigDecimal("300.00"));
        final ShowDto created = showService.createShow(request);
        assertNotNull(created.id());
        System.out.println("✓ Step 1: Show created - ID: " + created.id());

        // Step 2: Retrieve show from database
        var retrieved = showRepository.findById(created.id());
        assertTrue(retrieved.isPresent());
        System.out.println("✓ Step 2: Show retrieved from database");

        // Step 3: Update show
        final ShowDto updated = showService.updateSeats(created.id(), 200);
        assertEquals(200, updated.totalSeats());
        System.out.println("✓ Step 3: Show seats updated to 200");

        // Step 4: Verify update in database
        retrieved = showRepository.findById(created.id());
        assertTrue(retrieved.isPresent());
        assertEquals(200, retrieved.get().getTotalSeats());
        System.out.println("✓ Step 4: Update verified in database - Seats: " + retrieved.get().getTotalSeats());
    }
}
