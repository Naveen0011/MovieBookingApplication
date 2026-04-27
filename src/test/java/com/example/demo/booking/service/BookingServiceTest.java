package com.example.demo.booking.service;

import com.example.demo.booking.application.BookingService;
import com.example.demo.booking.application.PaymentGatewayFactory;
import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import com.example.demo.booking.application.pricing.PricingService;
import com.example.demo.booking.domain.Booking;
import com.example.demo.booking.domain.BookingRepository;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentGateway;
import com.example.demo.booking.domain.PaymentResult;
import com.example.demo.booking.domain.PaymentType;
import com.example.demo.show.application.ShowService;
import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowSeat;
import com.example.demo.show.domain.ShowSeatRepository;
import com.example.demo.show.domain.ShowSeatStatus;
import com.example.demo.show.domain.ShowTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Usecase tests for BookingService.
 * Tests the core business logic of booking tickets.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Booking Service Usecase Tests")
class BookingServiceTest {

    @Mock
    private final BookingRepository bookingRepository;
    @Mock
    private final ShowService showService;
    @Mock
    private final ShowSeatRepository showSeatRepository;
    @Mock
    private final PaymentGatewayFactory paymentGatewayFactory;
    @Mock
    private PaymentGateway paymentGateway;

    private PricingService pricingService;
    private BookingService bookingService;

    public BookingServiceTest() {
        this.bookingRepository = null;
        this.showService = null;
        this.showSeatRepository = null;
        this.paymentGatewayFactory = null;
    }

    @BeforeEach
    void setUp() {
        pricingService = new PricingService(List.of());  // no discount strategies for basic tests
        bookingService = new BookingService(bookingRepository, showService, showSeatRepository,
                paymentGatewayFactory, pricingService);
    }

    @Test
    @DisplayName("Should successfully book seats when all are available")
    void testCreateBookingSuccessfully() {
        // Arrange
        final Long showId = 1L;
        final Long customerId = 1L;
        final List<Long> seatIds = List.of(1L, 2L, 3L);

        final Show mockShow = new Show(showId, 1L, 1L, LocalDate.now().plusDays(5),
                ShowTime.EVENING, 150, 10, new BigDecimal("300.00"), true);

        final List<ShowSeat> mockSeats = List.of(
                new ShowSeat(1L, showId, 1L, ShowSeatStatus.AVAILABLE, null),
                new ShowSeat(2L, showId, 2L, ShowSeatStatus.AVAILABLE, null),
                new ShowSeat(3L, showId, 3L, ShowSeatStatus.AVAILABLE, null)
        );

        final CreateBookingRequest request = new CreateBookingRequest(showId, customerId, seatIds, PaymentType.CARD);

        when(showService.findShowOrThrow(showId)).thenReturn(mockShow);
        when(showSeatRepository.findByShowIdAndSeatIdInForUpdate(showId, seatIds))
                .thenReturn(mockSeats);
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> {
                    final Booking booking = invocation.getArgument(0);
                    booking.setId(1L);
                    return booking;
                });
        when(paymentGatewayFactory.getPaymentGateway(PaymentType.CARD)).thenReturn(paymentGateway);
        when(paymentGateway.processPayment(any(), any())).thenReturn(PaymentResult.successful("CARD-TEST123"));

        // Act
        final BookingDto result = bookingService.createBooking(request);

