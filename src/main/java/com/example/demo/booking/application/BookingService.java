package com.example.demo.booking.application;

import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import com.example.demo.booking.application.pricing.PricingService;
import com.example.demo.booking.application.pricing.PricingService.PricingResult;
import com.example.demo.booking.domain.Booking;
import com.example.demo.booking.domain.BookingRepository;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentGateway;
import com.example.demo.booking.domain.PaymentResult;
import com.example.demo.show.application.ShowService;
import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowSeat;
import com.example.demo.show.domain.ShowSeatRepository;
import com.example.demo.show.domain.ShowSeatStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * WRITE SCENARIO 1: Book tickets by selecting specific seats.
 * WRITE SCENARIO 3: Bulk booking and cancellation.
 *
 * Concurrency: Uses pessimistic locking (SELECT FOR UPDATE) on ShowSeat rows
 * to prevent two users from booking the same seat simultaneously.
 *
 * Design Patterns:
 *   - Strategy Pattern: Discount rules via {@link com.example.demo.booking.domain.DiscountStrategy}
 *   - Builder Pattern:  {@link Booking.Builder} for constructing Booking objects
 *   - Factory Pattern:  {@link PaymentGatewayFactory} for payment gateway selection
 */
@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowService showService;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentGatewayFactory paymentGatewayFactory;
    private final PricingService pricingService;

    public BookingService(final BookingRepository bookingRepository, final ShowService showService,
                          final ShowSeatRepository showSeatRepository,
                          final PaymentGatewayFactory paymentGatewayFactory,
                          final PricingService pricingService) {
        this.bookingRepository = bookingRepository;
        this.showService = showService;
        this.showSeatRepository = showSeatRepository;
        this.paymentGatewayFactory = paymentGatewayFactory;
        this.pricingService = pricingService;
    }

    /**
     * Book specific seats for a show. Uses pessimistic locking to prevent double-booking.
     */
    public BookingDto createBooking(final CreateBookingRequest request) {
        final Show show = showService.findShowOrThrow(request.showId());

        // Lock the requested seats (SELECT FOR UPDATE) — blocks other transactions
        final List<ShowSeat> lockedSeats = showSeatRepository.findByShowIdAndSeatIdInForUpdate(
                request.showId(), request.seatIds());

        // Validate all requested seats exist in the show
        if (lockedSeats.size() != request.seatIds().size()) {
            throw new IllegalStateException("Some seats are not valid for show: " + request.showId());
        }

        // Validate all seats are still AVAILABLE
        for (final ShowSeat seat : lockedSeats) {
            if (seat.getStatus() == ShowSeatStatus.BOOKED) {
                throw new IllegalStateException("Seat " + seat.getSeatId()
                        + " is already booked for show " + request.showId());
            }
        }

        final int numberOfSeats = request.seatIds().size();

        // Strategy Pattern — PricingService evaluates all DiscountStrategy beans
        final PricingResult pricing = pricingService.calculatePrice(show, request.customerId(), numberOfSeats);

        // Builder Pattern — construct Booking via fluent builder
        final Booking booking = Booking.builder()
                .showId(show.getId())
                .movieId(show.getMovieId())
                .customerId(request.customerId())
                .numberOfSeats(numberOfSeats)
                .seatIds(request.seatIds())
                .pricePerSeat(show.getPricePerSeat())
                .discountAmount(pricing.discountAmount())
                .totalPrice(pricing.finalPrice())
                .status(BookingStatus.CONFIRMED)
                .bookedAt(LocalDateTime.now())
                .paymentType(request.paymentType())
                .build();

        Booking saved = bookingRepository.save(booking);

        // Factory Pattern — process payment via the appropriate gateway
        final PaymentGateway gateway = paymentGatewayFactory.getPaymentGateway(request.paymentType());
        final PaymentResult paymentResult = gateway.processPayment(saved.getId(), pricing.finalPrice());

        if (!paymentResult.success()) {
            // Payment failed — update status and release locked seats
            saved.setStatus(BookingStatus.PAYMENT_FAILED);
            saved = bookingRepository.save(saved);
            return BookingDto.from(saved);
        }

        // Payment successful — store transaction ID and mark seats as BOOKED
        saved.setTransactionId(paymentResult.transactionId());
        saved = bookingRepository.save(saved);

        for (ShowSeat seat : lockedSeats) {
            seat.book(saved.getId());
            showSeatRepository.save(seat);
        }

        return BookingDto.from(saved);
    }

    public List<BookingDto> createBulkBookings(List<CreateBookingRequest> requests) {
        List<BookingDto> results = new ArrayList<>();
        for (CreateBookingRequest req : requests) results.add(createBooking(req));
        return results;
    }

    /**
     * Cancel a booking and release the seats back to AVAILABLE.
     */
    public BookingDto cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + id));
        booking.cancel();

        // Release seats
        List<ShowSeat> bookedSeats = showSeatRepository.findByBookingId(id);
        for (ShowSeat seat : bookedSeats) {
            seat.release();
            showSeatRepository.save(seat);
        }

        return BookingDto.from(bookingRepository.save(booking));
    }

    public List<BookingDto> cancelBulkBookings(List<Long> bookingIds) {
        List<BookingDto> results = new ArrayList<>();
        for (Long id : bookingIds) results.add(cancelBooking(id));
        return results;
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getAllBookings() {
        return bookingRepository.findAll().stream().map(BookingDto::from).toList();
    }

    @Transactional(readOnly = true)
    public BookingDto getBookingById(Long id) {
        return bookingRepository.findById(id).map(BookingDto::from)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerId(customerId).stream().map(BookingDto::from).toList();
    }
}
