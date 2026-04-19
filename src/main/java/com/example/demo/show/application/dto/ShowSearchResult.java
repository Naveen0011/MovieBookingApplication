package com.example.demo.show.application.dto;
import com.example.demo.show.domain.ShowTime;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ShowSearchResult(Long showId, String movieTitle, String movieLanguage, String genre,
                               String theatreName, String city, String address,
                               LocalDate showDate, ShowTime showTime, String showTimeDisplay,
                               int availableSeats, BigDecimal originalPrice,
                               BigDecimal discountedPrice, String discountReason) {}
