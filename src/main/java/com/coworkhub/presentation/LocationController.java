package com.coworkhub.presentation;

import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sedes")
public class LocationController extends CrudController<LocationRequest, LocationResponse> {

    public LocationController(CrudService<LocationRequest, LocationResponse> service) {
        super(service);
    }
}
