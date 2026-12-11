package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Equipamientos", description = "Catalogo de equipamientos")
@RestController
@RequestMapping("/api/equipamientos")
public class EquipmentController extends CrudController<EquipmentRequest, EquipmentResponse> {

    public EquipmentController(CrudService<EquipmentRequest, EquipmentResponse> service) {
        super(service);
    }
}
