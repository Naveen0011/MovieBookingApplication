package com.example.demo.theatre.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
interface TheatreJpaRepository extends JpaRepository<TheatreJpaEntity, Long> {
    List<TheatreJpaEntity> findByCity(String city);
}
