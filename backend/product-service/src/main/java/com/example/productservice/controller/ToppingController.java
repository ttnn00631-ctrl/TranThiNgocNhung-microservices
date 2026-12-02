package com.example.productservice.controller;

import com.example.productservice.entity.Topping;
import com.example.productservice.service.ToppingService;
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

    @GetMapping
    public List<Topping> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Topping getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Topping create(@Valid @RequestBody Topping topping) {
        return service.create(topping);
    }

    @PutMapping("/{id}")
    public Topping update(@PathVariable Long id, @Valid @RequestBody Topping topping) {
        return service.update(id, topping);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
