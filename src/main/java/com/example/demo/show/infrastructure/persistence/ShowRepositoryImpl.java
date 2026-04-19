package com.example.demo.show.infrastructure.persistence;

import com.example.demo.show.domain.Show;
import com.example.demo.show.domain.ShowRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
class ShowRepositoryImpl implements ShowRepository {

    private final ShowJpaRepository jpa;

    ShowRepositoryImpl(final ShowJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Show save(final Show s) {
        return toDomain(jpa.save(toEntity(s)));
    }

    @Override
    public Optional<Show> findById(final Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Show> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Show> findByMovieIdAndShowDate(final Long mId, final LocalDate d) {
        return jpa.findByMovieIdAndShowDate(mId, d).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Show> findByTheatreIdAndShowDate(final Long tId, final LocalDate d) {
        return jpa.findByTheatreIdAndShowDate(tId, d).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Show> findByMovieIdAndTheatreIdAndShowDate(final Long mId, final Long tId, final LocalDate d) {
        return jpa.findByMovieIdAndTheatreIdAndShowDate(mId, tId, d).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpa.deleteById(id);
    }

    private ShowJpaEntity toEntity(final Show s) {
        return new ShowJpaEntity(s.getId(), s.getTheatreId(), s.getMovieId(), s.getShowDate(), s.getShowTime(),
                s.getTotalSeats(), s.getBookedSeats(), s.getPricePerSeat(), s.isActive());
    }

    private Show toDomain(final ShowJpaEntity e) {
        return new Show(e.getId(), e.getTheatreId(), e.getMovieId(), e.getShowDate(), e.getShowTime(),
                e.getTotalSeats(), e.getBookedSeats(), e.getPricePerSeat(), e.isActive());
    }
}
