package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.dtos.ProductDTOs;
import com.flashsale.inventory_booking_service.dtos.request.UpdateUserRequest;
import com.flashsale.inventory_booking_service.entity.Inventory;
import com.flashsale.inventory_booking_service.entity.Product;
import com.flashsale.inventory_booking_service.repository.InventoryRepository;
import com.flashsale.inventory_booking_service.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public ProductDTOs.Response createProduct(ProductDTOs.CreateRequest request, Integer initialStock) {
        log.info("[ProductService] Creating product with name: '{}', initialStock: {}", request.getName(), initialStock);
        if (productRepository.existsByNameIgnoreCase(request.getName())) {
            log.warn("[ProductService] Product creation failed - Duplicate name: '{}'", request.getName());
            throw new IllegalArgumentException("Product with name '" + request.getName() + "' already exists");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();

        Product savedProduct = productRepository.save(product);
        log.debug("[ProductService] Saved Product entity to DB with ID: {}", savedProduct.getId());

        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .availableStock(initialStock != null ? initialStock : 0)
                .reservedStock(0)
                .build();

        inventoryRepository.save(inventory);
        log.info("Created product '{}' (ID: {}) with initial stock: {}", savedProduct.getName(), savedProduct.getId(), inventory.getAvailableStock());

        return mapToResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public List<ProductDTOs.Response> getAllProducts() {
        log.debug("[ProductService] Fetching all products from repository");
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductDTOs.Response getProductById(UUID id) {
        log.debug("[ProductService] Fetching product details for ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        return mapToResponse(product);
    }

    private ProductDTOs.Response mapToResponse(Product product) {
        return ProductDTOs.Response.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();
    }
}