package com.assignment.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class MockPaymentController {

    private final RestTemplate restTemplate;

    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processPayment(@RequestBody Map<String, Object> paymentData) {
        String orderId = (String) paymentData.get("orderId");
        Double amount = ((Number) paymentData.get("amount")).doubleValue();
        String paymentId = (String) paymentData.get("paymentId");

        log.info("Mock Payment Service - Received payment request for order: {}, amount: {}", orderId, amount);

        // Process payment asynchronously (simulating 3 second delay)
        CompletableFuture.runAsync(() -> {
            try {
                log.info("Processing payment for order: {}... (3 second delay)", orderId);
                Thread.sleep(3000); // 3 second delay

                // Call webhook
                String webhookUrl = "http://localhost:8080/api/webhooks/payment";

                Map<String, String> webhookData = new HashMap<>();
                webhookData.put("orderId", orderId);
                webhookData.put("paymentId", paymentId);
                webhookData.put("status", "SUCCESS");

                log.info("Calling webhook: {} with data: {}", webhookUrl, webhookData);

                try {
                    ResponseEntity<Map> response = restTemplate.postForEntity(webhookUrl, webhookData, Map.class);
                    log.info("Webhook called successfully. Response: {}", response.getBody());
                } catch (Exception e) {
                    log.error("Error calling webhook: {}", e.getMessage());
                }

            } catch (InterruptedException e) {
                log.error("Payment processing interrupted", e);
                Thread.currentThread().interrupt();
            }
        });

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment processing started");
        response.put("orderId", orderId);
        response.put("paymentId", paymentId);
        response.put("status", "PROCESSING");

        return ResponseEntity.ok(response);
    }
}
