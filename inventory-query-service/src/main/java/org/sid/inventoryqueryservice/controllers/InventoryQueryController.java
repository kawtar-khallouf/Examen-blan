package org.sid.inventoryqueryservice.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.sid.inventoryqueryservice.entities.*;
import org.sid.inventoryqueryservice.repositories.*;

import java.util.List;

@RestController
public class InventoryQueryController {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryQueryController(CategoryRepository categories,
                                    ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categories.findAll();
    }

    @GetMapping("/products")
    public List<Product> getProducts() {
        return products.findAll();
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable String id) {
        return products.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/products/category/{categoryId}")
    public List<Product> byCategory(@PathVariable String categoryId) {
        return products.findByCategoryId(categoryId);
    }
}