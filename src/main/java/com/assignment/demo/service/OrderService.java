package com.assignment.demo.service;

import com.assignment.demo.dto.CreateOrderRequest;
import com.assignment.demo.exception.ResourceNotFoundException;
import com.assignment.demo.model.CartItem;
import com.assignment.demo.model.Order;
import com.assignment.demo.model.OrderItem;
import com.assignment.demo.model.Product;
import com.assignment.demo.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());

        // Get and validate cart items
        List<CartItem> cartItems = cartService.validateAndGetCartItems(request.getUserId());

        // Calculate total and create order items
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = productService.getProductById(cartItem.getProductId());

            OrderItem orderItem = new OrderItem();
            orderItem.setId(UUID.randomUUID().toString());
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItems.add(orderItem);
            totalAmount += product.getPrice() * cartItem.getQuantity();

            // Update product stock
            productService.updateStock(product.getId(), cartItem.getQuantity());
        }

        // Create order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}, Total: {}", savedOrder.getId(), totalAmount);

        // Clear cart
        cartService.clearCart(request.getUserId());

        return savedOrder;
    }

    public Order getOrder(String orderId) {
        log.info("Fetching order: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
    }

    public void updateOrderStatus(String orderId, String status) {
        log.info("Updating order {} status to: {}", orderId, status);

        Order order = getOrder(orderId);
        order.setStatus(status);
        orderRepository.save(order);

        log.info("Order status updated successfully");
    }

    public List<Order> getUserOrders(String userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId);
    }
}
