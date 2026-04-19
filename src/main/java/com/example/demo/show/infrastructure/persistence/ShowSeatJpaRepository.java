package com.example.demo.show.infrastructure.persistence;
import com.example.demo.show.domain.ShowSeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
interface ShowSeatJpaRepository extends JpaRepository<ShowSeatJpaEntity, Long> {
    List<ShowSeatJpaEntity> findByShowId(Long showId);
    /**
     * Pessimistic write lock - SELECT FOR UPDATE.
     * Prevents two concurrent transactions from booking the same seat.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeatJpaEntity ss WHERE ss.showId = :showId AND ss.seatId IN :seatIds")
    List<ShowSeatJpaEntity> findByShowIdAndSeatIdInForUpdate(@Param("showId") Long showId,
                                                              @Param("seatIds") List<Long> seatIds);
    List<ShowSeatJpaEntity> findByBookingId(Long bookingId);
    long countByShowIdAndStatus(Long showId, ShowSeatStatus status);
}
