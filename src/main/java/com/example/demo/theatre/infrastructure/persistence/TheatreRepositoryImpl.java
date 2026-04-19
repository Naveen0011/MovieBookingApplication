package com.example.demo.theatre.infrastructure.persistence;

import com.example.demo.theatre.domain.Theatre;
import com.example.demo.theatre.domain.TheatreRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class TheatreRepositoryImpl implements TheatreRepository {

    private final TheatreJpaRepository jpa;

    TheatreRepositoryImpl(final TheatreJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Theatre save(final Theatre t) {
        return toDomain(jpa.save(toEntity(t)));
    }

    @Override
    public Optional<Theatre> findById(final Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Theatre> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Theatre> findByCity(final String city) {
        return jpa.findByCity(city).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(final Long id) {
        jpa.deleteById(id);
    }

    private TheatreJpaEntity toEntity(final Theatre t) {
        return new TheatreJpaEntity(t.getId(), t.getName(), t.getCity(), t.getAddress(),
                t.getTotalCapacity(), t.getContactEmail(), t.isActive());
    }

    private Theatre toDomain(final TheatreJpaEntity e) {
        return new Theatre(e.getId(), e.getName(), e.getCity(), e.getAddress(),
                e.getTotalCapacity(), e.getContactEmail(), e.isActive());
    }
}
