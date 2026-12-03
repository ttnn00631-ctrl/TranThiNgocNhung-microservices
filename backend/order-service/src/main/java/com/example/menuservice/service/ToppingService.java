package com.example.menuservice.service;

import com.example.menuservice.dto.ToppingRequest;
import com.example.menuservice.dto.ToppingResponse;
import com.example.menuservice.entity.Topping;
import com.example.menuservice.exception.ConflictException;
import com.example.menuservice.exception.ResourceNotFoundException;
import com.example.menuservice.repository.ToppingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ToppingService {

    private final ToppingRepository repository;

    public ToppingService(ToppingRepository repository) {
        this.repository = repository;
    }

    public List<ToppingResponse> getAll(Boolean available) {
        return repository.findAll().stream()
                .filter(t -> available == null || t.isAvailable() == available)
                .map(ToppingResponse::from)
                .toList();
    }

    public ToppingResponse getById(Long id) {
        return ToppingResponse.from(findEntity(id));
    }

    public ToppingResponse create(ToppingRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Topping '" + name + "' đã tồn tại");
        }
        Topping topping = new Topping();
        apply(topping, request, name);
        return ToppingResponse.from(repository.save(topping));
    }

    public ToppingResponse update(Long id, ToppingRequest request) {
        Topping topping = findEntity(id);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Topping '" + name + "' đã tồn tại");
        }
        apply(topping, request, name);
        return ToppingResponse.from(repository.save(topping));
    }

    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private void apply(Topping topping, ToppingRequest request, String name) {
        topping.setName(name);
        topping.setPrice(request.price());
        topping.setAvailable(request.available() == null || request.available());
    }

    private Topping findEntity(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy topping id = " + id));
    }
}
