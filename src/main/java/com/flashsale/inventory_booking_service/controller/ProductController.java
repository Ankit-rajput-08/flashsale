package com.flashsale.inventory_booking_service.controller;


import com.flashsale.inventory_booking_service.dtos.ProductDTOs;
import com.flashsale.inventory_booking_service.entity.Inventory;
import com.flashsale.inventory_booking_service.services.InventoryService;
import com.flashsale.inventory_booking_service.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ProductDTOs.Response> createProduct(
            @RequestBody ProductDTOs.CreateRequest request,
            @RequestParam(defaultValue = "0") Integer initialStock) {
        ProductDTOs.Response createdProduct = productService.createProduct(request, initialStock);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    @GetMapping
    public ResponseEntity<List<ProductDTOs.Response>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTOs.Response> getProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/{id}/inventory")
    public ResponseEntity<Inventory> getProductInventory(@PathVariable UUID id) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductId(id));
    }
}