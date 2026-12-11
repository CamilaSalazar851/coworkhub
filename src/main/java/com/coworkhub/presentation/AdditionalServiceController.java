package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Servicios adicionales", description = "Catalogo de servicios")
@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController extends CrudController<ServiceRequest, ServiceResponse> {

    public AdditionalServiceController(CrudService<ServiceRequest, ServiceResponse> service) {
        super(service);
    }
}
