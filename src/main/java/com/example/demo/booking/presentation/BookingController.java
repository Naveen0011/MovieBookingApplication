package com.example.demo.booking.presentation;

import com.example.demo.booking.application.BookingService;
import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public BookingDto getBooking(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<BookingDto> getBookingsByCustomer(@PathVariable Long customerId) {
        return bookingService.getBookingsByCustomer(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDto createBooking(@RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<BookingDto> bulkBooking(@RequestBody List<CreateBookingRequest> requests) {
        return bookingService.createBulkBookings(requests);
    }

    @PatchMapping("/{id}/cancel")
    public BookingDto cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @PostMapping("/bulk-cancel")
    public List<BookingDto> bulkCancel(@RequestBody List<Long> bookingIds) {
        return bookingService.cancelBulkBookings(bookingIds);
    }
}
