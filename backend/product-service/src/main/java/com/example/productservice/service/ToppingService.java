package com.example.productservice.service;

import com.example.productservice.entity.Topping;
import com.example.productservice.repository.ToppingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ToppingService {

    private final ToppingRepository repository;

    public ToppingService(ToppingRepository repository) {
        this.repository = repository;
    }

    public List<Topping> getAll() {
        return repository.findAll();
    }

    public Topping getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy topping id = " + id));
    }

    public Topping create(Topping topping) {
        topping.setId(null);
        return repository.save(topping);
    }

    public Topping update(Long id, Topping data) {
        Topping existing = getById(id);
        existing.setName(data.getName());
        existing.setPrice(data.getPrice());
        existing.setAvailable(data.isAvailable());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
