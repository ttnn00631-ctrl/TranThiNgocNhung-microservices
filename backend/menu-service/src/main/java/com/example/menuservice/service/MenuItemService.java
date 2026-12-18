package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemRequest;
import com.example.menuservice.dto.MenuItemResponse;
import com.example.menuservice.dto.MenuItemSizeResponse;
import com.example.menuservice.entity.Category;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.entity.MenuItemSize;
import com.example.menuservice.exception.BadRequestException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.CategoryRepository;
import com.example.menuservice.repository.MenuItemImageRepository;
import com.example.menuservice.repository.MenuItemRepository;
import com.example.menuservice.repository.MenuItemSizeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MenuItemService {

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;
    private final MenuItemImageRepository imageRepository;
    private final MenuItemSizeRepository sizeRepository;

    public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository,
                           MenuItemImageRepository imageRepository, MenuItemSizeRepository sizeRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.imageRepository = imageRepository;
        this.sizeRepository = sizeRepository;
    }

    /** Lấy danh sách; có thể lọc theo loại, từ khóa tên và trạng thái còn bán. */
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAll(Long categoryId, String keyword, Boolean available) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        List<MenuItem> items;
        if (categoryId != null && hasKeyword) {
            items = repository.findByCategoryIdAndNameContainingIgnoreCaseAndDeletedFalse(categoryId, keyword.trim());
        } else if (categoryId != null) {
            items = repository.findByCategoryIdAndDeletedFalse(categoryId);
        } else if (hasKeyword) {
            items = repository.findByNameContainingIgnoreCaseAndDeletedFalse(keyword.trim());
        } else {
            items = repository.findByDeletedFalse();
        }
        if (available != null) {
            items = items.stream().filter(i -> i.isAvailable() == available).toList();
        }
        return toResponses(items);
    }

    @Transactional(readOnly = true)
    public MenuItemResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        apply(item, request);
        return toResponse(repository.save(item));
    }

    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = findEntity(id);
        apply(item, request);
        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getDeleted() {
        return toResponses(repository.findByDeletedTrue());
    }

    // Chuyển món vào thùng rác; giữ nguyên size, ảnh và dữ liệu để khôi phục
    @Transactional
    public void delete(Long id) {
        MenuItem item = findEntity(id);
        item.setAvailableBeforeDeleted(item.isAvailable());
        item.setDeleted(true);
        item.setAvailable(false);
        repository.save(item);
    }

    @Transactional
    public MenuItemResponse restore(Long id) {
        MenuItem item = repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy đồ uống id = " + id));
        item.setDeleted(false);
        item.setAvailable(item.getAvailableBeforeDeleted() == null || item.getAvailableBeforeDeleted());
        item.setAvailableBeforeDeleted(null);
        return toResponse(repository.save(item));
    }

    @Transactional
    public void increaseSoldCount(Long menuItemId, int quantity) {
        if (repository.increaseSoldCount(menuItemId, quantity) == 0) {
            throw new ResourceNotFoundException("Không tìm thấy đồ uống id = " + menuItemId);
        }
    }

    /** Dùng chung cho các service con (size, ảnh): ném 404 nếu món không tồn tại. */
    public MenuItem findEntity(Long id) {
        MenuItem item = repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy đồ uống id = " + id));
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Đồ uống id = " + id + " đang ở thùng rác");
        }
        return item;
    }

    // ---------------- helper ----------------

    private void apply(MenuItem item, MenuItemRequest request) {
        Category category = categoryRepository.findById(request.categoryId()).orElseThrow(() ->
                new BadRequestException("Loại đồ uống id = " + request.categoryId() + " không tồn tại"));
        item.setName(request.name().trim());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setImageUrl(request.imageUrl());
        item.setAvailable(request.available() == null || request.available());
        item.setCategory(category);
    }

    private MenuItemResponse toResponse(MenuItem item) {
        List<MenuItemSizeResponse> sizes = sizeRepository.findByMenuItemId(item.getId())
                .stream().map(MenuItemSizeResponse::from).toList();
        return MenuItemResponse.from(item, sizes);
    }

    // Lấy size của cả danh sách bằng 1 truy vấn (tránh N+1)
    private List<MenuItemResponse> toResponses(List<MenuItem> items) {
        if (items.isEmpty()) {
            return List.of();
        }
        List<Long> ids = items.stream().map(MenuItem::getId).toList();
        Map<Long, List<MenuItemSizeResponse>> sizesByItem = new HashMap<>();
        for (MenuItemSize size : sizeRepository.findByMenuItemIdIn(ids)) {
            sizesByItem.computeIfAbsent(size.getMenuItem().getId(), k -> new java.util.ArrayList<>())
                    .add(MenuItemSizeResponse.from(size));
        }
        return items.stream()
                .map(i -> MenuItemResponse.from(i, sizesByItem.getOrDefault(i.getId(), List.of())))
                .toList();
    }
}
