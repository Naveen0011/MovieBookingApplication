package com.example.demo.booking.presentation;

import com.example.demo.booking.application.BookingService;
import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "🎟️ Bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Operation(summary = "List all bookings", description = "Returns all bookings in the system.")
    @ApiResponse(responseCode = "200", description = "List of all bookings",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BookingDto.class))))
    @GetMapping
    public List<BookingDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @Operation(summary = "Get booking by ID", description = "Returns a single booking by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking found",
                    content = @Content(schema = @Schema(implementation = BookingDto.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content)
    })
    @GetMapping("/{id}")
    public BookingDto getBooking(
            @Parameter(description = "Booking ID", example = "1") @PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @Operation(summary = "Get bookings by customer", description = "Returns all bookings for a specific customer.")
    @ApiResponse(responseCode = "200", description = "List of bookings for the customer")
    @GetMapping("/customer/{customerId}")
    public List<BookingDto> getBookingsByCustomer(
            @Parameter(description = "Customer ID", example = "1") @PathVariable Long customerId) {
        return bookingService.getBookingsByCustomer(customerId);
    }

    @Operation(
            summary = "Create a new booking",
            description = """
                    Books seats for a show. The system will:
                    1. Validate seat availability (pessimistic lock)
                    2. Calculate price with applicable discounts (afternoon 20%, 3rd booking 50%)
                    3. Process payment via the selected gateway (CARD/UPI)
                    4. Mark seats as BOOKED and return the confirmed booking"""
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Booking created successfully",
                    content = @Content(schema = @Schema(implementation = BookingDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request or seats already booked", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDto createBooking(@RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

    @Operation(
            summary = "Bulk create bookings",
            description = "Creates multiple bookings in a single request. Each booking is processed independently."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "All bookings created successfully"),
            @ApiResponse(responseCode = "400", description = "One or more bookings failed validation", content = @Content)
    })
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<BookingDto> bulkBooking(@RequestBody List<CreateBookingRequest> requests) {
        return bookingService.createBulkBookings(requests);
    }

    @Operation(
            summary = "Cancel a booking",
            description = "Cancels an existing booking and releases the reserved seats back to AVAILABLE."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking cancelled — seats released",
                    content = @Content(schema = @Schema(implementation = BookingDto.class))),
            @ApiResponse(responseCode = "400", description = "Booking already cancelled", content = @Content),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content)
    })
    @PatchMapping("/{id}/cancel")
    public BookingDto cancelBooking(
            @Parameter(description = "Booking ID to cancel", example = "1") @PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @Operation(
            summary = "Bulk cancel bookings",
            description = "Cancels multiple bookings by their IDs. Each cancellation is processed independently."
    )
    @ApiResponse(responseCode = "200", description = "Bookings cancelled")
    @PostMapping("/bulk-cancel")
    public List<BookingDto> bulkCancel(@RequestBody List<Long> bookingIds) {
        return bookingService.cancelBulkBookings(bookingIds);
    }
}
