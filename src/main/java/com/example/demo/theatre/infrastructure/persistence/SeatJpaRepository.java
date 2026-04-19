package com.example.demo.theatre.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

interface SeatJpaRepository extends JpaRepository<SeatJpaEntity, Long> {
    List<SeatJpaEntity> findByTheatreId(Long theatreId);
    List<SeatJpaEntity> findByIdIn(List<Long> ids);
}
