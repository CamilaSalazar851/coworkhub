package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.*;
import java.math.BigDecimal;

public record RoomResponse(Long id, String name, RoomType type, int capacity, BigDecimal hourlyRate) {
    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getName(), r.getType(), r.getCapacity(), r.getHourlyRate());
    }
}
