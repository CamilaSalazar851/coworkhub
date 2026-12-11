package com.coworkhub.presentation;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Salas", description = "Catalogo de salas")
@RestController
@RequestMapping("/api/salas")
public class RoomController extends CrudController<RoomRequest, RoomDetail> {

    public RoomController(CrudService<RoomRequest, RoomDetail> service) {
        super(service);
    }
}
