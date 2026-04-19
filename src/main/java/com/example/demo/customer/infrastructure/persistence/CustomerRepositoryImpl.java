package com.example.demo.customer.infrastructure.persistence;

import com.example.demo.customer.domain.Customer;
import com.example.demo.customer.domain.CustomerRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class CustomerRepositoryImpl implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;

    CustomerRepositoryImpl(CustomerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Customer save(Customer customer) {
        return toDomain(jpaRepository.save(toEntity(customer)));
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private CustomerJpaEntity toEntity(Customer c) {
        return new CustomerJpaEntity(c.getId(), c.getName(), c.getEmail(), c.getPhone());
    }

    private Customer toDomain(CustomerJpaEntity e) {
        return new Customer(e.getId(), e.getName(), e.getEmail(), e.getPhone());
    }
}

