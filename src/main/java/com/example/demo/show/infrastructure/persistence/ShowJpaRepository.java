package com.example.demo.show.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
interface ShowJpaRepository extends JpaRepository<ShowJpaEntity, Long> {
    List<ShowJpaEntity> findByMovieIdAndShowDate(Long movieId, LocalDate date);
    List<ShowJpaEntity> findByTheatreIdAndShowDate(Long theatreId, LocalDate date);
    List<ShowJpaEntity> findByMovieIdAndTheatreIdAndShowDate(Long movieId, Long theatreId, LocalDate date);
}
