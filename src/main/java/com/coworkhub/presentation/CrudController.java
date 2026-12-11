package com.coworkhub.presentation;

import org.springframework.security.access.prepost.PreAuthorize;
import com.coworkhub.business.CrudService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

public abstract class CrudController<Q, S> {

    private final CrudService<Q, S> service;

    protected CrudController(CrudService<Q, S> service) {
        this.service = service;
    }

    @GetMapping
    public List<S> list(@RequestParam(required = false) Long sedeId) {
        return service.list(sedeId);
    }

    @GetMapping("/{id}")
    public S find(@PathVariable Long id) {
        return service.find(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public S create(@Valid @RequestBody Q request) {
        return service.create(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public S update(@PathVariable Long id, @Valid @RequestBody Q request) {
        return service.update(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
