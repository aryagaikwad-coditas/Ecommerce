package com.example.Ecommerce.dto.response;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
}