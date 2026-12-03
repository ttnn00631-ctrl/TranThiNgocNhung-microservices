package com.example.productservice.controller;

import com.example.productservice.entity.ProductImage;
import com.example.productservice.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/images")
public class ProductImageController {

    private final ProductImageService service;

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductImage> getAll(@PathVariable Long productId) {
        return service.getAll(productId);
    }

    @GetMapping("/{id}")
    public ProductImage getById(@PathVariable Long productId, @PathVariable Long id) {
        return service.getById(productId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductImage create(@PathVariable Long productId, @Valid @RequestBody ProductImage image) {
        return service.create(productId, image);
    }

    @PutMapping("/{id}")
    public ProductImage update(@PathVariable Long productId, @PathVariable Long id,
                               @Valid @RequestBody ProductImage image) {
        return service.update(productId, id, image);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long productId, @PathVariable Long id) {
        service.delete(productId, id);
    }
}
