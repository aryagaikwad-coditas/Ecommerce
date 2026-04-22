package com.example.Ecommerce.controller;

import com.example.Ecommerce.dto.request.CustomerUpdateRequest;
import com.example.Ecommerce.dto.request.RegisterRequest;
import com.example.Ecommerce.dto.response.ApiResponse;
import com.example.Ecommerce.dto.response.CustomerResponse;
import com.example.Ecommerce.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // Customer views their own profile
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched",
                customerService.getByEmail(userDetails.getUsername())));
    }

    // Admin can view any customer
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Customer fetched", customerService.getById(id)));
    }

    // Customer updates their own profile
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<CustomerResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Updated successfully", customerService.update(id, request)));
    }
}



































/*
private final CustomerService customerService;

@GetMapping("/me")
public ResponseEntity<ApiResponse<CustomerResponse>> getMyProfile(
        @AuthenticationPrincipal UserDetails userDetails) {
    return ResponseEntity.ok(customerService.getProfile(userDetails.getUsername()));
}

@PutMapping("/me")
public ResponseEntity<ApiResponse<CustomerResponse>> updateMyProfile(
        @AuthenticationPrincipal UserDetails userDetails,
        @Valid @RequestBody RegisterRequest request) {
    return ResponseEntity.ok(customerService.updateProfile(userDetails.getUsername(), request));
}

@GetMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAll() {
    return ResponseEntity.ok(customerService.getAll());
}
}*/