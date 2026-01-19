package com.assignment.demo.controller;

import com.assignment.demo.dto.CreateOrderRequest;
import com.assignment.demo.model.Order;
import com.assignment.demo.model.Payment;
import com.assignment.demo.service.OrderService;
import com.assignment.demo.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/orders - Creating order for user: {}", request.getUserId());
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable String orderId) {
        log.info("GET /api/orders/{} - Fetching order", orderId);

        Order order = orderService.getOrder(orderId);
        Payment payment = paymentService.getPaymentByOrderId(orderId);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("userId", order.getUserId());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("createdAt", order.getCreatedAt());
        response.put("items", order.getItems());

        if (payment != null) {
            Map<String, Object> paymentData = new HashMap<>();
            paymentData.put("id", payment.getId());
            paymentData.put("status", payment.getStatus());
            paymentData.put("amount", payment.getAmount());
            paymentData.put("paymentId", payment.getPaymentId());
            response.put("payment", paymentData);
        }

        return ResponseEntity.ok(response);
    }
}
