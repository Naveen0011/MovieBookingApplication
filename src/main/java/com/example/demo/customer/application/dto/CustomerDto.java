package com.example.demo.customer.application.dto;

import com.example.demo.customer.domain.Customer;

public record CustomerDto(Long id, String name, String email, String phone) {
    public static CustomerDto from(Customer customer) {
        return new CustomerDto(customer.getId(), customer.getName(),
                customer.getEmail(), customer.getPhone());
    }
}

