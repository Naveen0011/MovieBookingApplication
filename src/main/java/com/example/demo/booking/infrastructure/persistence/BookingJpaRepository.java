package com.example.demo.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface BookingJpaRepository extends JpaRepository<BookingJpaEntity, Long> {
    List<BookingJpaEntity> findByCustomerId(Long customerId);
}

