package com.coworkhub.presentation;

import com.coworkhub.business.CrudService;
import com.coworkhub.presentation.dto.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salas")
public class RoomController extends CrudController<RoomRequest, RoomDetail> {

    public RoomController(CrudService<RoomRequest, RoomDetail> service) {
        super(service);
    }
}
