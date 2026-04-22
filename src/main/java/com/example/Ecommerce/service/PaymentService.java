package com.example.Ecommerce.service;

import com.example.Ecommerce.Exception.AppException;
import com.example.Ecommerce.dto.request.PaymentRequest;
import com.example.Ecommerce.dto.response.PaymentResponse;
import com.example.Ecommerce.entity.Orders;
import com.example.Ecommerce.entity.Payment;
import com.example.Ecommerce.enums.OrderStatus;
import com.example.Ecommerce.enums.PaymentStatus;
import com.example.Ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        Orders order = orderService.findById(request.getOrderId());

        // Edge case: prevent duplicate payment
        if (paymentRepository.existsByOrderId(order.getId())) {
            throw new AppException("Payment already exists for this order", HttpStatus.CONFLICT);
        }

        // Edge case: can only pay for PENDING or CONFIRMED orders
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException("Cannot pay for a cancelled order", HttpStatus.BAD_REQUEST);
        }

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentStatus(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .build();

        return toResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse updateStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));

        // Edge case: can't change a finalized payment
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new AppException("Payment already successful, cannot modify", HttpStatus.BAD_REQUEST);
        }

        payment.setPaymentStatus(status);

        // Auto-confirm order on success
        if (status == PaymentStatus.SUCCESS) {
            Orders order = payment.getOrder();
            order.setStatus(OrderStatus.CONFIRMED);
        }

        return toResponse(paymentRepository.save(payment));
    }

    public PaymentResponse getByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new AppException("Payment not found for order: " + orderId, HttpStatus.NOT_FOUND));
        return toResponse(payment);
    }

    public PaymentResponse getById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .orderId(p.getOrder().getId())
                .amount(p.getAmount())
                .paymentStatus(p.getPaymentStatus())
                .paymentMethod(p.getPaymentMethod())
                .build();
    }
}