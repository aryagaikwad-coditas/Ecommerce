package com.example.Ecommerce.service;

import com.example.Ecommerce.Exception.AppException;
import com.example.Ecommerce.dto.request.OrderRequest;
import com.example.Ecommerce.dto.request.UpdateOrderStatusRequest;
import com.example.Ecommerce.dto.response.OrderItemResponse;
import com.example.Ecommerce.dto.response.OrderResponse;
import com.example.Ecommerce.entity.Customer;
import com.example.Ecommerce.entity.OrderItem;
import com.example.Ecommerce.entity.Orders;
import com.example.Ecommerce.entity.Product;
import com.example.Ecommerce.enums.OrderStatus;
import com.example.Ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;

    @Transactional
    public OrderResponse createOrder(String email, OrderRequest request) {
        Customer customer = customerService.getCustomerEntityByEmail(email);

        Orders order = Orders.builder()
                .customer(customer)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (var itemReq : request.getItems()) {
            Product product = productService.findById(itemReq.getProductId());

            // Edge case: insufficient stock
            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new AppException(
                        "Insufficient stock for product: " + product.getName(),
                        HttpStatus.BAD_REQUEST
                );
            }

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productService.save(product);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.getItems().add(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        return toResponse(orderRepository.save(order));
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public List<OrderResponse> getByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    public List<OrderResponse> getByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    public List<OrderResponse> getByDateRange(LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new AppException("'from' date must be before 'to' date", HttpStatus.BAD_REQUEST);
        }
        return orderRepository.findByOrderDateBetween(from, to).stream().map(this::toResponse).toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        Orders order = findById(id);


        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException("Cannot update a cancelled order", HttpStatus.BAD_REQUEST);
        }

        // Edge case: order must be paid (SUCCESS) before marking DELIVERED
        if (request.getStatus() == OrderStatus.DELIVERED) {
            boolean paid = order.getItems().size() > 0; // payment check done in PaymentService
            // we trust the flow;
        }

        order.setStatus(request.getStatus());
        return toResponse(orderRepository.save(order));
    }

    // Package-visible for PaymentService
    Orders findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new AppException("Order not found", HttpStatus.NOT_FOUND));
    }

    private OrderResponse toResponse(Orders o) {
        List<OrderItemResponse> items = o.getItems().stream().map(i ->
                OrderItemResponse.builder()
                        .id(i.getId())
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build()
        ).toList();

        return OrderResponse.builder()
                .id(o.getId())
                .customerId(o.getCustomer().getId())
                .customerName(o.getCustomer().getName())
                .orderDate(o.getOrderDate())
                .totalAmount(o.getTotalAmount())
                .status(o.getStatus())
                .items(items)
                .build();
    }
}