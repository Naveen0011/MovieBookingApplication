package com.example.demo.show.infrastructure.persistence;

import com.example.demo.show.domain.ShowSeat;
import com.example.demo.show.domain.ShowSeatRepository;
import com.example.demo.show.domain.ShowSeatStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class ShowSeatRepositoryImpl implements ShowSeatRepository {

    private final ShowSeatJpaRepository jpa;

    ShowSeatRepositoryImpl(final ShowSeatJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public ShowSeat save(final ShowSeat s) {
        return toDomain(jpa.save(toEntity(s)));
    }

    @Override
    public List<ShowSeat> saveAll(final List<ShowSeat> list) {
        return jpa.saveAll(list.stream().map(this::toEntity).toList()).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<ShowSeat> findById(final Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<ShowSeat> findByShowId(final Long showId) {
        return jpa.findByShowId(showId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<ShowSeat> findByShowIdAndSeatIdInForUpdate(final Long showId, final List<Long> seatIds) {
        return jpa.findByShowIdAndSeatIdInForUpdate(showId, seatIds).stream().map(this::toDomain).toList();
    }

    @Override
    public List<ShowSeat> findByBookingId(final Long bookingId) {
        return jpa.findByBookingId(bookingId).stream().map(this::toDomain).toList();
    }

    @Override
    public long countByShowIdAndStatus(final Long showId, final ShowSeatStatus status) {
        return jpa.countByShowIdAndStatus(showId, status);
    }

    private ShowSeatJpaEntity toEntity(final ShowSeat s) {
        return new ShowSeatJpaEntity(s.getId(), s.getShowId(), s.getSeatId(), s.getStatus(), s.getBookingId());
    }

    private ShowSeat toDomain(final ShowSeatJpaEntity e) {
        return new ShowSeat(e.getId(), e.getShowId(), e.getSeatId(), e.getStatus(), e.getBookingId());
    }
}
