package com.example.demo.booking.controller;

import com.example.demo.booking.application.BookingService;
import com.example.demo.booking.application.dto.BookingDto;
import com.example.demo.booking.application.dto.CreateBookingRequest;
import com.example.demo.booking.domain.BookingStatus;
import com.example.demo.booking.domain.PaymentType;
import com.example.demo.booking.presentation.BookingController;
import com.example.demo.security.application.AppUserDetailsService;
import com.example.demo.security.application.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MVC tests for BookingController.
 * Tests REST endpoint behavior and HTTP protocol compliance.
 */
@WebMvcTest(BookingController.class)
@DisplayName("Booking Controller MVC Tests")
@WithMockUser(roles = "USER")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;


    @MockitoBean
    private AppUserDetailsService appUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("POST /api/bookings should return 201 Created with booking data")
    void testCreateBooking() throws Exception {
        // Arrange
        final CreateBookingRequest request = new CreateBookingRequest(1L, 1L, List.of(1L, 2L), PaymentType.CARD);
        final BookingDto mockResponse = new BookingDto(1L, 1L, 1L, 1L, 2, List.of(1L, 2L),
                new BigDecimal("300.00"), BigDecimal.ZERO, new BigDecimal("600.00"),
                BookingStatus.CONFIRMED, LocalDateTime.now(), PaymentType.CARD, "CARD-TEST123");

        when(bookingService.createBooking(any(CreateBookingRequest.class)))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.numberOfSeats").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("GET /api/bookings/{id} should return booking details")
    void testGetBooking() throws Exception {
        // Arrange
        final Long bookingId = 1L;
        final BookingDto mockResponse = new BookingDto(bookingId, 1L, 1L, 1L, 2, List.of(1L, 2L),
                new BigDecimal("300.00"), BigDecimal.ZERO, new BigDecimal("600.00"),
                BookingStatus.CONFIRMED, LocalDateTime.now(), PaymentType.CARD, "CARD-TEST123");

        when(bookingService.getBookingById(bookingId))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/{id}", bookingId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("GET /api/bookings/customer/{customerId} should return customer bookings")
    void testGetBookingsByCustomer() throws Exception {
        // Arrange
        final Long customerId = 1L;
        final List<BookingDto> mockResponse = List.of(
                new BookingDto(1L, 1L, 1L, customerId, 2, List.of(1L, 2L),
                        new BigDecimal("300.00"), BigDecimal.ZERO, new BigDecimal("600.00"),
                        BookingStatus.CONFIRMED, LocalDateTime.now(), PaymentType.CARD, "CARD-TEST123")
        );

        when(bookingService.getBookingsByCustomer(customerId))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(get("/api/bookings/customer/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerId").value(customerId))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("PATCH /api/bookings/{id}/cancel should cancel booking")
    void testCancelBooking() throws Exception {
        // Arrange
        final Long bookingId = 1L;
        final BookingDto mockResponse = new BookingDto(bookingId, 1L, 1L, 1L, 2, List.of(1L, 2L),
                new BigDecimal("300.00"), BigDecimal.ZERO, new BigDecimal("600.00"),
                BookingStatus.CANCELLED, LocalDateTime.now(), PaymentType.CARD, "CARD-TEST123");

        when(bookingService.cancelBooking(bookingId))
                .thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(patch("/api/bookings/{id}/cancel", bookingId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}

