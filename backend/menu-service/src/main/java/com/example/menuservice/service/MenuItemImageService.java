package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemImageRequest;
import com.example.menuservice.dto.MenuItemImageResponse;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.entity.MenuItemImage;
import com.example.menuservice.exception.BadRequestException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.MenuItemImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MenuItemImageService {

    private final MenuItemImageRepository repository;
    private final MenuItemService menuItemService;

    public MenuItemImageService(MenuItemImageRepository repository, MenuItemService menuItemService) {
        this.repository = repository;
        this.menuItemService = menuItemService;
    }

    @Transactional(readOnly = true)
    public List<MenuItemImageResponse> getAll(Long menuItemId) {
        menuItemService.findEntity(menuItemId);
        return repository.findByMenuItemId(menuItemId).stream().map(MenuItemImageResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemImageResponse getById(Long menuItemId, Long id) {
        return MenuItemImageResponse.from(findEntity(menuItemId, id));
    }

    public MenuItemImageResponse create(Long menuItemId, MenuItemImageRequest request) {
        MenuItem item = menuItemService.findEntity(menuItemId);
        boolean primary = Boolean.TRUE.equals(request.primaryImage());
        if (primary) {
            clearPrimary(menuItemId, null);
        }
        MenuItemImage image = new MenuItemImage();
        image.setMenuItem(item);
        image.setImageUrl(request.imageUrl());
        image.setPrimaryImage(primary);
        if (primary) {
            item.setImageUrl(request.imageUrl()); // ảnh đại diện cũng là ảnh hiển thị trên thực đơn
        }
        return MenuItemImageResponse.from(repository.save(image));
    }

    public MenuItemImageResponse create(Long menuItemId, MultipartFile file, boolean primaryImage) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Vui lòng chọn một file ảnh");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("File tải lên phải là hình ảnh");
        }

        try {
            Path directory = Path.of("uploads", "menu-items").toAbsolutePath();
            Files.createDirectories(directory);
            String originalName = file.getOriginalFilename();
            String extension = originalName != null && originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf('.')).toLowerCase()
                    : ".png";
            String fileName = UUID.randomUUID() + extension;
            Files.copy(file.getInputStream(), directory.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            MenuItemImageRequest request = new MenuItemImageRequest("/uploads/menu-items/" + fileName, primaryImage);
            return create(menuItemId, request);
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu file ảnh", ex);
        }
    }

    public MenuItemImageResponse update(Long menuItemId, Long id, MenuItemImageRequest request) {
        MenuItemImage image = findEntity(menuItemId, id);
        boolean primary = Boolean.TRUE.equals(request.primaryImage());
        if (primary) {
            clearPrimary(menuItemId, id);
        }
        image.setImageUrl(request.imageUrl());
        image.setPrimaryImage(primary);
        if (primary) {
            image.getMenuItem().setImageUrl(request.imageUrl());
        }
        return MenuItemImageResponse.from(repository.save(image));
    }

    public void delete(Long menuItemId, Long id) {
        repository.delete(findEntity(menuItemId, id));
    }

    // Chỉ cho phép 1 ảnh đại diện trên mỗi đồ uống
    private void clearPrimary(Long menuItemId, Long exceptId) {
        for (MenuItemImage image : repository.findByMenuItemId(menuItemId)) {
            if (image.isPrimaryImage() && !image.getId().equals(exceptId)) {
                image.setPrimaryImage(false);
            }
        }
    }

    private MenuItemImage findEntity(Long menuItemId, Long id) {
        return repository.findByIdAndMenuItemId(id, menuItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy ảnh id = " + id + " của đồ uống " + menuItemId));
    }
}
