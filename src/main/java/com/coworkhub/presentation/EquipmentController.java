package com.coworkhub.presentation;

import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/equipamientos")
public class EquipmentController extends CrudController<EquipmentRequest, EquipmentResponse> {

    public EquipmentController(CrudService<EquipmentRequest, EquipmentResponse> service) {
        super(service);
    }
}
