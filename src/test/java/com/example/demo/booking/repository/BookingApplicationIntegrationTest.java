package com.example.demo.booking.repository;

import com.example.demo.booking.application.BookingService;
import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import com.example.demo.booking.domain.BookingRepository;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentType;
import com.example.demo.movie.application.MovieService;
import com.example.demo.movie.application.dto.CreateMovieRequest;
import com.example.demo.movie.application.dto.MovieDto;
import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.domain.ShowTime;
import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.CreateTheatreRequest;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.dto.CreateSeatsRequest;
import com.example.demo.theatre.application.dto.SeatDto;
import com.example.demo.theatre.domain.SeatType;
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
 * Full @SpringBootTest Integration Tests.
 * Tests complete end-to-end workflows with full Spring context and H2 database.
 * Tests multi-module flows: Theatre → Seats → Show → Booking
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Complete Application Integration Tests with @SpringBootTest")
class BookingApplicationIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ShowService showService;

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private BookingRepository bookingRepository;

    private TheatreDto theatreDto;
    private ShowDto showDto;
    private List<Long> seatIds;
    private List<Long> allSeatIds;

    @BeforeEach
    void setUp() {
        // Step 1: Create a theatre
        final CreateTheatreRequest theatreRequest = new CreateTheatreRequest(
                "PVR Mumbai", "Mumbai", "123 Main St, Mumbai 400001", 500, "pvr@example.com");
        theatreDto = theatreService.createTheatre(theatreRequest);
        assertNotNull(theatreDto.id(), "Theatre should be created");
        System.out.println("✓ Setup: Theatre created with ID: " + theatreDto.id());

        // Step 2: Create seats for the theatre
        final CreateSeatsRequest seatsRequest = new CreateSeatsRequest(
                theatreDto.id(),
                List.of("A", "B", "C"),  // 3 rows
                5,  // 5 seats per row = 15 seats total
                SeatType.REGULAR
        );
        List<SeatDto> createdSeats = seatService.createSeats(seatsRequest);
        System.out.println("✓ Setup: Seats created for theatre");

        // Step 3: Create a movie
        final MovieDto movie = movieService.createMovie(new CreateMovieRequest(
                "Inception", "Sci-Fi", "English", "A mind-bending thriller",
                new BigDecimal("300.00"), 500));
        System.out.println("✓ Setup: Movie created with ID: " + movie.id());

        // Step 4: Create a show
        final CreateShowRequest showRequest = new CreateShowRequest(
                theatreDto.id(),  // theatreId
                movie.id(),  // movieId
                LocalDate.now().plusDays(5),  // showDate
                ShowTime.EVENING,
                150,  // totalSeats
                new BigDecimal("300.00")  // pricePerSeat
        );
        showDto = showService.createShow(showRequest);
        assertNotNull(showDto.id(), "Show should be created");
        System.out.println("✓ Setup: Show created with ID: " + showDto.id());

        // Get seat IDs for booking (use actual IDs from created seats)
        allSeatIds = createdSeats.stream().map(SeatDto::id).toList();
        seatIds = allSeatIds.subList(0, 3);
    }

    @Test
    @DisplayName("Should complete end-to-end booking flow: Theatre → Show → Book")
    void testCompleteBookingFlow() {
        // Arrange
        final CreateBookingRequest bookingRequest = new CreateBookingRequest(
                showDto.id(), 1L, seatIds, PaymentType.CARD);

        // Act
        final BookingDto booking = bookingService.createBooking(bookingRequest);

        // Assert
        assertNotNull(booking.id(), "Booking should be created");
        assertEquals(1L, booking.customerId());
        assertEquals(3, booking.numberOfSeats());
        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertTrue(booking.totalPrice().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("✓ Test: Booking completed successfully with ID: " + booking.id());
        System.out.println("  - Total Price: " + booking.totalPrice());
        System.out.println("  - Seats Booked: " + booking.numberOfSeats());
    }

    @Test
    @DisplayName("Should verify booking is persisted in H2 database")
    void testBookingPersistenceInDatabase() {
        // Arrange
        final CreateBookingRequest bookingRequest = new CreateBookingRequest(
                showDto.id(), 1L, seatIds, PaymentType.CARD);

        // Act
        final BookingDto booking = bookingService.createBooking(bookingRequest);
        final var retrievedBooking = bookingRepository.findById(booking.id());

        // Assert
        assertTrue(retrievedBooking.isPresent(), "Booking should be persisted in database");
        assertEquals(booking.id(), retrievedBooking.get().getId());
        assertEquals(1L, retrievedBooking.get().getCustomerId());
        assertEquals(BookingStatus.CONFIRMED, retrievedBooking.get().getStatus());
        System.out.println("✓ Test: Booking verified in H2 database with ID: " + retrievedBooking.get().getId());
    }

    @Test
    @DisplayName("Should retrieve all bookings for a customer from H2 database")
    void testRetrieveCustomerBookings() {
        // Arrange
        final long customerId = 1L;
        final CreateBookingRequest bookingRequest1 = new CreateBookingRequest(
                showDto.id(), customerId, allSeatIds.subList(0, 2), PaymentType.CARD);
        final CreateBookingRequest bookingRequest2 = new CreateBookingRequest(
                showDto.id(), customerId, allSeatIds.subList(3, 5), PaymentType.CARD);

        // Act
        bookingService.createBooking(bookingRequest1);
        bookingService.createBooking(bookingRequest2);
        final var customerBookings = bookingService.getBookingsByCustomer(customerId);

        // Assert
        assertEquals(2, customerBookings.size(), "Customer should have 2 bookings");
        assertTrue(customerBookings.stream().allMatch(b -> b.customerId() == customerId));
        System.out.println("✓ Test: Retrieved " + customerBookings.size() + " bookings for customer " + customerId);
    }

    @Test
    @DisplayName("Should cancel booking and verify status change in H2 database")
    void testCancelBooking() {
        // Arrange
        final CreateBookingRequest bookingRequest = new CreateBookingRequest(
                showDto.id(), 1L, seatIds, PaymentType.CARD);
        final BookingDto createdBooking = bookingService.createBooking(bookingRequest);
        assertEquals(BookingStatus.CONFIRMED, createdBooking.status());

        // Act
        final BookingDto cancelledBooking = bookingService.cancelBooking(createdBooking.id());

        // Assert
        assertEquals(BookingStatus.CANCELLED, cancelledBooking.status());

        // Verify in database
        final var dbBooking = bookingRepository.findById(createdBooking.id());
        assertTrue(dbBooking.isPresent());
        assertEquals(BookingStatus.CANCELLED, dbBooking.get().getStatus());
        System.out.println("✓ Test: Booking cancelled and verified in database");
    }

    @Test
    @DisplayName("Should retrieve all bookings from H2 database")
    void testRetrieveAllBookings() {
        // Arrange
        bookingService.createBooking(new CreateBookingRequest(showDto.id(), 1L, allSeatIds.subList(0, 2), PaymentType.CARD));
        bookingService.createBooking(new CreateBookingRequest(showDto.id(), 2L, allSeatIds.subList(3, 5), PaymentType.CARD));

        // Act
        final var allBookings = bookingService.getAllBookings();

        // Assert
        assertTrue(allBookings.size() >= 2, "Should have at least 2 bookings");
        System.out.println("✓ Test: Retrieved " + allBookings.size() + " bookings from database");
    }

    @Test
    @DisplayName("Should verify H2 database transactions for booking operations")
    void testBookingDatabaseTransactions() {
        // Act & Assert - Step 1: Create booking
        final CreateBookingRequest bookingRequest = new CreateBookingRequest(
                showDto.id(), 1L, seatIds, PaymentType.CARD);
        final BookingDto booking = bookingService.createBooking(bookingRequest);
        assertNotNull(booking.id());
        System.out.println("✓ Step 1: Booking created - ID: " + booking.id());

        // Act & Assert - Step 2: Retrieve booking
        var retrieved = bookingRepository.findById(booking.id());
        assertTrue(retrieved.isPresent());
        System.out.println("✓ Step 2: Booking retrieved from database");

        // Act & Assert - Step 3: Cancel booking
        final BookingDto cancelled = bookingService.cancelBooking(booking.id());
        assertEquals(BookingStatus.CANCELLED, cancelled.status());
        System.out.println("✓ Step 3: Booking cancelled");

        // Act & Assert - Step 4: Verify cancellation in database
        retrieved = bookingRepository.findById(booking.id());
        assertTrue(retrieved.isPresent());
        assertEquals(BookingStatus.CANCELLED, retrieved.get().getStatus());
        System.out.println("✓ Step 4: Cancellation verified in database");
    }
}

