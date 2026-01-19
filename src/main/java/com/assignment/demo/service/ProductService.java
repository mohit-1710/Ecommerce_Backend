package com.assignment.demo.service;

import com.assignment.demo.dto.CreateProductRequest;
import com.assignment.demo.exception.ResourceNotFoundException;
import com.assignment.demo.model.Product;
import com.assignment.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product createProduct(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        Product savedProduct = productRepository.save(product);
        log.info("Product created with ID: {}", savedProduct.getId());

        return savedProduct;
    }

    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }

    public Product getProductById(String id) {
        log.info("Fetching product by ID: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    public void updateStock(String productId, int quantity) {
        log.info("Updating stock for product {}: {}", productId, quantity);

        Product product = getProductById(productId);
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        log.info("Stock updated for product {}: new stock = {}", productId, product.getStock());
    }
}
