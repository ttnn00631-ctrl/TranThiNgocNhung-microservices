package com.example.productservice.service;

import com.example.productservice.entity.Category;
import com.example.productservice.entity.Product;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductImageRepository;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.repository.ProductSizeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository imageRepository;
    private final ProductSizeRepository sizeRepository;

    public ProductService(ProductRepository repository, CategoryRepository categoryRepository,
                          ProductImageRepository imageRepository, ProductSizeRepository sizeRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.imageRepository = imageRepository;
        this.sizeRepository = sizeRepository;
    }

    /** Lấy danh sách; có thể lọc theo loại và/hoặc từ khóa tên. */
    public List<Product> getAll(Long categoryId, String keyword) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (categoryId != null && hasKeyword) {
            return repository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, keyword.trim());
        }
        if (categoryId != null) {
            return repository.findByCategoryId(categoryId);
        }
        if (hasKeyword) {
            return repository.findByNameContainingIgnoreCase(keyword.trim());
        }
        return repository.findAll();
    }

    public Product getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy sản phẩm id = " + id));
    }

    public Product create(Product product) {
        product.setId(null); // luôn là thêm mới
        product.setCategory(resolveCategory(product.getCategory()));
        return repository.save(product);
    }

    public Product update(Long id, Product data) {
        Product existing = getById(id);
        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        existing.setPrice(data.getPrice());
        existing.setImageUrl(data.getImageUrl());
        existing.setAvailable(data.isAvailable());
        existing.setCategory(resolveCategory(data.getCategory()));
        return repository.save(existing);
    }

    // Xóa sản phẩm thì xóa luôn ảnh và size của nó (cùng một transaction)
    @Transactional
    public void delete(Long id) {
        Product product = getById(id);
        imageRepository.deleteByProductId(id);
        sizeRepository.deleteByProductId(id);
        repository.delete(product);
    }

    // Kiểm tra loại sản phẩm gửi lên có thật sự tồn tại trong DB
    private Category resolveCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Phải chỉ định loại sản phẩm: \"category\": {\"id\": ...}");
        }
        return categoryRepository.findById(category.getId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Loại sản phẩm id = " + category.getId() + " không tồn tại"));
    }
}
