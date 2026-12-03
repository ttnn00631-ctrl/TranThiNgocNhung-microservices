package com.example.menuservice.controller;

import com.example.menuservice.dto.ToppingRequest;
import com.example.menuservice.dto.ToppingResponse;
import com.example.menuservice.service.ToppingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toppings")
public class ToppingController {

    private final ToppingService service;

    public ToppingController(ToppingService service) {
        this.service = service;
    }

    // GET /api/toppings?available=true
    @GetMapping
    public List<ToppingResponse> getAll(@RequestParam(required = false) Boolean available) {
        return service.getAll(available);
    }

    @GetMapping("/{id}")
    public ToppingResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ToppingResponse create(@Valid @RequestBody ToppingRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ToppingResponse update(@PathVariable Long id, @Valid @RequestBody ToppingRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
