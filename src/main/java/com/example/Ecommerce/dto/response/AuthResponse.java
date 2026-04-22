package com.example.Ecommerce.dto.response;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor
public class AuthResponse {
    private String token;
    private String role;
    private String email;
}