        // Assert
        assertNotNull(result);
        assertEquals(customerId, result.customerId());
        assertEquals(seatIds.size(), result.numberOfSeats());
        assertEquals(BookingStatus.CONFIRMED, result.status());
        verify(bookingRepository, atLeastOnce()).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should throw exception when seat is already booked")
    void testCreateBookingFailsWhenSeatAlreadyBooked() {
        // Arrange
        final Long showId = 1L;
        final Long customerId = 1L;
        final List<Long> seatIds = List.of(1L, 2L);

        final Show mockShow = new Show(showId, 1L, 1L, LocalDate.now().plusDays(5),
                ShowTime.EVENING, 150, 10, new BigDecimal("300.00"), true);

        final List<ShowSeat> mockSeats = List.of(
                new ShowSeat(1L, showId, 1L, ShowSeatStatus.AVAILABLE, null),
                new ShowSeat(2L, showId, 2L, ShowSeatStatus.BOOKED, 999L)  // Already booked
        );

        final CreateBookingRequest request = new CreateBookingRequest(showId, customerId, seatIds, PaymentType.UPI);

        when(showService.findShowOrThrow(showId)).thenReturn(mockShow);
        when(showSeatRepository.findByShowIdAndSeatIdInForUpdate(showId, seatIds))
                .thenReturn(mockSeats);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> bookingService.createBooking(request));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("Should cancel booking and release seats")
    void testCancelBookingSuccessfully() {
        // Arrange
        final Long bookingId = 1L;
        final Booking mockBooking = Booking.builder()
                .id(bookingId).showId(1L).movieId(1L).customerId(1L).numberOfSeats(2)
                .seatIds(List.of(1L, 2L)).pricePerSeat(new BigDecimal("300.00"))
                .discountAmount(BigDecimal.ZERO).totalPrice(new BigDecimal("600.00"))
                .status(BookingStatus.CONFIRMED).bookedAt(LocalDateTime.now())
                .build();

        final List<ShowSeat> bookedSeats = List.of(
                new ShowSeat(1L, 1L, 1L, ShowSeatStatus.BOOKED, bookingId),
                new ShowSeat(2L, 1L, 2L, ShowSeatStatus.BOOKED, bookingId)
        );

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(mockBooking));
        when(showSeatRepository.findByBookingId(bookingId))
                .thenReturn(bookedSeats);
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final BookingDto result = bookingService.cancelBooking(bookingId);

        // Assert
        assertNotNull(result);
        assertEquals(BookingStatus.CANCELLED, result.status());
        verify(showSeatRepository, times(2)).save(any(ShowSeat.class));
    }

    @Test
    @DisplayName("Should retrieve all bookings for a customer")
    void testGetBookingsByCustomer() {
        // Arrange
        final Long customerId = 1L;
        final List<Booking> mockBookings = List.of(
                Booking.builder()
                        .id(1L).showId(1L).movieId(1L).customerId(customerId).numberOfSeats(2)
                        .seatIds(List.of(1L, 2L)).pricePerSeat(new BigDecimal("300.00"))
                        .discountAmount(BigDecimal.ZERO).totalPrice(new BigDecimal("600.00"))
                        .status(BookingStatus.CONFIRMED).bookedAt(LocalDateTime.now())
                        .build()
        );

        when(bookingRepository.findByCustomerId(customerId))
                .thenReturn(mockBookings);

        // Act
        final List<BookingDto> result = bookingService.getBookingsByCustomer(customerId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(customerId, result.get(0).customerId());
    }

    @Test
    @DisplayName("Should return PAYMENT_FAILED when payment gateway fails")
    void testCreateBookingPaymentFailed() {
        // Arrange
        final Long showId = 1L;
        final Long customerId = 1L;
        final List<Long> seatIds = List.of(1L, 2L);

        final Show mockShow = new Show(showId, 1L, 1L, LocalDate.now().plusDays(5),
                ShowTime.EVENING, 150, 10, new BigDecimal("300.00"), true);

        final List<ShowSeat> mockSeats = List.of(
                new ShowSeat(1L, showId, 1L, ShowSeatStatus.AVAILABLE, null),
                new ShowSeat(2L, showId, 2L, ShowSeatStatus.AVAILABLE, null)
        );

        final CreateBookingRequest request = new CreateBookingRequest(showId, customerId, seatIds, PaymentType.UPI);

        when(showService.findShowOrThrow(showId)).thenReturn(mockShow);
        when(showSeatRepository.findByShowIdAndSeatIdInForUpdate(showId, seatIds)).thenReturn(mockSeats);
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> {
                    final Booking booking = invocation.getArgument(0);
                    if (booking.getId() == null) booking.setId(1L);
                    return booking;
                });
        when(paymentGatewayFactory.getPaymentGateway(PaymentType.UPI)).thenReturn(paymentGateway);
        when(paymentGateway.processPayment(any(), any())).thenReturn(PaymentResult.failed("Insufficient funds"));

        // Act
        final BookingDto result = bookingService.createBooking(request);

        // Assert
        assertNotNull(result);
        assertEquals(BookingStatus.PAYMENT_FAILED, result.status());
        assertNull(result.transactionId());
        verify(showSeatRepository, never()).save(any(ShowSeat.class)); // Seats should NOT be booked
    }
}
