package com.example.demo.theatre.repository;

import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateSeatsRequest;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.SeatDto;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.domain.SeatType;
import com.example.demo.theatre.domain.TheatreRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full @SpringBootTest Integration Tests for Theatre Module.
 * Tests theatre creation, seat management with H2 database.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Theatre Module @SpringBootTest Integration Tests")
class TheatreApplicationIntegrationTest {

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private TheatreRepository theatreRepository;

    @Test
    @DisplayName("Should create theatre and persist to H2 database")
    void testCreateAndPersistTheatre() {
        // Arrange
        final CreateTheatreRequest request = new CreateTheatreRequest(
                "PVR Mumbai", "Mumbai", "123 Main Street, Mumbai 400001", 500, "pvr@example.com");

        // Act
        final TheatreDto theatre = theatreService.createTheatre(request);

        // Assert
        assertNotNull(theatre.id(), "Theatre should be created");
        assertEquals("PVR Mumbai", theatre.name());
        assertEquals("Mumbai", theatre.city());
        assertEquals(500, theatre.totalCapacity());
        System.out.println("✓ Test: Theatre created and persisted with ID: " + theatre.id());

        // Verify in database
        final var retrieved = theatreRepository.findById(theatre.id());
        assertTrue(retrieved.isPresent(), "Theatre should be in H2 database");
        assertEquals("PVR Mumbai", retrieved.get().getName());
        System.out.println("✓ Test: Theatre verified in H2 database");
    }

    @Test
    @DisplayName("Should create seats for theatre and persist to H2 database")
    void testCreateSeatsForTheatre() {
        // Arrange
        final TheatreDto theatre = theatreService.createTheatre(new CreateTheatreRequest(
                "INOX Delhi", "Delhi", "456 Park Ave", 400, "inox@example.com"));

        // Act - Create seats
        final CreateSeatsRequest seatsRequest = new CreateSeatsRequest(
                theatre.id(),
                List.of("A", "B", "C"),  // 3 rows
                10,  // 10 seats per row = 30 seats
                SeatType.REGULAR
        );
        final List<SeatDto> seats = seatService.createSeats(seatsRequest);

        // Assert
        assertEquals(30, seats.size(), "Should create 30 seats");
        assertTrue(seats.stream().allMatch(s -> s.theatreId().equals(theatre.id())));
        System.out.println("✓ Test: Created " + seats.size() + " seats for theatre");

        // Verify seats in database
        final var retrievedSeats = seatService.getSeatsByTheatre(theatre.id());
        assertEquals(30, retrievedSeats.size(), "All 30 seats should be in database");
        System.out.println("✓ Test: All " + retrievedSeats.size() + " seats verified in H2 database");
    }

    @Test
    @DisplayName("Should create mixed seat types for theatre")
    void testCreateMixedSeatTypes() {
        // Arrange
        final TheatreDto theatre = theatreService.createTheatre(new CreateTheatreRequest(
                "Cineplex Mumbai", "Mumbai", "789 Central St", 600, "cineplex@example.com"));

        // Act - Create regular seats
        final List<SeatDto> regularSeats = seatService.createSeats(new CreateSeatsRequest(
                theatre.id(), List.of("A", "B"), 5, SeatType.REGULAR));

        // Act - Create premium seats
        final List<SeatDto> premiumSeats = seatService.createSeats(new CreateSeatsRequest(
                theatre.id(), List.of("C", "D"), 5, SeatType.PREMIUM));

        // Act - Create VIP seats
        final List<SeatDto> vipSeats = seatService.createSeats(new CreateSeatsRequest(
                theatre.id(), List.of("E"), 5, SeatType.VIP));

        // Assert
        assertEquals(10, regularSeats.size());
        assertEquals(10, premiumSeats.size());
        assertEquals(5, vipSeats.size());

        // Verify all in database
        final var allSeats = seatService.getSeatsByTheatre(theatre.id());
        assertEquals(25, allSeats.size(), "Should have 25 total seats");
        System.out.println("✓ Test: Mixed seat types created");
        System.out.println("  - Regular seats: " + regularSeats.size());
        System.out.println("  - Premium seats: " + premiumSeats.size());
        System.out.println("  - VIP seats: " + vipSeats.size());
        System.out.println("  - Total: " + allSeats.size());
    }

