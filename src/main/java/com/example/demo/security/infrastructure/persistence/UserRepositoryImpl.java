package com.example.demo.security.infrastructure.persistence;

import com.example.demo.security.domain.User;
import com.example.demo.security.domain.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;

    UserRepositoryImpl(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        return toDomain(jpaRepository.save(toEntity(user)));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    private UserJpaEntity toEntity(User u) {
        return new UserJpaEntity(u.getId(), u.getUsername(), u.getEmail(),
                u.getPassword(), u.getRole(), u.isEnabled());
    }

    private User toDomain(UserJpaEntity e) {
        return new User(e.getId(), e.getUsername(), e.getEmail(),
                e.getPassword(), e.getRole(), e.isEnabled());
    }
}

