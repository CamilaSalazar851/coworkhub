package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.BookingService;
import com.coworkhub.persistence.entity.*;
import com.coworkhub.presentation.dto.*;
import jakarta.validation.Valid;
import java.time.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Reservas", description = "Reservas y disponibilidad")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest request) {
        return service.create(request);
    }

    @GetMapping("/reservas/{id}")
    public BookingResponse find(@PathVariable Long id) {
        return service.find(id);
    }

    @GetMapping("/reservas")
    public List<BookingResponse> search(@RequestParam(required = false) Long miembroId,
            @RequestParam(required = false) Long salaId, @RequestParam(required = false) LocalDate fecha,
            @RequestParam(required = false) BookingStatus estado) {
        return service.search(miembroId, salaId, fecha, estado);
    }

    @PostMapping("/reservas/{id}/confirmar")
    public BookingResponse confirm(@PathVariable Long id) {
        return service.confirm(id);
    }

    @PostMapping("/reservas/{id}/cancelar")
    public BookingResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/reservas/{id}/completar")
    public BookingResponse complete(@PathVariable Long id) {
        return service.complete(id);
    }

    @PostMapping("/reservas/{id}/servicios")
    public BookingResponse addService(@PathVariable Long id, @Valid @RequestBody BookingRequest.Item item) {
        return service.addService(id, item);
    }

    @DeleteMapping("/reservas/{id}/servicios/{servicioId}")
    public void removeService(@PathVariable Long id, @PathVariable Long servicioId) {
        service.removeService(id, servicioId);
    }

    @GetMapping("/disponibilidad")
    public List<RoomResponse> available(@RequestParam Long sedeId, @RequestParam LocalDate fecha,
            @RequestParam LocalTime horaInicio, @RequestParam LocalTime horaFin,
            @RequestParam(defaultValue = "1") int capacidadMinima,
            @RequestParam(required = false) List<Long> equipamientoIds) {
        return service.available(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
    }
}
