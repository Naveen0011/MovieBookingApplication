package com.example.demo.booking.application.dto;

import com.example.demo.booking.domain.PaymentType;

import java.util.List;

public record CreateBookingRequest(Long showId, Long customerId, List<Long> seatIds, PaymentType paymentType) {}
