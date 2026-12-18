package com.example.menuservice.controller;

import com.example.menuservice.dto.MenuItemImageRequest;
import com.example.menuservice.dto.MenuItemImageResponse;
import com.example.menuservice.service.MenuItemImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items/{menuItemId}/images")
public class MenuItemImageController {

    private final MenuItemImageService service;

    public MenuItemImageController(MenuItemImageService service) {
        this.service = service;
    }

    @GetMapping
    public List<MenuItemImageResponse> getAll(@PathVariable Long menuItemId) {
        return service.getAll(menuItemId);
    }

    @GetMapping("/{id}")
    public MenuItemImageResponse getById(@PathVariable Long menuItemId, @PathVariable Long id) {
        return service.getById(menuItemId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemImageResponse create(@PathVariable Long menuItemId,
                                        @Valid @RequestBody MenuItemImageRequest request) {
        return service.create(menuItemId, request);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemImageResponse upload(@PathVariable Long menuItemId,
                                        @RequestParam("file") MultipartFile file,
                                        @RequestParam(defaultValue = "false") Boolean primaryImage) {
        return service.create(menuItemId, file, primaryImage);
    }

    @PutMapping("/{id}")
    public MenuItemImageResponse update(@PathVariable Long menuItemId, @PathVariable Long id,
                                        @Valid @RequestBody MenuItemImageRequest request) {
        return service.update(menuItemId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long menuItemId, @PathVariable Long id) {
        service.delete(menuItemId, id);
    }
}
