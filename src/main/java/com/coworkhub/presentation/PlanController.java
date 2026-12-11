package com.coworkhub.presentation;

import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/planes")
public class PlanController extends CrudController<PlanRequest, PlanResponse> {

    public PlanController(CrudService<PlanRequest, PlanResponse> service) {
        super(service);
    }
}
