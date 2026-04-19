package com.example.demo.theatre.domain;

import java.util.List;
import java.util.Optional;

public interface TheatreRepository {
    Theatre save(Theatre theatre);
    Optional<Theatre> findById(Long id);
    List<Theatre> findAll();
    List<Theatre> findByCity(String city);
    void deleteById(Long id);
}

