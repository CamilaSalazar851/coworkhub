package com.coworkhub.presentation;

import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController extends CrudController<ServiceRequest, ServiceResponse> {

    public AdditionalServiceController(CrudService<ServiceRequest, ServiceResponse> service) {
        super(service);
    }
}
