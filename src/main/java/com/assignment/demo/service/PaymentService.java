package com.assignment.demo.service;

import com.assignment.demo.dto.PaymentRequest;
import com.assignment.demo.dto.PaymentWebhookRequest;
import com.assignment.demo.exception.ResourceNotFoundException;
import com.assignment.demo.model.Order;
import com.assignment.demo.model.Payment;
import com.assignment.demo.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate;

    @Value("${mock.payment.service.url:http://localhost:8081}")
    private String mockPaymentServiceUrl;

    public Payment createPayment(PaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderId());

        // Validate order exists and is in CREATED status
        Order order = orderService.getOrder(request.getOrderId());

        if (!"CREATED".equals(order.getStatus())) {
            throw new IllegalStateException("Order is not in CREATED status. Current status: " + order.getStatus());
        }

        // Create payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_mock_" + System.currentTimeMillis());
        payment.setCreatedAt(Instant.now());

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created with ID: {}, Payment ID: {}", savedPayment.getId(), savedPayment.getPaymentId());

        // Call mock payment service
        try {
            Map<String, Object> paymentData = new HashMap<>();
            paymentData.put("orderId", request.getOrderId());
            paymentData.put("amount", request.getAmount());
            paymentData.put("paymentId", savedPayment.getPaymentId());

            String url = mockPaymentServiceUrl + "/payments/process";
            log.info("Calling mock payment service: {}", url);

            restTemplate.postForObject(url, paymentData, Map.class);
        } catch (Exception e) {
            log.error("Error calling mock payment service: {}", e.getMessage());
            // Don't fail the request - webhook might still come
        }

        return savedPayment;
    }

    public void processWebhook(PaymentWebhookRequest request) {
        log.info("Processing payment webhook - Order: {}, Payment: {}, Status: {}",
                request.getOrderId(), request.getPaymentId(), request.getStatus());

        // Find payment by order ID
        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Payment not found for order: " + request.getOrderId()));

        // Update payment status
        payment.setStatus(request.getStatus());
        paymentRepository.save(payment);

        // Update order status based on payment status
        String orderStatus;
        if ("SUCCESS".equals(request.getStatus())) {
            orderStatus = "PAID";
        } else if ("FAILED".equals(request.getStatus())) {
            orderStatus = "FAILED";
        } else {
            orderStatus = "CREATED"; // Keep as CREATED for unknown statuses
        }

        orderService.updateOrderStatus(request.getOrderId(), orderStatus);

        log.info("Webhook processed successfully. Order status: {}, Payment status: {}",
                orderStatus, request.getStatus());
    }

    public Payment getPaymentByOrderId(String orderId) {
        log.info("Fetching payment for order: {}", orderId);
        return paymentRepository.findByOrderId(orderId)
                .orElse(null);
    }
}
