package com.example.Ecommerce.dto.response;


import com.example.Ecommerce.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private BigDecimal amount;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
}