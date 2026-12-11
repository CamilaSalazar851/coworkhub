package com.coworkhub.presentation;

import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.MemberService;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.presentation.dto.*;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Miembros", description = "Miembros y consumo")
@RestController
@RequestMapping("/api/miembros")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService service;

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @GetMapping
    public List<MemberResponse> search(@RequestParam(required = false) String nombre,
            @RequestParam(required = false) MemberStatus estado) {
        return service.search(nombre, estado);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @access.member(#id, authentication)")
    @GetMapping("/{id}")
    public MemberResponse find(@PathVariable Long id) {
        return service.find(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(@Valid @RequestBody MemberRequest request) {
        return service.create(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberUpdate request) {
        return service.update(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PatchMapping("/{id}/suspender")
    public MemberResponse suspend(@PathVariable Long id) {
        return service.changeStatus(id, MemberStatus.SUSPENDED);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PatchMapping("/{id}/activar")
    public MemberResponse activate(@PathVariable Long id) {
        return service.changeStatus(id, MemberStatus.ACTIVE);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @access.member(#id, authentication)")
    @GetMapping("/{id}/consumo")
    public Consumption consumption(@PathVariable Long id, @RequestParam YearMonth mes) {
        return service.consumption(id, mes);
    }
}
