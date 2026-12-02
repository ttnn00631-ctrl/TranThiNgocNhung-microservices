package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductSize;
import com.example.productservice.repository.ProductSizeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProductSizeService {

    private final ProductSizeRepository repository;
    private final ProductService productService;

    public ProductSizeService(ProductSizeRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<ProductSize> getAll(Long productId) {
        productService.getById(productId);
        return repository.findByProductId(productId);
    }

    @Transactional(readOnly = true)
    public ProductSize getById(Long productId, Long id) {
        return repository.findByIdAndProductId(id, productId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy size id = " + id + " của sản phẩm " + productId));
    }

    public ProductSize create(Long productId, ProductSize data) {
        Product product = productService.getById(productId);
        data.setId(null);
        data.setProduct(product);
        return repository.save(data);
    }

    public ProductSize update(Long productId, Long id, ProductSize data) {
        ProductSize existing = getById(productId, id);
        existing.setSizeName(data.getSizeName());
        existing.setExtraPrice(data.getExtraPrice());
        return repository.save(existing);
    }

    public void delete(Long productId, Long id) {
        repository.delete(getById(productId, id));
    }
}
