package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Sedes", description = "Catalogo de sedes")
@RestController
@RequestMapping("/api/sedes")
public class LocationController extends CrudController<LocationRequest, LocationResponse> {

    public LocationController(CrudService<LocationRequest, LocationResponse> service) {
        super(service);
    }
}
