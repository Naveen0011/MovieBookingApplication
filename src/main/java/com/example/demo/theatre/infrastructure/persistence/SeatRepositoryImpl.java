package com.example.demo.theatre.infrastructure.persistence;

import com.example.demo.theatre.domain.Seat;
import com.example.demo.theatre.domain.SeatRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
class SeatRepositoryImpl implements SeatRepository {

    private final SeatJpaRepository jpa;

    SeatRepositoryImpl(final SeatJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Seat save(final Seat s) {
        return toDomain(jpa.save(toEntity(s)));
    }

    @Override
    public List<Seat> saveAll(final List<Seat> seats) {
        return jpa.saveAll(seats.stream().map(this::toEntity).toList()).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Seat> findById(final Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Seat> findByTheatreId(final Long theatreId) {
        return jpa.findByTheatreId(theatreId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Seat> findByIdIn(final List<Long> ids) {
        return jpa.findByIdIn(ids).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpa.deleteById(id);
    }

    private SeatJpaEntity toEntity(final Seat s) {
        return new SeatJpaEntity(s.getId(), s.getTheatreId(), s.getRowLabel(), s.getSeatNumber(),
                s.getSeatType(), s.isActive());
    }

    private Seat toDomain(final SeatJpaEntity e) {
        return new Seat(e.getId(), e.getTheatreId(), e.getRowLabel(), e.getSeatNumber(),
                e.getSeatType(), e.isActive());
    }
}
