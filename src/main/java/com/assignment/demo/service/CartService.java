package com.assignment.demo.service;

import com.assignment.demo.dto.AddToCartRequest;
import com.assignment.demo.dto.CartItemResponse;
import com.assignment.demo.exception.InsufficientStockException;
import com.assignment.demo.exception.ResourceNotFoundException;
import com.assignment.demo.model.CartItem;
import com.assignment.demo.model.Product;
import com.assignment.demo.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartItem addToCart(AddToCartRequest request) {
        log.info("Adding item to cart - User: {}, Product: {}, Quantity: {}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        // Validate product exists and has sufficient stock
        Product product = productService.getProductById(request.getProductId());

        if (product.getStock() < request.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName() +
                            ". Available: " + product.getStock() + ", Requested: " + request.getQuantity());
        }

        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());

        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update quantity
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();

            if (product.getStock() < newQuantity) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName() +
                                ". Available: " + product.getStock() + ", Total requested: " + newQuantity);
            }

            cartItem.setQuantity(newQuantity);
            log.info("Updated existing cart item. New quantity: {}", newQuantity);
        } else {
            // Add new item
            cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            log.info("Added new item to cart");
        }

        return cartRepository.save(cartItem);
    }

    public List<CartItemResponse> getCartItems(String userId) {
        log.info("Fetching cart items for user: {}", userId);

        List<CartItem> cartItems = cartRepository.findByUserId(userId);

        return cartItems.stream().map(item -> {
            CartItemResponse response = new CartItemResponse();
            response.setId(item.getId());
            response.setProductId(item.getProductId());
            response.setQuantity(item.getQuantity());

            try {
                Product product = productService.getProductById(item.getProductId());
                response.setProduct(product);
            } catch (ResourceNotFoundException e) {
                log.warn("Product not found for cart item: {}", item.getProductId());
            }

            return response;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartRepository.deleteByUserId(userId);
    }

    public List<CartItem> validateAndGetCartItems(String userId) {
        log.info("Validating cart items for user: {}", userId);

        List<CartItem> cartItems = cartRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new ResourceNotFoundException("Cart is empty for user: " + userId);
        }

        // Validate stock for all items
        for (CartItem item : cartItems) {
            Product product = productService.getProductById(item.getProductId());

            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName() +
                                ". Available: " + product.getStock() + ", Requested: " + item.getQuantity());
            }
        }

        log.info("Cart validation successful. Items count: {}", cartItems.size());
        return cartItems;
    }
}
