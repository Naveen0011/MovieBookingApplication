package com.example.demo.movie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface MovieJpaRepository extends JpaRepository<MovieJpaEntity, Long> {}

