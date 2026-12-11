package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Planes", description = "Planes de membresia")
@RestController
@RequestMapping("/api/planes")
public class PlanController extends CrudController<PlanRequest, PlanResponse> {

    public PlanController(CrudService<PlanRequest, PlanResponse> service) {
        super(service);
    }
}