    @Test
    @DisplayName("Should retrieve theatres by city from H2 database")
    void testRetrieveTheatresByCity() {
        // Arrange
        final String city = "Mumbai";
        theatreService.createTheatre(new CreateTheatreRequest(
                "PVR Mumbai", city, "123 Main St", 500, "pvr@example.com"));
        theatreService.createTheatre(new CreateTheatreRequest(
                "INOX Mumbai", city, "456 Park Ave", 450, "inox@example.com"));
        theatreService.createTheatre(new CreateTheatreRequest(
                "PVR Delhi", "Delhi", "789 Central St", 600, "pvr.delhi@example.com"));

        // Act
        final List<TheatreDto> mumbaiTheatres = theatreService.getTheatresByCity(city);

        // Assert
        assertEquals(2, mumbaiTheatres.size(), "Should find 2 theatres in Mumbai");
        assertTrue(mumbaiTheatres.stream().allMatch(t -> t.city().equals(city)));
        System.out.println("✓ Test: Retrieved " + mumbaiTheatres.size() + " theatres in " + city);
        for (final TheatreDto theatre : mumbaiTheatres) {
            System.out.println("  - " + theatre.name() + " (Capacity: " + theatre.totalCapacity() + ")");
        }
    }

    @Test
    @DisplayName("Should retrieve all theatres from H2 database")
    void testRetrieveAllTheatres() {
        // Arrange
        theatreService.createTheatre(new CreateTheatreRequest(
                "PVR Mumbai", "Mumbai", "123 Main St", 500, "pvr@example.com"));
        theatreService.createTheatre(new CreateTheatreRequest(
                "INOX Delhi", "Delhi", "456 Park Ave", 400, "inox@example.com"));

        // Act
        final List<TheatreDto> allTheatres = theatreService.getAllTheatres();

        // Assert
        assertTrue(allTheatres.size() >= 2, "Should have at least 2 theatres");
        System.out.println("✓ Test: Retrieved " + allTheatres.size() + " theatres from database");
    }

    @Test
    @DisplayName("Should verify complete theatre-seat hierarchy in H2 database")
    void testTheatreSeatHierarchy() {
        // Step 1: Create theatre
        final CreateTheatreRequest theatreRequest = new CreateTheatreRequest(
                "Galaxy Mumbai", "Mumbai", "101 Cinema Plaza", 550, "galaxy@example.com");
        final TheatreDto theatre = theatreService.createTheatre(theatreRequest);
        assertNotNull(theatre.id());
        System.out.println("✓ Step 1: Theatre created - ID: " + theatre.id() + " - Name: " + theatre.name());

        // Step 2: Retrieve theatre from database
        final var retrievedTheatre = theatreRepository.findById(theatre.id());
        assertTrue(retrievedTheatre.isPresent());
        System.out.println("✓ Step 2: Theatre retrieved from database");

        // Step 3: Create seats for theatre
        final CreateSeatsRequest seatsRequest = new CreateSeatsRequest(
                theatre.id(), List.of("A", "B", "C", "D", "E"), 10, SeatType.REGULAR);
        final List<SeatDto> seats = seatService.createSeats(seatsRequest);
        assertEquals(50, seats.size());
        System.out.println("✓ Step 3: Created " + seats.size() + " seats for theatre");

        // Step 4: Retrieve seats by theatre
        final var retrievedSeats = seatService.getSeatsByTheatre(theatre.id());
        assertEquals(50, retrievedSeats.size());
        System.out.println("✓ Step 4: Retrieved " + retrievedSeats.size() + " seats for theatre");

        // Step 5: Verify seat details
        final var seatA1 = retrievedSeats.stream()
                .filter(s -> s.rowLabel().equals("A") && s.seatNumber() == 1)
                .findFirst();
        assertTrue(seatA1.isPresent());
        assertEquals("A-1", seatA1.get().label());
        System.out.println("✓ Step 5: Seat details verified - Seat label: " + seatA1.get().label());

        // Step 6: Verify theatre-seat relationship in database
        assertTrue(retrievedSeats.stream().allMatch(s -> s.theatreId().equals(theatre.id())));
        System.out.println("✓ Step 6: Theatre-Seat relationship verified in H2 database");
    }

    @Test
    @DisplayName("Should update theatre and verify changes in H2 database")
    void testUpdateTheatreInDatabase() {
        // Arrange
        final TheatreDto theatre = theatreService.createTheatre(new CreateTheatreRequest(
                "Crown Mumbai", "Mumbai", "100 Broadway", 400, "crown@example.com"));

        // Act - Retrieve and update (simulating service update)
        final var retrieved = theatreRepository.findById(theatre.id());
        assertTrue(retrieved.isPresent());
        retrieved.get().setTotalCapacity(500);
        retrieved.get().setName("Crown Mumbai Premium");
        theatreRepository.save(retrieved.get());

        // Assert
        final var updated = theatreRepository.findById(theatre.id());
        assertTrue(updated.isPresent());
        assertEquals("Crown Mumbai Premium", updated.get().getName());
        assertEquals(500, updated.get().getTotalCapacity());
        System.out.println("✓ Test: Theatre updated in H2 database");
        System.out.println("  - New name: " + updated.get().getName());
        System.out.println("  - New capacity: " + updated.get().getTotalCapacity());
    }
}

