package com.example.menuservice.service;

import com.example.menuservice.dto.CategoryRequest;
import com.example.menuservice.dto.CategoryResponse;
import com.example.menuservice.entity.Category;
import com.example.menuservice.exception.ConflictException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final MenuItemRepository menuItemRepository;

    public CategoryService(CategoryRepository repository, MenuItemRepository menuItemRepository) {
        this.repository = repository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<CategoryResponse> getAll() {
        return repository.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse getById(Long id) {
        return CategoryResponse.from(findEntity(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Loại đồ uống '" + name + "' đã tồn tại");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        return CategoryResponse.from(repository.save(category));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findEntity(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Loại đồ uống '" + name + "' đã tồn tại");
        }
        category.setName(name);
        category.setDescription(request.description());
        return CategoryResponse.from(repository.save(category));
    }

    public void delete(Long id) {
        Category category = findEntity(id);
        long count = menuItemRepository.countByCategoryId(id);
        if (count > 0) {
            throw new ConflictException("Không thể xóa: loại này đang có " + count + " đồ uống");
        }
        repository.delete(category);
    }

    private Category findEntity(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy loại đồ uống id = " + id));
    }
}
