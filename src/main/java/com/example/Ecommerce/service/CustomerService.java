package com.example.Ecommerce.service;

import com.example.Ecommerce.Exception.AppException;
import com.example.Ecommerce.dto.request.CustomerUpdateRequest;
import com.example.Ecommerce.dto.response.CustomerResponse;
import com.example.Ecommerce.entity.Customer;
import com.example.Ecommerce.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerResponse getByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));
        return toResponse(customer);
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));
        customer.setName(request.getName());
        customer.setPhoneNumber(request.getPhoneNumber());
        return toResponse(customerRepository.save(customer));
    }

    // Helper: entity → DTO
    public CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .email(c.getEmail())
                .phoneNumber(c.getPhoneNumber())
                .build();
    }

    // Helper: get Customer entity by email (used by Order service)
    public Customer getCustomerEntityByEmail(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));
    }
}