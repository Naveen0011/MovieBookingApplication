package com.example.demo.customer.application;

import com.example.demo.customer.application.dto.CreateCustomerRequest;
import com.example.demo.customer.application.dto.CustomerDto;
import com.example.demo.customer.domain.Customer;
import com.example.demo.customer.domain.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerDto createCustomer(CreateCustomerRequest request) {
        Customer customer = new Customer(null, request.name(), request.email(), request.phone());
        return CustomerDto.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream().map(CustomerDto::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long id) {
        return customerRepository.findById(id)
                .map(CustomerDto::from)
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id: " + id));
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}

