package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.repository.ProductImageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProductImageService {

    private final ProductImageRepository repository;
    private final ProductService productService;

    public ProductImageService(ProductImageRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<ProductImage> getAll(Long productId) {
        productService.getById(productId); // 404 nếu sản phẩm không tồn tại
        return repository.findByProductId(productId);
    }

    @Transactional(readOnly = true)
    public ProductImage getById(Long productId, Long id) {
        return repository.findByIdAndProductId(id, productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy ảnh id = " + id + " của sản phẩm " + productId));
    }

    public ProductImage create(Long productId, ProductImage data) {
        Product product = productService.getById(productId);
        data.setId(null);
        data.setProduct(product);
        if (data.isPrimaryImage()) {
            clearPrimary(productId, null);
        }
        return repository.save(data);
    }

    public ProductImage update(Long productId, Long id, ProductImage data) {
        ProductImage existing = getById(productId, id);
        existing.setImageUrl(data.getImageUrl());
        existing.setPrimaryImage(data.isPrimaryImage());
        if (data.isPrimaryImage()) {
            clearPrimary(productId, id);
        }
        return repository.save(existing);
    }

    public void delete(Long productId, Long id) {
        repository.delete(getById(productId, id));
    }

    // Chỉ cho phép 1 ảnh đại diện trên mỗi sản phẩm
    private void clearPrimary(Long productId, Long exceptId) {
        for (ProductImage image : repository.findByProductId(productId)) {
            if (image.isPrimaryImage() && !image.getId().equals(exceptId)) {
                image.setPrimaryImage(false);
            }
        }
    }
}
