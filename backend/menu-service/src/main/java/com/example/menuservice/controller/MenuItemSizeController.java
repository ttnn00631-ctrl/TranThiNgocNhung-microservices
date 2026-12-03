package com.example.menuservice.controller;

import com.example.menuservice.dto.MenuItemSizeRequest;
import com.example.menuservice.dto.MenuItemSizeResponse;
import com.example.menuservice.service.MenuItemSizeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items/{menuItemId}/sizes")
public class MenuItemSizeController {

    private final MenuItemSizeService service;

    public MenuItemSizeController(MenuItemSizeService service) {
        this.service = service;
    }

    @GetMapping
    public List<MenuItemSizeResponse> getAll(@PathVariable Long menuItemId) {
        return service.getAll(menuItemId);
    }

    @GetMapping("/{id}")
    public MenuItemSizeResponse getById(@PathVariable Long menuItemId, @PathVariable Long id) {
        return service.getById(menuItemId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemSizeResponse create(@PathVariable Long menuItemId,
                                       @Valid @RequestBody MenuItemSizeRequest request) {
        return service.create(menuItemId, request);
    }

    @PutMapping("/{id}")
    public MenuItemSizeResponse update(@PathVariable Long menuItemId, @PathVariable Long id,
                                       @Valid @RequestBody MenuItemSizeRequest request) {
        return service.update(menuItemId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long menuItemId, @PathVariable Long id) {
        service.delete(menuItemId, id);
    }
}
