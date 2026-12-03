package com.example.productservice.controller;

import com.example.productservice.entity.ProductSize;
import com.example.productservice.service.ProductSizeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/sizes")
public class ProductSizeController {

    private final ProductSizeService service;

    public ProductSizeController(ProductSizeService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductSize> getAll(@PathVariable Long productId) {
        return service.getAll(productId);
    }

    @GetMapping("/{id}")
    public ProductSize getById(@PathVariable Long productId, @PathVariable Long id) {
        return service.getById(productId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductSize create(@PathVariable Long productId, @Valid @RequestBody ProductSize size) {
        return service.create(productId, size);
    }

    @PutMapping("/{id}")
    public ProductSize update(@PathVariable Long productId, @PathVariable Long id,
                              @Valid @RequestBody ProductSize size) {
        return service.update(productId, id, size);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long productId, @PathVariable Long id) {
        service.delete(productId, id);
    }
}
