package com.example.demo.booking.application;

import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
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
 * Discount rules:
 *   - AFTERNOON show → 20% off
 *   - Customer's 3rd booking → 50% off (higher wins)
 */
@Service
@Transactional
public class BookingService {

    private static final BigDecimal AFTERNOON_DISCOUNT = new BigDecimal("0.20");
    private static final BigDecimal THIRD_TICKET_DISCOUNT = new BigDecimal("0.50");

    private final BookingRepository bookingRepository;
    private final ShowService showService;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentGatewayFactory paymentGatewayFactory;

    public BookingService(final BookingRepository bookingRepository, final ShowService showService,
                          final ShowSeatRepository showSeatRepository,
                          final PaymentGatewayFactory paymentGatewayFactory) {
        this.bookingRepository = bookingRepository;
        this.showService = showService;
        this.showSeatRepository = showSeatRepository;
        this.paymentGatewayFactory = paymentGatewayFactory;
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
        final PricingResult pricing = calculatePrice(show, request.customerId(), numberOfSeats);

        // Create booking first to get the ID
        final Booking booking = new Booking(null, show.getId(), show.getMovieId(), request.customerId(),
                numberOfSeats, request.seatIds(), show.getPricePerSeat(), pricing.discountAmount(),
                pricing.finalPrice(), BookingStatus.CONFIRMED, LocalDateTime.now(),
                request.paymentType(), null);
        Booking saved = bookingRepository.save(booking);

        // Process payment via the appropriate gateway (Factory Pattern)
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

    private PricingResult calculatePrice(Show show, Long customerId, int numberOfSeats) {
        BigDecimal baseTotal = show.getPricePerSeat().multiply(BigDecimal.valueOf(numberOfSeats));
        BigDecimal discountRate = BigDecimal.ZERO;

        if (show.getShowTime().isAfternoon()) discountRate = AFTERNOON_DISCOUNT;

        long confirmedBookings = bookingRepository.findByCustomerId(customerId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        if (confirmedBookings == 2) discountRate = THIRD_TICKET_DISCOUNT; // 50% beats 20%

        BigDecimal discountAmount = baseTotal.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        return new PricingResult(discountAmount, baseTotal.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP));
    }

    private record PricingResult(BigDecimal discountAmount, BigDecimal finalPrice) {}
}
