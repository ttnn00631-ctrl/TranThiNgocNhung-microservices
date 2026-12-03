package com.example.menuservice.service;

import com.example.menuservice.dto.MenuItemSizeRequest;
import com.example.menuservice.dto.MenuItemSizeResponse;
import com.example.menuservice.entity.MenuItem;
import com.example.menuservice.entity.MenuItemSize;
import com.example.menuservice.exception.ConflictException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.MenuItemSizeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuItemSizeService {

    private final MenuItemSizeRepository repository;
    private final MenuItemService menuItemService;

    public MenuItemSizeService(MenuItemSizeRepository repository, MenuItemService menuItemService) {
        this.repository = repository;
        this.menuItemService = menuItemService;
    }

    @Transactional(readOnly = true)
    public List<MenuItemSizeResponse> getAll(Long menuItemId) {
        menuItemService.findEntity(menuItemId); // 404 nếu đồ uống không tồn tại
        return repository.findByMenuItemId(menuItemId).stream().map(MenuItemSizeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemSizeResponse getById(Long menuItemId, Long id) {
        return MenuItemSizeResponse.from(findEntity(menuItemId, id));
    }

    public MenuItemSizeResponse create(Long menuItemId, MenuItemSizeRequest request) {
        MenuItem item = menuItemService.findEntity(menuItemId);
        String sizeName = request.sizeName().trim();
        if (repository.existsByMenuItemIdAndSizeNameIgnoreCase(menuItemId, sizeName)) {
            throw new ConflictException("Size '" + sizeName + "' đã tồn tại cho đồ uống này");
        }
        MenuItemSize size = new MenuItemSize();
        size.setMenuItem(item);
        size.setSizeName(sizeName);
        size.setExtraPrice(request.extraPrice());
        return MenuItemSizeResponse.from(repository.save(size));
    }

    public MenuItemSizeResponse update(Long menuItemId, Long id, MenuItemSizeRequest request) {
        MenuItemSize size = findEntity(menuItemId, id);
        String sizeName = request.sizeName().trim();
        if (repository.existsByMenuItemIdAndSizeNameIgnoreCaseAndIdNot(menuItemId, sizeName, id)) {
            throw new ConflictException("Size '" + sizeName + "' đã tồn tại cho đồ uống này");
        }
        size.setSizeName(sizeName);
        size.setExtraPrice(request.extraPrice());
        return MenuItemSizeResponse.from(repository.save(size));
    }

    public void delete(Long menuItemId, Long id) {
        repository.delete(findEntity(menuItemId, id));
    }

    private MenuItemSize findEntity(Long menuItemId, Long id) {
        return repository.findByIdAndMenuItemId(id, menuItemId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy size id = " + id + " của đồ uống " + menuItemId));
    }
}
