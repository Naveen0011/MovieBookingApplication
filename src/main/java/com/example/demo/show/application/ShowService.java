package com.example.demo.show.application;

import com.example.demo.movie.application.MovieService;
import com.example.demo.movie.application.dto.MovieDto;
import com.example.demo.show.application.dto.CreateShowRequest;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.application.dto.ShowSearchResult;
import com.example.demo.show.application.dto.ShowSeatDto;
import com.example.demo.show.domain.*;
import com.example.demo.theatre.application.TheatreService;
import com.example.demo.theatre.application.dto.TheatreDto;
import com.example.demo.theatre.application.SeatService;
import com.example.demo.theatre.application.dto.SeatDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Application service for Shows.
 *
 * When a show is created, ShowSeat rows are auto-generated for every active seat
 * in the theatre, all set to AVAILABLE.
 */
@Service
@Transactional
public class ShowService {

    private static final BigDecimal AFTERNOON_DISCOUNT = new BigDecimal("0.20");

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final MovieService movieService;
    private final TheatreService theatreService;
    private final SeatService seatService;

    public ShowService(final ShowRepository showRepository, final ShowSeatRepository showSeatRepository,
                       final MovieService movieService, final TheatreService theatreService,
                       final SeatService seatService) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.movieService = movieService;
        this.theatreService = theatreService;
        this.seatService = seatService;
    }

    // ── WRITE: Theatre partner creates a show ────────────────────────────────

    public ShowDto createShow(final CreateShowRequest request) {
        // Validate movie and theatre exist
        movieService.getMovieById(request.movieId());
        theatreService.getTheatreById(request.theatreId());

        final Show show = new Show(null, request.theatreId(), request.movieId(),
                request.showDate(), request.showTime(), request.totalSeats(),
                0, request.pricePerSeat(), true);
        final Show saved = showRepository.save(show);

        // Auto-generate ShowSeat rows for all active seats in the theatre
        final List<SeatDto> seats = seatService.getSeatsByTheatre(request.theatreId());
        final List<ShowSeat> showSeats = new ArrayList<>();
        for (final SeatDto seat : seats) {
            showSeats.add(new ShowSeat(null, saved.getId(), seat.id(), ShowSeatStatus.AVAILABLE, null));
        }
        if (!showSeats.isEmpty()) {
            showSeatRepository.saveAll(showSeats);
        }

        return ShowDto.from(saved);
    }

    public ShowDto updateSeats(final Long showId, final int totalSeats) {
        final Show show = findShowOrThrow(showId);
        show.setTotalSeats(totalSeats);
        return ShowDto.from(showRepository.save(show));
    }

    public void deleteShow(final Long showId) {
        showRepository.deleteById(showId);
    }

    // ── READ: Show seat availability ─────────────────────────────────────────

    /**
     * Get all seats for a show, with their current status (e.g., AVAILABLE, BOOKED).
     */
    @Transactional(readOnly = true)
    public List<ShowSeatDto> getShowSeats(final Long showId) {
        return showSeatRepository.findByShowId(showId).stream().map(ShowSeatDto::from).toList();
    }

    /**
     * Get all available seats for a show.
     */
    @Transactional(readOnly = true)
    public List<ShowSeatDto> getAvailableSeats(final Long showId) {
        return showSeatRepository.findByShowId(showId).stream()
                .filter(ss -> ss.getStatus() == ShowSeatStatus.AVAILABLE)
                .map(ShowSeatDto::from).toList();
    }

    // ── READ: Browse theatres running a movie in a city on a date ────────────

    /**
     * READ SCENARIO 1:
     * Browse theatres currently running a movie in a city on a chosen date,
     * including show timings. Returns enriched results with discount info.
     */
    @Transactional(readOnly = true)
    public List<ShowSearchResult> browseShows(final Long movieId, final String city, final LocalDate date) {
        final List<Show> shows = showRepository.findByMovieIdAndShowDate(movieId, date);
        final MovieDto movie = movieService.getMovieById(movieId);

        return shows.stream()
                .filter(Show::isActive)
                .map(show -> {
                    final TheatreDto theatre = theatreService.getTheatreById(show.getTheatreId());
                    // Filter by city
                    if (city != null && !theatre.city().equalsIgnoreCase(city)) return null;

                    final long available = showSeatRepository.countByShowIdAndStatus(show.getId(), ShowSeatStatus.AVAILABLE);

                    BigDecimal original = show.getPricePerSeat();
                    BigDecimal discounted = original;
                    String discountReason = "No discount";

                    // Apply 20% afternoon discount
                    if (show.getShowTime().isAfternoon()) {
                        discounted = original.multiply(BigDecimal.ONE.subtract(AFTERNOON_DISCOUNT))
                                .setScale(2, RoundingMode.HALF_UP);
                        discountReason = "20% Afternoon Show Discount";
                    }

                    return new ShowSearchResult(
                            show.getId(), movie.title(), movie.language(), movie.genre(),
                            theatre.name(), theatre.city(), theatre.address(),
                            show.getShowDate(), show.getShowTime(), show.getShowTime().getTime(),
                            (int) available, original, discounted, discountReason
                    );
                })
                .filter(r -> r != null)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShowDto getShowById(final Long id) {
        return ShowDto.from(findShowOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<ShowDto> getShowsByTheatreAndDate(final Long theatreId, final LocalDate date) {
        return showRepository.findByTheatreIdAndShowDate(theatreId, date)
                .stream().map(ShowDto::from).toList();
    }

    // ── Internal ─────────────────────────────────────────────────────────────

    public Show findShowOrThrow(final Long id) {
        return showRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Show not found: " + id));
    }
}

