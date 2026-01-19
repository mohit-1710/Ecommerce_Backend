package com.assignment.demo.controller;

import com.assignment.demo.dto.PaymentWebhookRequest;
import com.assignment.demo.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("POST /api/webhooks/payment - Received webhook for order: {}", request.getOrderId());

        paymentService.processWebhook(request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Webhook processed successfully");
        response.put("orderId", request.getOrderId());
        response.put("status", request.getStatus());

        return ResponseEntity.ok(response);
    }
}
