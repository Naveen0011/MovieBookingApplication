package com.example.demo.show.application.dto;
import com.example.demo.show.domain.ShowTime;
import java.math.BigDecimal;
import java.time.LocalDate;
public record CreateShowRequest(Long theatreId, Long movieId, LocalDate showDate,
                                ShowTime showTime, int totalSeats, BigDecimal pricePerSeat) {}
