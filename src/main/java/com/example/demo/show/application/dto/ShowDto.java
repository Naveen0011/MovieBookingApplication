package com.example.demo.show.application.dto;
import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowTime;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ShowDto(Long id, Long theatreId, Long movieId, LocalDate showDate, ShowTime showTime,
                      int totalSeats, int bookedSeats, int availableSeats, BigDecimal pricePerSeat, boolean active) {
    public static ShowDto from(Show s) {
        return new ShowDto(s.getId(), s.getTheatreId(), s.getMovieId(), s.getShowDate(), s.getShowTime(),
                s.getTotalSeats(), s.getBookedSeats(), s.getAvailableSeats(), s.getPricePerSeat(), s.isActive());
    }
}
