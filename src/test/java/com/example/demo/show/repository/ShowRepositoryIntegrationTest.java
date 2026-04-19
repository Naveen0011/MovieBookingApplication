package com.example.demo.show.repository;

import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowRepository;
import com.example.demo.show.domain.ShowTime;
import com.example.demo.theatre.infrastructure.persistence.TheatreJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Repository Integration Tests for Show.
 * Uses H2 in-memory database for fast integration testing.
 */
@DataJpaTest
@ActiveProfiles("test")
@ComponentScan(basePackages = {
        "com.example.demo.show.infrastructure.persistence",
        "com.example.demo.theatre.infrastructure.persistence"
})
@DisplayName("Show Repository Integration Tests")
class ShowRepositoryIntegrationTest {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private EntityManager entityManager;

    private Show testShow;
    private Long theatreId1;
    private Long theatreId2;

    @BeforeEach
    void setUp() {
        // Create theatre entities to satisfy FK constraints
        TheatreJpaEntity theatre1 = new TheatreJpaEntity();
        theatre1.setName("PVR Mumbai");
        theatre1.setCity("Mumbai");
        theatre1.setAddress("123 Main St");
        theatre1.setTotalCapacity(500);
        theatre1.setContactEmail("pvr@example.com");
        theatre1.setActive(true);
        entityManager.persist(theatre1);

        TheatreJpaEntity theatre2 = new TheatreJpaEntity();
        theatre2.setName("INOX Delhi");
        theatre2.setCity("Delhi");
        theatre2.setAddress("456 High St");
        theatre2.setTotalCapacity(400);
        theatre2.setContactEmail("inox@example.com");
        theatre2.setActive(true);
        entityManager.persist(theatre2);
        entityManager.flush();

        theatreId1 = theatre1.getId();
        theatreId2 = theatre2.getId();

        testShow = new Show(
                null,
                theatreId1,  // theatreId
                1L,  // movieId
                LocalDate.now().plusDays(5),  // showDate
                ShowTime.EVENING,
                150,  // totalSeats
                0,    // bookedSeats
                new BigDecimal("300.00"),  // pricePerSeat
                true
        );
    }

    @Test
    @DisplayName("Should save show to H2 database")
    void testSaveShow() {
        // Arrange
        assertNull(testShow.getId(), "Show should not have ID before save");

        // Act
        final Show savedShow = showRepository.save(testShow);

        // Assert
        assertNotNull(savedShow.getId(), "Show should have ID after save");
        assertEquals(theatreId1, savedShow.getTheatreId());
        assertEquals(1L, savedShow.getMovieId());
        assertEquals(ShowTime.EVENING, savedShow.getShowTime());
        assertEquals(150, savedShow.getTotalSeats());
        System.out.println("✓ Show saved successfully with ID: " + savedShow.getId());
    }

    @Test
    @DisplayName("Should retrieve show by ID from H2 database")
    void testFindShowById() {
        // Arrange
        final Show savedShow = showRepository.save(testShow);
        final Long showId = savedShow.getId();

        // Act
        final Optional<Show> retrievedShow = showRepository.findById(showId);

        // Assert
        assertTrue(retrievedShow.isPresent(), "Show should be found in database");
        assertEquals(showId, retrievedShow.get().getId());
        assertEquals(theatreId1, retrievedShow.get().getTheatreId());
        System.out.println("✓ Show retrieved from database with ID: " + showId);
    }

    @Test
    @DisplayName("Should find shows by movie ID and show date from H2 database")
    void testFindShowsByMovieIdAndShowDate() {
        // Arrange
        final Long movieId = 1L;
        final LocalDate showDate = LocalDate.now().plusDays(5);
        final Show show1 = new Show(null, theatreId1, movieId, showDate, ShowTime.MORNING, 150, 0,
                new BigDecimal("250.00"), true);
        final Show show2 = new Show(null, theatreId1, movieId, showDate, ShowTime.EVENING, 150, 0,
                new BigDecimal("300.00"), true);
        final Show show3 = new Show(null, theatreId2, movieId, showDate.plusDays(1), ShowTime.AFTERNOON, 200, 0,
                new BigDecimal("280.00"), true);

        showRepository.save(show1);
        showRepository.save(show2);
        showRepository.save(show3);

        // Act
        final List<Show> showsOnDate = showRepository.findByMovieIdAndShowDate(movieId, showDate);

        // Assert
        assertEquals(2, showsOnDate.size(), "Should find 2 shows for movie on date");
        assertTrue(showsOnDate.stream().allMatch(s -> s.getMovieId().equals(movieId)));
        assertTrue(showsOnDate.stream().allMatch(s -> s.getShowDate().equals(showDate)));
        System.out.println("✓ Retrieved " + showsOnDate.size() + " shows for movie " + movieId + " on " + showDate);
    }

    @Test
    @DisplayName("Should find shows by theatre ID and show date from H2 database")
    void testFindShowsByTheatreIdAndShowDate() {
        // Arrange
        final LocalDate showDate = LocalDate.now().plusDays(5);
        final Show show1 = new Show(null, theatreId1, 1L, showDate, ShowTime.MORNING, 150, 0,
                new BigDecimal("250.00"), true);
        final Show show2 = new Show(null, theatreId1, 2L, showDate, ShowTime.EVENING, 150, 0,
                new BigDecimal("300.00"), true);
        final Show show3 = new Show(null, theatreId2, 1L, showDate, ShowTime.AFTERNOON, 200, 0,
                new BigDecimal("280.00"), true);

        showRepository.save(show1);
        showRepository.save(show2);
        showRepository.save(show3);

        // Act
        final List<Show> theatreShows = showRepository.findByTheatreIdAndShowDate(theatreId1, showDate);

        // Assert
        assertEquals(2, theatreShows.size(), "Should find 2 shows for theatre on date");
        assertTrue(theatreShows.stream().allMatch(s -> s.getTheatreId().equals(theatreId1)));
        System.out.println("✓ Retrieved " + theatreShows.size() + " shows for theatre " + theatreId1);
    }

    @Test
    @DisplayName("Should update show booked seats in H2 database")
    void testUpdateBookedSeats() {
        // Arrange
        final Show savedShow = showRepository.save(testShow);
        savedShow.setBookedSeats(50);

        // Act
        final Show updatedShow = showRepository.save(savedShow);

        // Assert
        assertEquals(50, updatedShow.getBookedSeats());
        System.out.println("✓ Show booked seats updated to: " + updatedShow.getBookedSeats());
    }

    @Test
    @DisplayName("Should retrieve all shows from H2 database")
    void testFindAllShows() {
        // Arrange
        showRepository.save(testShow);
        showRepository.save(new Show(null, theatreId2, 2L, LocalDate.now().plusDays(6),
                ShowTime.MORNING, 200, 0, new BigDecimal("280.00"), true));

        // Act
        final List<Show> allShows = showRepository.findAll();

        // Assert
        assertTrue(allShows.size() >= 2, "Should have at least 2 shows");
        System.out.println("✓ Retrieved " + allShows.size() + " shows from database");
    }
}
