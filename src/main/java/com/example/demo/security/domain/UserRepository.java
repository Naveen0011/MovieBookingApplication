package com.example.demo.security.domain;

import java.util.Optional;

/**
 * Port — persistence contract for the User domain.
 */
public interface UserRepository {
    User save(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}

